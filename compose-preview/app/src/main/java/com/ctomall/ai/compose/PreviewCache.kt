package com.ctomall.ai.compose

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class CachedChats(
    val chats: List<PreviewChat>,
    val at: Long,
    val mock: Boolean,
    val linked: Boolean
)

/**
 * Last-successful snapshot cache for the Compose preview, in app-private
 * SharedPreferences. Only used when the local bridge is unreachable.
 */
object PreviewCache {
    private const val PREFS = "compose_preview_cache"
    private const val CHATS = "chats"
    private const val CHATS_AT = "chatsAt"
    private const val CHATS_MOCK = "chatsMock"
    private const val CHATS_LINKED = "chatsLinked"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun saveChats(context: Context, chats: List<PreviewChat>, mock: Boolean, linked: Boolean, at: Long) {
        val array = JSONArray()
        chats.forEach { c ->
            array.put(
                JSONObject()
                    .put("jid", c.jid)
                    .put("name", c.name)
                    .put("lastText", c.lastText)
                    .put("lastAt", c.lastAt)
                    .put("count", c.count)
            )
        }
        prefs(context).edit()
            .putString(CHATS, array.toString())
            .putLong(CHATS_AT, at)
            .putBoolean(CHATS_MOCK, mock)
            .putBoolean(CHATS_LINKED, linked)
            .apply()
    }

    fun loadChats(context: Context): CachedChats? {
        val pref = prefs(context)
        val raw = pref.getString(CHATS, null) ?: return null
        val array = runCatching { JSONArray(raw) }.getOrNull() ?: return null
        val chats = (0 until array.length()).mapNotNull { i ->
            val o = array.optJSONObject(i) ?: return@mapNotNull null
            val jid = o.optString("jid", "")
            PreviewChat(
                jid = jid,
                name = iosReadableChatName(
                    if (o.isNull("name")) null else o.optString("name", ""),
                    jid
                ),
                lastText = if (o.isNull("lastText")) "" else o.optString("lastText", ""),
                lastAt = o.optLong("lastAt", 0L),
                count = o.optInt("count", 0)
            )
        }
        return CachedChats(
            chats = chats,
            at = pref.getLong(CHATS_AT, 0L),
            mock = pref.getBoolean(CHATS_MOCK, false),
            linked = pref.getBoolean(CHATS_LINKED, false)
        )
    }

    private fun key(jid: String) = "messages:$jid"

    fun saveMessages(context: Context, jid: String, messages: List<PreviewMessage>, at: Long) {
        val array = JSONArray()
        messages.forEach { m ->
            array.put(
                JSONObject()
                    .put("id", m.id)
                    .put("fromMe", m.fromMe)
                    .put("text", m.text)
                    .put("ts", m.ts)
                    .put("status", m.status)
            )
        }
        val k = key(jid)
        prefs(context).edit().putString(k, array.toString()).putLong("$k:at", at).apply()
    }

    fun loadMessages(context: Context, jid: String): Pair<List<PreviewMessage>, Long>? {
        val pref = prefs(context)
        val k = key(jid)
        val raw = pref.getString(k, null) ?: return null
        val array = runCatching { JSONArray(raw) }.getOrNull() ?: return null
        val messages = (0 until array.length()).mapNotNull { i ->
            val m = array.optJSONObject(i) ?: return@mapNotNull null
            PreviewMessage(
                id = m.optString("id", ""),
                fromMe = m.optBoolean("fromMe", false),
                text = m.optString("text", ""),
                ts = m.optLong("ts", 0L),
                status = m.optString("status", "")
            )
        }
        return messages to pref.getLong("$k:at", 0L)
    }
}
