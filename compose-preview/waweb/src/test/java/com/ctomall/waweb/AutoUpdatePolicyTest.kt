package com.ctomall.waweb

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoUpdatePolicyTest {
    private val interval = 6L * 60L * 60L * 1000L

    @Test
    fun firstLaunchAlwaysChecks() {
        assertTrue(shouldAutoCheck(1_000_000L, 0L, interval))
    }

    @Test
    fun recentCheckIsThrottledUntilIntervalElapsed() {
        val now = 100_000_000L
        assertFalse(shouldAutoCheck(now, now - 60_000L, interval))
        assertFalse(shouldAutoCheck(now, now - interval + 1L, interval))
        assertTrue(shouldAutoCheck(now, now - interval, interval))
        assertTrue(shouldAutoCheck(now, now - interval - 1L, interval))
    }

    @Test
    fun clockRollbackDoesNotSpinCheck() {
        val now = 5_000_000L
        val future = now + interval
        assertFalse(shouldAutoCheck(now, future, interval))
    }
}
