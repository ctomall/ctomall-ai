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
    val nextRetryAt: Long = 0L
)

/**
 * Tiny local outbox for the Compose preview.
 * Durable across process death like the main app, but only manual retry for now.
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
                nextRetryAt = o.optLong("nextRetryAt", 0L)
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
        val existing = items.firstOrNull { it.jid == jid && it.body == body }
        if (existing != null) return existing
        val item = PreviewOutboxItem(
            id = UUID.randomUUID().toString(),
            jid = jid,
            body = body,
            createdAt = System.currentTimeMillis(),
            attempts = 0,
            lastError = error,
            nextRetryAt = 0L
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
