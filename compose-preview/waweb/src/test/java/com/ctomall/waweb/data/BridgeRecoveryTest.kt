package com.ctomall.waweb.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BridgeRecoveryTest {
    @Test
    fun serverVerdictAndDeadRuntimeRequireReinit() {
        assertTrue(isTerminalBridgeConnectError("session halted by server verdict — re-link or update client"))
        assertTrue(isTerminalBridgeConnectError("bot runner exited — reinitialize required"))
        assertTrue(isTerminalBridgeConnectError("client not initialized"))
    }

    @Test
    fun retryableErrorsDoNotReinitialize() {
        assertFalse(isTerminalBridgeConnectError("rate limited — waiting out server backoff"))
        assertFalse(isTerminalBridgeConnectError("network unavailable"))
        assertFalse(isTerminalBridgeConnectError(""))
    }
}
