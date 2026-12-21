package com.ctomall.waweb.data

import java.util.Locale

/**
 * v1.2.2 media MVP: non-text messages without a text body become a readable
 * placeholder bubble instead of an empty-body skip. Actual media download /
 * rendering is not implemented yet; captions are kept as the message text.
 */
internal fun mediaPlaceholderFor(
    msgType: String,
    fileName: String = "",
    durationSec: Int = 0,
): String? {
    val type = msgType.uppercase(Locale.ROOT)
    val name = fileName.trim()
    return when (type) {
        "IMAGE", "GIF" -> if (name.isNotEmpty()) "📷 图片 · $name" else "📷 图片"
        "VIDEO" -> if (name.isNotEmpty()) "🎥 视频 · $name" else "🎥 视频"
        "PTT", "AUDIO" -> if (durationSec > 0) "🎤 语音 · ${durationSec}s" else "🎤 语音"
        "STICKER" -> "📌 贴纸"
        "DOCUMENT" -> if (name.isNotEmpty()) "📄 文件 · $name" else "📄 文件"
        else -> null
    }
}
