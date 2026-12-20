package com.ctomall.ai.compose

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class PreviewOutboxItem(
    val id: String,
    val jid: String,
    val body: String,
    val createdAt: Long,
    val attempts: Int,
    val lastError: String,
    val nextRetryAt: Long = 0L,
    val state: String = "queued",
    val bridgeMsgId: String = ""
)

/**
 * Local outbox + ACK receipt state for the Compose preview.
 * Durable across process death: queued -> sent -> delivered/read.
 */
object OutboxStore {
    private const val PREFS = "compose_preview_outbox"
    private const val KEY = "items"

    private fun read(context: Context): MutableList<PreviewOutboxItem> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        val array = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        val items = ArrayList<PreviewOutboxItem>(array.length())
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            items += PreviewOutboxItem(
                id = o.optString("id", ""),
                jid = o.optString("jid", ""),
                body = o.optString("body", ""),
                createdAt = o.optLong("createdAt", 0L),
                attempts = o.optInt("attempts", 0),
                lastError = o.optString("lastError", ""),
                nextRetryAt = o.optLong("nextRetryAt", 0L),
                state = o.optString("state", "queued"),
                bridgeMsgId = o.optString("bridgeMsgId", "")
            )
        }
        return items
    }

    private fun write(context: Context, items: List<PreviewOutboxItem>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject()
                    .put("id", item.id)
                    .put("jid", item.jid)
                    .put("body", item.body)
                    .put("createdAt", item.createdAt)
                    .put("attempts", item.attempts)
                    .put("lastError", item.lastError)
                    .put("nextRetryAt", item.nextRetryAt)
                    .put("state", item.state)
                    .put("bridgeMsgId", item.bridgeMsgId)
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, array.toString()).apply()
    }

    @Synchronized
    fun forChat(context: Context, jid: String): List<PreviewOutboxItem> =
        read(context).filter { it.jid == jid }.sortedBy { it.createdAt }

    @Synchronized
    fun add(context: Context, jid: String, body: String, error: String): PreviewOutboxItem {
        val items = read(context)
        val existing = items.firstOrNull { it.jid == jid && it.body == body && it.state == "queued" }
        if (existing != null) return existing
        val item = PreviewOutboxItem(
            id = UUID.randomUUID().toString(),
            jid = jid,
            body = body,
            createdAt = System.currentTimeMillis(),
            attempts = 0,
            lastError = error,
            nextRetryAt = 0L,
            state = "queued"
        )
        items += item
        write(context, items)
        return item
    }

    @Synchronized
    fun markFailure(context: Context, id: String, error: String): PreviewOutboxItem? {
        val items = read(context)
        val index = items.indexOfFirst { it.id == id }
        if (index < 0) return null
        val attempts = items[index].attempts + 1
        val next = items[index].copy(
            attempts = attempts,
            lastError = error,
            nextRetryAt = System.currentTimeMillis() + backoffMs(attempts)
        )
        items[index] = next
        write(context, items)
        return next
    }

    /** A failed queued item was accepted by /api/send: keep it as a sent receipt. */
    @Synchronized
    fun markSent(context: Context, id: String): PreviewOutboxItem? {
        val items = read(context)
        val index = items.indexOfFirst { it.id == id }
        if (index < 0) return null
        val next = items[index].copy(
            state = "sent", lastError = "", nextRetryAt = 0L,
            createdAt = System.currentTimeMillis()
        )
        items[index] = next
        write(context, items)
        return next
    }

    /** A fresh (not previously queued) /api/send success: track it for ACK mapping. */
    @Synchronized
    fun trackSent(context: Context, jid: String, body: String): PreviewOutboxItem {
        val items = read(context)
        val index = items.indexOfFirst { it.jid == jid && it.body == body && it.state == "queued" }
        if (index >= 0) {
            val next = items[index].copy(
                state = "sent", lastError = "", nextRetryAt = 0L,
                createdAt = System.currentTimeMillis()
            )
            items[index] = next
            write(context, items)
            return next
        }
        val item = PreviewOutboxItem(
            id = UUID.randomUUID().toString(),
            jid = jid,
            body = body,
            createdAt = System.currentTimeMillis(),
            attempts = 1,
            lastError = "",
            nextRetryAt = 0L,
            state = "sent"
        )
        items += item
        write(context, items)
        return item
    }

    /**
     * ACK mapping (same rule as the main app): a fromMe message with the same body
     * at/after created_at−2s moves sent→delivered→read. Returns true if anything changed.
     */
    @Synchronized
    fun reconcile(context: Context, jid: String, messages: List<PreviewMessage>): Boolean {
        val items = read(context)
        var changed = false
        items.forEachIndexed { index, item ->
            if (item.jid != jid || (item.state != "sent" && item.state != "unconfirmed" && item.state != "delivered")) return@forEachIndexed
            val match = messages.firstOrNull {
                it.fromMe && it.text == item.body && it.ts >= item.createdAt - 2000L
            } ?: return@forEachIndexed
            val nextState = if (match.status.equals("read", ignoreCase = true)) "read" else "delivered"
            val next = item.copy(state = nextState, bridgeMsgId = match.id)
            if (next != item) {
                items[index] = next
                changed = true
            }
        }
        if (changed) write(context, items)
        return changed
    }

    /**
     * /api/send returning ok is not delivery proof: if no matching fromMe message
     * appears in /api/messages within [timeoutMs], downgrade the local bubble to
     * "unconfirmed" so the UI does not imply delivery. A later echo still
     * reconciles unconfirmed -> delivered/read.
     */
    @Synchronized
    fun expireUnconfirmed(
        context: Context,
        jid: String,
        now: Long = System.currentTimeMillis(),
        timeoutMs: Long = 20_000L
    ): Boolean {
        val items = read(context)
        var changed = false
        items.forEachIndexed { index, item ->
            if (item.jid != jid || item.state != "sent" || now - item.createdAt < timeoutMs) return@forEachIndexed
            items[index] = item.copy(
                state = "unconfirmed",
                lastError = "桥接已接受 /api/send，但 ${timeoutMs / 1000} 秒内没有 /api/messages 回写或 ACK",
                nextRetryAt = 0L
            )
            changed = true
        }
        if (changed) write(context, items)
        return changed
    }

    @Synchronized
    fun clearReceipts(context: Context, jid: String) {
        write(context, read(context).filterNot { it.jid == jid && it.state != "queued" })
    }

    /** One-time upgrade import from the WebView main app's SQLite outbox. */
    @Synchronized
    fun importLegacy(context: Context, legacy: List<PreviewOutboxItem>): Int {
        val items = read(context)
        val ids = items.map { it.id }.toMutableSet()
        var added = 0
        legacy.forEach { item ->
            if (item.id.isNotBlank() && ids.add(item.id)) {
                items += item
                added += 1
            }
        }
        if (added > 0) write(context, items.sortedBy { it.createdAt })
        return added
    }

    @Synchronized
    fun remove(context: Context, id: String) {
        write(context, read(context).filterNot { it.id == id })
    }

    private fun backoffMs(attempts: Int): Long = when (attempts) {
        1 -> 15_000L
        2 -> 30_000L
        3 -> 60_000L
        4 -> 120_000L
        else -> 300_000L
    }
}
