package com.ctomall.ai.compose

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

internal data class ContactLocale(
    val country: String,
    val zoneId: String
)

/**
 * Resolves a one-to-one chat's country/timezone from its phone number.
 * `/api/chats` only exposes an opaque `@lid`; the native (read-only) mapping
 * table `lid_pn_mapping` in `wa_mobile.db` translates it to the phone number.
 * Only reads local app-private data; cannot send or change anything.
 */
internal object ContactLocales {
    private data class Entry(val country: String, val zoneId: String)

    private val entries: List<Pair<String, Entry>> = listOf(
        "852" to Entry("中国香港", "Asia/Hong_Kong"),
        "853" to Entry("中国澳门", "Asia/Macau"),
        "886" to Entry("中国台湾", "Asia/Taipei"),
        "86" to Entry("中国", "Asia/Shanghai"),
        "82" to Entry("韩国", "Asia/Seoul"),
        "81" to Entry("日本", "Asia/Tokyo"),
        "65" to Entry("新加坡", "Asia/Singapore"),
        "60" to Entry("马来西亚", "Asia/Kuala_Lumpur"),
        "66" to Entry("泰国", "Asia/Bangkok"),
        "84" to Entry("越南", "Asia/Ho_Chi_Minh"),
        "63" to Entry("菲律宾", "Asia/Manila"),
        "62" to Entry("印度尼西亚", "Asia/Jakarta"),
        "91" to Entry("印度", "Asia/Kolkata"),
        "92" to Entry("巴基斯坦", "Asia/Karachi"),
        "880" to Entry("孟加拉国", "Asia/Dhaka"),
        "94" to Entry("斯里兰卡", "Asia/Colombo"),
        "95" to Entry("缅甸", "Asia/Yangon"),
        "855" to Entry("柬埔寨", "Asia/Phnom_Penh"),
        "856" to Entry("老挝", "Asia/Vientiane"),
        "673" to Entry("文莱", "Asia/Brunei"),
        "960" to Entry("马尔代夫", "Indian/Maldives"),
        "61" to Entry("澳大利亚", "Australia/Sydney"),
        "64" to Entry("新西兰", "Pacific/Auckland"),
        "44" to Entry("英国", "Europe/London"),
        "353" to Entry("爱尔兰", "Europe/Dublin"),
        "33" to Entry("法国", "Europe/Paris"),
        "49" to Entry("德国", "Europe/Berlin"),
        "39" to Entry("意大利", "Europe/Rome"),
        "34" to Entry("西班牙", "Europe/Madrid"),
        "351" to Entry("葡萄牙", "Europe/Lisbon"),
        "31" to Entry("荷兰", "Europe/Amsterdam"),
        "32" to Entry("比利时", "Europe/Brussels"),
        "41" to Entry("瑞士", "Europe/Zurich"),
        "43" to Entry("奥地利", "Europe/Vienna"),
        "46" to Entry("瑞典", "Europe/Stockholm"),
        "47" to Entry("挪威", "Europe/Oslo"),
        "45" to Entry("丹麦", "Europe/Copenhagen"),
        "358" to Entry("芬兰", "Europe/Helsinki"),
        "48" to Entry("波兰", "Europe/Warsaw"),
        "420" to Entry("捷克", "Europe/Prague"),
        "30" to Entry("希腊", "Europe/Athens"),
        "40" to Entry("罗马尼亚", "Europe/Bucharest"),
        "36" to Entry("匈牙利", "Europe/Budapest"),
        "7" to Entry("俄罗斯", "Europe/Moscow"),
        "90" to Entry("土耳其", "Europe/Istanbul"),
        "380" to Entry("乌克兰", "Europe/Kyiv"),
        "971" to Entry("阿联酋", "Asia/Dubai"),
        "966" to Entry("沙特阿拉伯", "Asia/Riyadh"),
        "974" to Entry("卡塔尔", "Asia/Qatar"),
        "965" to Entry("科威特", "Asia/Kuwait"),
        "968" to Entry("阿曼", "Asia/Muscat"),
        "973" to Entry("巴林", "Asia/Bahrain"),
        "962" to Entry("约旦", "Asia/Amman"),
        "961" to Entry("黎巴嫩", "Asia/Beirut"),
        "964" to Entry("伊拉克", "Asia/Baghdad"),
        "98" to Entry("伊朗", "Asia/Tehran"),
        "972" to Entry("以色列", "Asia/Jerusalem"),
        "20" to Entry("埃及", "Africa/Cairo"),
        "27" to Entry("南非", "Africa/Johannesburg"),
        "234" to Entry("尼日利亚", "Africa/Lagos"),
        "254" to Entry("肯尼亚", "Africa/Nairobi"),
        "255" to Entry("坦桑尼亚", "Africa/Dar_es_Salaam"),
        "256" to Entry("乌干达", "Africa/Kampala"),
        "233" to Entry("加纳", "Africa/Accra"),
        "212" to Entry("摩洛哥", "Africa/Casablanca"),
        "213" to Entry("阿尔及利亚", "Africa/Algiers"),
        "216" to Entry("突尼斯", "Africa/Tunis"),
        "1" to Entry("美国/加拿大", "America/New_York"),
        "52" to Entry("墨西哥", "America/Mexico_City"),
        "55" to Entry("巴西", "America/Sao_Paulo"),
        "54" to Entry("阿根廷", "America/Argentina/Buenos_Aires"),
        "56" to Entry("智利", "America/Santiago"),
        "57" to Entry("哥伦比亚", "America/Bogota"),
        "51" to Entry("秘鲁", "America/Lima"),
        "58" to Entry("委内瑞拉", "America/Caracas"),
        "593" to Entry("厄瓜多尔", "America/Guayaquil")
    ).sortedByDescending { it.first.length }

    private val cache = HashMap<String, ContactLocale>()

    @Synchronized
    fun resolve(context: Context, jid: String): ContactLocale? {
        cache[jid]?.let { return it }
        val msisdn = phoneNumber(context, jid) ?: return null
        val entry = entries.firstOrNull { msisdn.startsWith(it.first) }?.second ?: return null
        return ContactLocale(entry.country, entry.zoneId).also { cache[jid] = it }
    }

    private fun phoneNumber(context: Context, jid: String): String? {
        if (jid.endsWith("@s.whatsapp.net")) {
            return jid.substringBefore('@').substringBefore(':').filter { it.isDigit() }
        }
        if (!jid.endsWith("@lid")) return null
        val lid = jid.substringBefore('@').substringBefore(':')
        val file = File(context.filesDir, "wa_mobile.db")
        if (!file.isFile) return null
        return try {
            SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
                db.rawQuery(
                    "SELECT phone_number FROM lid_pn_mapping WHERE lid = ? LIMIT 1",
                    arrayOf(lid)
                ).use { cursor ->
                    if (!cursor.moveToFirst()) return null
                    val raw = cursor.getString(0) ?: return null
                    raw.substringBefore('@').substringBefore(':').filter { it.isDigit() }
                }
            }
        } catch (_: Throwable) {
            null
        }
    }
}

internal fun contactUtcLabel(zoneId: String, nowMillis: Long): String {
    val offset = ZoneId.of(zoneId).rules.getOffset(Instant.ofEpochMilli(nowMillis)).totalSeconds
    val sign = if (offset >= 0) "+" else "−"
    val abs = abs(offset)
    val hours = abs / 3600
    val minutes = (abs % 3600) / 60
    return if (minutes == 0) "UTC$sign$hours" else "UTC$sign$hours:${minutes.toString().padStart(2, '0')}"
}

internal fun contactTimeText(zoneId: String, nowMillis: Long): String =
    DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
        .withZone(ZoneId.of(zoneId))
        .format(Instant.ofEpochMilli(nowMillis))
