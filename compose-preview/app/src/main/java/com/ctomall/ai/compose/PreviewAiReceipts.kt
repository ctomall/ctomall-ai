package com.ctomall.ai.compose

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class PreviewAiReceipt(
    val id: String,
    val createdAt: Long,
    val chatJid: String,
    val chatName: String,
    val model: String,
    val endpointHost: String,
    val reply: String,
    val evidenceIds: List<String>,
    val risk: String,
    val rejectedEvidence: Int,
    val decision: String,
    val decisionAt: Long,
    val outboxId: String,
    val error: String
)

/** Local AI run receipts for the Compose preview (plain SharedPreferences). */
object PreviewAiReceiptStore {
    private const val PREFS = "compose_preview_ai_receipts"
    private const val KEY = "items"
    private const val MAX = 50

    private fun read(context: Context): MutableList<PreviewAiReceipt> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        val array = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        val out = ArrayList<PreviewAiReceipt>(array.length())
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            val ids = ArrayList<String>()
            val e = o.optJSONArray("evidenceIds") ?: JSONArray()
            for (j in 0 until e.length()) ids += e.optString(j, "")
            out += PreviewAiReceipt(
                id = o.optString("id", ""),
                createdAt = o.optLong("createdAt", 0L),
                chatJid = o.optString("chatJid", ""),
                chatName = o.optString("chatName", ""),
                model = o.optString("model", ""),
                endpointHost = o.optString("endpointHost", ""),
                reply = o.optString("reply", ""),
                evidenceIds = ids,
                risk = o.optString("risk", ""),
                rejectedEvidence = o.optInt("rejectedEvidence", 0),
                decision = o.optString("decision", "pending"),
                decisionAt = o.optLong("decisionAt", 0L),
                outboxId = o.optString("outboxId", ""),
                error = o.optString("error", "")
            )
        }
        return out
    }

    private fun write(context: Context, items: List<PreviewAiReceipt>) {
        val array = JSONArray()
        items.take(MAX).forEach { r ->
            array.put(
                JSONObject()
                    .put("id", r.id).put("createdAt", r.createdAt)
                    .put("chatJid", r.chatJid).put("chatName", r.chatName)
                    .put("model", r.model).put("endpointHost", r.endpointHost)
                    .put("reply", r.reply).put("evidenceIds", JSONArray(r.evidenceIds))
                    .put("risk", r.risk).put("rejectedEvidence", r.rejectedEvidence)
                    .put("decision", r.decision).put("decisionAt", r.decisionAt)
                    .put("outboxId", r.outboxId).put("error", r.error)
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, array.toString()).apply()
    }

    @Synchronized
    fun list(context: Context): List<PreviewAiReceipt> = read(context).sortedByDescending { it.createdAt }

    @Synchronized
    fun add(context: Context, receipt: PreviewAiReceipt) {
        val items = read(context).filterNot { it.id == receipt.id }.toMutableList()
        items.add(0, receipt)
        write(context, items)
    }

    @Synchronized
    fun decide(context: Context, id: String, decision: String, outboxId: String, error: String = ""): Boolean {
        if (id.isBlank()) return false
        val items = read(context)
        val index = items.indexOfFirst { it.id == id }
        if (index < 0) return false
        val updated = items[index].copy(
            decision = decision,
            decisionAt = System.currentTimeMillis(),
            outboxId = outboxId.ifBlank { items[index].outboxId },
            error = if (error.isBlank()) items[index].error else error
        )
        items[index] = updated
        write(context, items)
        return true
    }
}
