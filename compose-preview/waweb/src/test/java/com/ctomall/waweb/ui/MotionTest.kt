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
}
