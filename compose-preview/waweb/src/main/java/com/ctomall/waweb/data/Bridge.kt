package com.ctomall.waweb.data

import kotlinx.coroutines.flow.Flow

/**
 * Events are the only way a bridge is allowed to change message state. In
 * particular, a successful send request is not a delivery receipt.
 */
sealed interface BridgeEvent {
    data class ConnectionChanged(
        val state: ConnectionState,
        val selfJid: String? = null,
        val error: String? = null,
    ) : BridgeEvent

    data class QrChanged(val payload: String?) : BridgeEvent

    data class ChatsReplaced(val chats: List<WebChat>) : BridgeEvent

    data class MessagesReplaced(
        val chatId: String,
        val messages: List<WebMessage>,
    ) : BridgeEvent

    data class MessageAdded(val message: WebMessage) : BridgeEvent

    data class MessageChanged(
        val chatId: String,
        val messageId: String,
        val status: MessageStatus? = null,
        val text: String? = null,
        val edited: Boolean? = null,
        val revoked: Boolean? = null,
        val reactions: List<MessageReaction>? = null,
        val mediaState: String? = null,
        val mediaLocalPath: String? = null,
        val mediaError: String? = null,
    ) : BridgeEvent

    data class MessageRemoved(
        val chatId: String,
        val messageId: String,
    ) : BridgeEvent

    data class TypingChanged(
        val chatId: String,
        val name: String? = null,
        val active: Boolean,
    ) : BridgeEvent

    data class Error(val message: String) : BridgeEvent
}

data class BridgeSendAck(
    val accepted: Boolean,
    /** Optional server identifier; a demo bridge can reuse the client id. */
    val remoteId: String? = null,
    val error: String? = null,
)

/**
 * Project-owned bridge contract. A future Wupp adapter implements this
 * interface; no Wupp type leaks into the UI or the store.
 *
 * `sendText` returning accepted=true means the bridge took ownership of the
 * request. Delivery must arrive later as MessageChanged events.
 */
interface WhatsAppBridge {
    val isDemo: Boolean
    val events: Flow<BridgeEvent>
    suspend fun start()
    suspend fun requestQr()
    suspend fun sendText(
        chatId: String,
        text: String,
        replyToMessageId: String? = null,
        clientId: String,
    ): BridgeSendAck

    suspend fun markRead(chatId: String, messageIds: List<String>)
    suspend fun deleteLocal(chatId: String, messageId: String): Boolean
    /** v1.6.0 conversation actions wired to the protocol bridge. Return true when the native call was accepted. */
    suspend fun setPinned(chatId: String, pinned: Boolean): Boolean
    suspend fun setMuted(chatId: String, muted: Boolean): Boolean
    suspend fun setArchived(chatId: String, archived: Boolean): Boolean
    /** v1.7.0 message actions wired to the protocol bridge; state changes arrive via MessageChanged. */
    suspend fun revokeMessage(chatId: String, messageId: String): Boolean
    suspend fun editMessage(chatId: String, messageId: String, newText: String): Boolean
    suspend fun sendReaction(chatId: String, messageId: String, emoji: String): Boolean
    /** v1.8.0 requests the real bridge to download a message's media; progress arrives via MessageChanged. */
    suspend fun requestMediaDownload(chatId: String, messageId: String): Boolean
    /** v1.9.0 contacts/new-chat/group info wired to the protocol bridge. */
    suspend fun verifyPhoneNumbers(phonesCsv: String): List<PhoneLookupResult>
    suspend fun syncContacts(): Boolean
    suspend fun fetchGroupSummary(groupJid: String): GroupSummary?
    /** v1.12.0 outgoing image: filePath is an app-readable local file; ack + MessageChanged drive UI. */
    suspend fun sendMedia(
        chatId: String,
        filePath: String,
        mimeType: String,
        caption: String,
        clientId: String,
    ): BridgeSendAck
    /** v1.13.1: resolve display names for group participant JIDs (whatsbridge resolve_participant_names_json). */
    suspend fun resolveParticipantNames(jids: List<String>): Map<String, String>
    suspend fun stop()
}
