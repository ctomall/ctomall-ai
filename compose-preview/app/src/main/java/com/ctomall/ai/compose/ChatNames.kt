package com.ctomall.ai.compose

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.io.RandomAccessFile

/**
 * Keeps readable chat names across bridge restarts. The native bridge normally
 * returns names in /api/chats, but glassbridge 0.2.0 can turn a known @lid name
 * into JSON null / "" after a reconnect. We remember every valid wire name and,
 * for an already-lost name, make one read-only best-effort recovery from old
 * committed pages still present in the app-private `glass.db-wal`.
 */
internal object ChatNameMemory {
    private const val PREFS = "compose_chat_names"
    private const val KEY = "names"
    private const val MAX_WAL_BYTES = 4 * 1024 * 1024
    private val walMisses = HashSet<String>()

    @Synchronized
    fun apply(context: Context, chats: List<PreviewChat>): List<PreviewChat> {
        if (chats.isEmpty()) return chats
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val stored = runCatching {
            JSONObject(prefs.getString(KEY, "{}") ?: "{}")
        }.getOrElse { JSONObject() }
        var dirty = false
        // glassbridge 0.2.0 can copy the newest display name onto several @lid
        // and @g.us rows after a reconnect. A wire name shared by multiple
        // non-phone JIDs is therefore ambiguous: keep a previously remembered
        // distinct name, or recover the earliest surviving one from our WAL.
        val wireByJid = chats.associate { chat -> chat.jid to plausibleName(chat.name, chat.jid) }
        val nonPhoneWireCounts = HashMap<String, Int>()
        for (chat in chats) {
            if (chat.jid.endsWith("@s.whatsapp.net")) continue
            val wire = wireByJid[chat.jid] ?: continue
            nonPhoneWireCounts[wire] = (nonPhoneWireCounts[wire] ?: 0) + 1
        }
        val ambiguousWireNames = nonPhoneWireCounts.filterValues { it > 1 }.keys
        val result = chats.map { chat ->
            val fallback = iosReadableChatName(null, chat.jid)
            val wire = wireByJid[chat.jid]
            if (wire != null) {
                val storedRaw = if (stored.has(chat.jid)) stored.optString(chat.jid, "") else null
                val remembered = plausibleName(storedRaw, chat.jid)
                val ambiguous = !chat.jid.endsWith("@s.whatsapp.net") && wire in ambiguousWireNames
                var chosen = wire
                if (ambiguous) {
                    if (remembered != null && remembered != wire) {
                        chosen = remembered
                    } else {
                        val recovered = recoverFromWal(context, chat.jid)
                            ?.let { plausibleName(it, chat.jid) }
                        if (recovered != null && recovered != wire) chosen = recovered
                    }
                }
                if (stored.optString(chat.jid) != chosen) {
                    stored.put(chat.jid, chosen)
                    dirty = true
                }
                if (chosen != wire) chat.copy(name = chosen) else chat
            } else {
                val storedRaw = if (stored.has(chat.jid)) stored.optString(chat.jid, "") else null
                val remembered = plausibleName(storedRaw, chat.jid)
                if (stored.has(chat.jid) && remembered == null) {
                    stored.remove(chat.jid)
                    dirty = true
                }
                if (remembered != null) {
                    chat.copy(name = remembered)
                } else {
                    val recovered = recoverFromWal(context, chat.jid)
                        ?.let { plausibleName(it, chat.jid) }
                    if (recovered != null) {
                        stored.put(chat.jid, recovered)
                        dirty = true
                        chat.copy(name = recovered)
                    } else {
                        chat.copy(name = fallback)
                    }
                }
            }
        }
        if (dirty) prefs.edit().putString(KEY, stored.toString()).apply()
        return result
    }

    private fun plausibleName(rawName: String?, jid: String): String? {
        val cleaned = iosValidChatName(rawName) ?: return null
        if (cleaned == iosReadableChatName(null, jid)) return null
        // Opaque @lid digits are not a phone number; never persist that old fallback.
        if (jid.endsWith("@lid") && cleaned.matches(Regex("^\\+?\\d+$"))) return null
        return cleaned
    }

    /**
     * SQLite's WAL is made of page images from earlier commits. glassbridge
     * keeps a large uncheckpointed WAL, so the last non-empty `chats.name` for
     * this opaque @lid can often still be recovered. This only reads our own
     * app-private file and never writes to the native DB or talks to WhatsApp.
     */
    private fun recoverFromWal(context: Context, jid: String): String? {
        if (jid.isBlank() || walMisses.contains(jid)) return null
        val jidBytes = jid.toByteArray(Charsets.UTF_8)
        val jidSerial = 13 + 2 * jidBytes.size
        if (jidSerial >= 128) {
            walMisses.add(jid)
            return null
        }
        val wal = File(context.filesDir, "glass.db-wal")
        val length = wal.length()
        if (!wal.isFile || length <= 0L) {
            walMisses.add(jid)
            return null
        }
        val start = maxOf(0L, length - MAX_WAL_BYTES)
        val size = (length - start).toInt()
        val buffer = ByteArray(size)
        var read = 0
        try {
            RandomAccessFile(wal, "r").use { file ->
                file.seek(start)
                while (read < size) {
                    val n = file.read(buffer, read, size - read)
                    if (n < 0) break
                    read += n
                }
            }
        } catch (_: Throwable) {
            walMisses.add(jid)
            return null
        }
        if (read < jidBytes.size) {
            walMisses.add(jid)
            return null
        }
        val counts = HashMap<String, Int>()
        val firstSeen = HashMap<String, Int>()
        var from = 0
        while (true) {
            val p = indexOf(buffer, read, jidBytes, from)
            if (p < 0) break
            val name = nameAt(buffer, read, p, jidBytes.size, jidSerial)
            if (name != null) {
                counts[name] = (counts[name] ?: 0) + 1
                if (!firstSeen.containsKey(name)) firstSeen[name] = p
            }
            from = p + jidBytes.size
        }
        if (counts.isEmpty()) {
            walMisses.add(jid)
            return null
        }
        // Prefer the earliest surviving record: in this bridge the first records
        // are the pre-restart name; later rewrites can be wrongly borrowed from
        // another LID chat before the name is finally cleared.
        return counts.keys.sortedWith(
            compareBy<String> { firstSeen[it] ?: Int.MAX_VALUE }
                .thenByDescending { counts[it] ?: 0 }
        ).firstOrNull()
    }

    /**
     * The chats table is `(jid TEXT, name TEXT, ts INTEGER)`. For a WAL page
     * image of a row, the record header right before the JID bytes contains the
     * serial type of JID and of name; the name serial type gives its byte length.
     */
    private fun nameAt(
        bytes: ByteArray,
        limit: Int,
        jidPos: Int,
        jidLen: Int,
        jidSerial: Int
    ): String? {
        for (headerLen in 3..12) {
            val start = jidPos - headerLen
            if (start < 0) continue
            if ((bytes[start].toInt() and 0xff) != headerLen) continue
            val types = ArrayList<Int>(3)
            var i = start + 1
            var valid = true
            while (i < jidPos) {
                val value = bytes[i].toInt() and 0xff
                if (value >= 0x80) {
                    valid = false
                    break
                }
                types.add(value)
                i++
            }
            if (!valid || types.size != 3) continue
            if (types[0] != jidSerial) continue
            val nameSerial = types[1]
            if (nameSerial < 13 || (nameSerial - 13) % 2 != 0) continue
            val nameLen = (nameSerial - 13) / 2
            if (nameLen !in 1..80) continue
            val nameStart = jidPos + jidLen
            if (nameStart + nameLen > limit) continue
            val raw = String(bytes, nameStart, nameLen, Charsets.UTF_8)
            if (raw.any { it.code < 0x20 || it.code == 0x7f }) continue
            val cleaned = iosValidChatName(raw) ?: continue
            // Reject SQLite/page-pointer noise: a display name needs a letter/CJK char.
            if (cleaned.none { it.isLetter() }) continue
            return cleaned
        }
        return null
    }

    private fun indexOf(haystack: ByteArray, limit: Int, needle: ByteArray, from: Int): Int {
        if (needle.isEmpty()) return -1
        val last = limit - needle.size
        var i = maxOf(0, from)
        outer@ while (i <= last) {
            var j = 0
            while (j < needle.size) {
                if (haystack[i + j] != needle[j]) {
                    i++
                    continue@outer
                }
                j++
            }
            return i
        }
        return -1
    }
}
