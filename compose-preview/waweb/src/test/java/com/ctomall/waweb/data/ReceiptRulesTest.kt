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
}
