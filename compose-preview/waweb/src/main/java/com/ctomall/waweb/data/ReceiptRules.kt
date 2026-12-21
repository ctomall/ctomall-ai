package com.ctomall.waweb.data

import java.util.Locale

/**
 * Pure receipt-type → message-status rules.
 *
 * READ_SELF / PLAYED_SELF are own-primary-device read-sync receipts
 * (isPrimaryActive), never the peer reading our outgoing message.
 * Unknown receipt types (e.g. "peer_msg") are ignored.
 */
internal fun receiptStatusFor(receiptType: String): MessageStatus? =
    when (receiptType.uppercase(Locale.ROOT)) {
        "SENDER" -> MessageStatus.Sent
        "DELIVERED" -> MessageStatus.Delivered
        "READ" -> MessageStatus.Read
        else -> null
    }
