package com.ctomall.waweb.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReceiptRulesTest {
    @Test
    fun peerReadMapsToRead() {
        assertEquals(MessageStatus.Read, receiptStatusFor("READ"))
        assertEquals(MessageStatus.Read, receiptStatusFor("read"))
    }

    @Test
    fun ownDeviceReadSyncIsNeverPeerRead() {
        assertNull(receiptStatusFor("READ_SELF"))
        assertNull(receiptStatusFor("PLAYED_SELF"))
    }

    @Test
    fun deliverySenderAndUnknownReceipts() {
        assertEquals(MessageStatus.Delivered, receiptStatusFor("DELIVERED"))
        assertEquals(MessageStatus.Sent, receiptStatusFor("SENDER"))
        assertNull(receiptStatusFor("peer_msg"))
        assertNull(receiptStatusFor(""))
    }

    @Test
    fun persistedServerToLocalMappingResolvesLocalBubbleAfterReload() {
        val loadedFromDisk = mapOf(
            "3EB09C216E6C680E1D9998" to "local-233a2941-3552-4994-8166-f430d7365bf3",
        )
        assertEquals(
            "local-233a2941-3552-4994-8166-f430d7365bf3",
            resolveReceiptLocalId("3EB09C216E6C680E1D9998", loadedFromDisk),
        )
        // Server-id messages from another linked device resolve to themselves.
        assertEquals(
            "3AFA8BC593BDF9823EF0",
            resolveReceiptLocalId("3AFA8BC593BDF9823EF0", loadedFromDisk),
        )
        // Pre-fix / unknown ids fall back to the raw id (no crash).
        assertEquals(
            "3EB0A979605DBB4B265849",
            resolveReceiptLocalId("3EB0A979605DBB4B265849", emptyMap()),
        )
    }
}
