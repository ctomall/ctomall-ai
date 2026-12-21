package com.ctomall.waweb.data

import java.util.Locale

/** Media message types that can be downloaded/displayed through the real bridge. */
internal fun isMediaMessageType(msgType: String): Boolean =
    msgType.uppercase(Locale.ROOT) in setOf(
        "IMAGE", "GIF", "VIDEO", "PTT", "AUDIO", "STICKER", "DOCUMENT",
    )

/** Types rendered as a local bitmap when MEDIA_DOWNLOADED provides a readable localPath. */
internal fun isImageMediaType(msgType: String): Boolean =
    msgType.uppercase(Locale.ROOT) in setOf("IMAGE", "GIF", "STICKER")

/** Voice notes / audio messages playable with Android MediaPlayer once downloaded. */
internal fun isAudioMediaType(msgType: String): Boolean =
    msgType.uppercase(Locale.ROOT) in setOf("PTT", "AUDIO")
