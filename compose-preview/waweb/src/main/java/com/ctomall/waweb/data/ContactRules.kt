package com.ctomall.waweb.data

data class PhoneLookupResult(
    val query: String,
    val jid: String,
    val isIn: Boolean,
    val businessName: String? = null,
)

data class GroupParticipant(
    val jid: String,
    val phoneJid: String? = null,
    val isAdmin: Boolean = false,
    val name: String? = null,
)

data class GroupSummary(
    val jid: String,
    val subject: String,
    val description: String,
    val participantCount: Int,
    val participants: List<GroupParticipant>,
)

// Pure-Kotlin JSON helpers (no org.json dependency so JVM unit tests cover the real parser).
private fun strField(obj: String, key: String): String? {
    val m = Regex("\"${Regex.escape(key)}\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"").find(obj) ?: return null
    return m.groupValues[1].replace("\\\"", "\"").replace("\\\\", "\\")
}

private fun boolField(obj: String, key: String): Boolean =
    Regex("\"${Regex.escape(key)}\"\\s*:\\s*(true|false)").find(obj)?.groupValues?.get(1) == "true"

private fun intField(obj: String, key: String): Int? =
    Regex("\"${Regex.escape(key)}\"\\s*:\\s*(-?\\d+)").find(obj)?.groupValues?.get(1)?.toIntOrNull()

private fun objectsIn(raw: String): List<String> =
    Regex("\\{[^{}]*\\}").findAll(raw).map { it.value }.toList()

/** Parses whatsbridge verify_numbers_on_whatsapp JSON array. Malformed input -> empty list. */
internal fun parsePhoneLookupJson(raw: String): List<PhoneLookupResult> {
    val out = mutableListOf<PhoneLookupResult>()
    for (obj in objectsIn(raw)) {
        val jid = strField(obj, "jid").orEmpty()
        if (jid.isBlank()) continue
        out.add(
            PhoneLookupResult(
                query = strField(obj, "query").orEmpty(),
                jid = jid,
                isIn = boolField(obj, "isIn"),
                businessName = strField(obj, "businessName")?.takeIf { it.isNotBlank() },
            ),
        )
    }
    return out
}

/** Parses whatsbridge get_group_info_json; malformed/missing jid -> null. */
internal fun parseGroupInfoJson(raw: String): GroupSummary? {
    val trimmed = raw.trim()
    if (!trimmed.startsWith("{" ) || !trimmed.endsWith("}")) return null
    val jid = strField(trimmed, "jid").orEmpty()
    if (jid.isBlank()) return null
    val participants = mutableListOf<GroupParticipant>()
    val partIdx = trimmed.indexOf("\"participants\"")
    if (partIdx >= 0) {
        for (obj in objectsIn(trimmed.substring(partIdx))) {
            val pj = strField(obj, "jid").orEmpty()
            if (pj.isBlank()) continue
            participants.add(
                GroupParticipant(
                    jid = pj,
                    phoneJid = strField(obj, "phoneJid")?.takeIf { it.isNotBlank() },
                    isAdmin = boolField(obj, "isAdmin") || boolField(obj, "isSuperAdmin"),
                    name = strField(obj, "name")?.takeIf { it.isNotBlank() },
                ),
            )
        }
    }
    return GroupSummary(
        jid = jid,
        subject = strField(trimmed, "subject").orEmpty(),
        description = strField(trimmed, "description").orEmpty(),
        participantCount = intField(trimmed, "participantCount") ?: participants.size,
        participants = participants,
    )
}

/**
 * Parses whatsbridge resolve_participant_names_json map:
 * {"jid":{"name":"...","savedName":"...","pushName":"...","altJid":"...","phone":"...","avatarPath":"...","isSelf":false}}
 * Returns only non-blank display names keyed by the requested JID.
 */
internal fun parseParticipantNamesJson(raw: String): Map<String, String> {
    val out = linkedMapOf<String, String>()
    val objectPattern = Regex("\"([^\"]+)\"\\s*:\\s*\\{([^{}]*)\\}")
    for (m in objectPattern.findAll(raw)) {
        val key = m.groupValues[1]
        val inner = m.groupValues[2]
        val name = strField(inner, "name")?.takeIf { it.isNotBlank() }
            ?: strField(inner, "savedName")?.takeIf { it.isNotBlank() }
            ?: strField(inner, "pushName")?.takeIf { it.isNotBlank() }
        if (!name.isNullOrBlank()) out[key] = name
    }
    return out
}
