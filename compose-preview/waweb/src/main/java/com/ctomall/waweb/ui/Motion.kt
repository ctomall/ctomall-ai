package com.ctomall.waweb.ui

import com.ctomall.waweb.data.MessageReaction

/** Externally tunable motion parameters (UI Motion: one effect per pass, reaction pop). */
object MotionTokens {
    const val REACTION_SCALE_FROM = 0.72f
    const val REACTION_STIFFNESS = 500f
    const val REACTION_DAMPING = 0.55f
    const val REACTION_FADE_MS = 180
    const val EASE_OUT_X1 = 0.22f
    const val EASE_OUT_Y1 = 1f
    const val EASE_OUT_X2 = 0.36f
    const val EASE_OUT_Y2 = 1f
    const val NAV_ICON_SCALE_FROM = 0.92f
    const val NAV_STIFFNESS = 500f
    const val NAV_DAMPING = 0.62f
    const val NAV_FADE_MS = 200
    const val PAGE_FADE_MS = 220
    const val PAGE_FADE_OUT_MS = 120
    const val PAGE_SCALE_FROM = 0.985f
}

/** Aggregates the received reactions for the reaction strip, e.g. "👍 2  ❤️". */
internal fun reactionSummaryLabel(reactions: List<MessageReaction>): String =
    reactions.groupingBy { it.emoji }
        .eachCount()
        .entries
        .joinToString("  ") { (emoji, count) -> if (count > 1) "$emoji $count" else emoji }
