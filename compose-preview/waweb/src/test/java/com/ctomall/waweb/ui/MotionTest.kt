package com.ctomall.waweb.ui

import com.ctomall.waweb.data.MessageReaction
import org.junit.Assert.assertEquals
import org.junit.Test

class MotionTest {
    @Test
    fun reactionSummaryCountsRepeatedEmoji() {
        val reactions = listOf(
            MessageReaction("👍", "a", "Alice"),
            MessageReaction("👍", "b", "Bob"),
            MessageReaction("❤️", "c", "Carol"),
        )
        assertEquals("👍 2  ❤️", reactionSummaryLabel(reactions))
    }

    @Test
    fun reactionSummarySingleEmojiHasNoCount() {
        assertEquals("👍", reactionSummaryLabel(listOf(MessageReaction("👍", "me", fromMe = true))))
        assertEquals("", reactionSummaryLabel(emptyList()))
    }

    @Test
    fun pageTransitionParametersStayWithinMotionBudget() {
        org.junit.Assert.assertTrue(MotionTokens.PAGE_FADE_MS in 200..450)
        org.junit.Assert.assertTrue(MotionTokens.PAGE_FADE_OUT_MS in 100..450)
        org.junit.Assert.assertTrue(MotionTokens.PAGE_SCALE_FROM in 0.9f..1f)
        org.junit.Assert.assertTrue(MotionTokens.NAV_FADE_MS in 200..450)
    }
}
