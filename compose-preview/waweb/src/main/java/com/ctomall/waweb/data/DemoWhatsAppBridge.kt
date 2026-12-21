package com.ctomall.waweb.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.io.File

/**
 * Deterministic, local-only bridge used by the prototype. It emits exactly the
 * same event types a real adapter must emit. It never connects to WhatsApp.
 */
class DemoWhatsAppBridge(
    private val scope: CoroutineScope,
    private val voiceNoteFile: File? = null,
) : WhatsAppBridge {
    override val isDemo: Boolean = true

    private val _events = MutableSharedFlow<BridgeEvent>(
        extraBufferCapacity = 128,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val events: Flow<BridgeEvent> = _events.asSharedFlow()

    private var started = false
    private var linked = false
    private var generation = 0
    private var nonce = 0
    private var incomingCounter = 0
    private var demoChats: List<WebChat> = emptyList()
    init {
        voiceNoteFile?.let { file ->
            runCatching { if (!file.exists()) file.writeBytes(demoVoiceNoteWavBytes()) }
        }
    }

    override suspend fun start() {
        if (started) return
        started = true
        generation += 1
        _events.emit(BridgeEvent.ConnectionChanged(ConnectionState.Starting))
        launchQr()
    }

    override suspend fun requestQr() {
        if (linked) return
        generation += 1
        _events.emit(BridgeEvent.QrChanged(null))
        _events.emit(BridgeEvent.ConnectionChanged(ConnectionState.Starting))
        launchQr()
    }

    private fun launchQr() {
        val session = generation
        scope.launch {
            delay(QR_DELAY_MS)
            if (linked || session != generation) return@launch
            nonce += 1
            _events.emit(
                BridgeEvent.QrChanged(
                    "waweb-demo://qr?nonce=$nonce&notice=not-a-real-login-code",
                ),
            )
            _events.emit(BridgeEvent.ConnectionChanged(ConnectionState.QrReady))
        }
    }

    /** Called only by the "Explore demo chats" affordance on the link screen. */
    suspend fun enterDemo() {
        if (linked) return
        linked = true
        generation += 1
        _events.emit(BridgeEvent.QrChanged(null))
        _events.emit(
            BridgeEvent.ConnectionChanged(
                state = ConnectionState.Connected,
                selfJid = "demo:self",
            ),
        )
        demoChats = DemoFixtures.chats()
        _events.emit(BridgeEvent.ChatsReplaced(demoChats))
        val voicePath = voiceNoteFile?.takeIf { it.exists() }?.absolutePath
        DemoFixtures.messages(voicePath = voicePath).forEach { (chatId, messages) ->
            _events.emit(BridgeEvent.MessagesReplaced(chatId, messages))
        }
    }

    /** Closes the demo session and returns to a fresh demo QR. */
    suspend fun returnToLink() {
        linked = false
        generation += 1
        _events.emit(BridgeEvent.QrChanged(null))
        _events.emit(BridgeEvent.ConnectionChanged(ConnectionState.Starting))
        launchQr()
    }

    override suspend fun sendText(
        chatId: String,
        text: String,
        replyToMessageId: String?,
        clientId: String,
    ): BridgeSendAck {
        if (!linked) return BridgeSendAck(false, error = "demo-not-linked")
        if (text.isBlank()) return BridgeSendAck(false, error = "empty-text")
        val session = generation
        scope.launch {
            delay(320)
            if (session != generation || !linked) return@launch
            _events.emit(
                BridgeEvent.MessageChanged(
                    chatId = chatId,
                    messageId = clientId,
                    status = MessageStatus.Sent,
                ),
            )
            delay(850)
            if (session != generation || !linked) return@launch
            _events.emit(
                BridgeEvent.MessageChanged(
                    chatId = chatId,
                    messageId = clientId,
                    status = MessageStatus.Delivered,
                ),
            )
            delay(1_500)
            if (session != generation || !linked) return@launch
            _events.emit(
                BridgeEvent.MessageChanged(
                    chatId = chatId,
                    messageId = clientId,
                    status = MessageStatus.Read,
                ),
            )
        }
        return BridgeSendAck(accepted = true, remoteId = clientId)
    }

    override suspend fun markRead(chatId: String, messageIds: List<String>) {
        // The demo store already clears its local unread badge on open.
    }

    override suspend fun deleteLocal(chatId: String, messageId: String): Boolean {
        if (!linked) return false
        _events.emit(BridgeEvent.MessageRemoved(chatId, messageId))
        return true
    }

    private suspend fun updateDemoChat(chatId: String, transform: (WebChat) -> WebChat): Boolean {
        if (!linked) return false
        if (demoChats.none { it.id == chatId }) return false
        demoChats = demoChats.map { if (it.id == chatId) transform(it) else it }
        _events.emit(BridgeEvent.ChatsReplaced(demoChats))
        return true
    }

    override suspend fun setPinned(chatId: String, pinned: Boolean): Boolean =
        updateDemoChat(chatId) { it.copy(isPinned = pinned) }

    override suspend fun setMuted(chatId: String, muted: Boolean): Boolean =
        updateDemoChat(chatId) { it.copy(isMuted = muted) }

    override suspend fun setArchived(chatId: String, archived: Boolean): Boolean =
        updateDemoChat(chatId) { it.copy(isArchived = archived) }

    override suspend fun revokeMessage(chatId: String, messageId: String): Boolean {
        if (!linked) return false
        _events.emit(
            BridgeEvent.MessageChanged(
                chatId = chatId,
                messageId = messageId,
                text = REVOKED_TEXT,
                revoked = true,
            ),
        )
        return true
    }

    override suspend fun editMessage(chatId: String, messageId: String, newText: String): Boolean {
        if (!linked || newText.isBlank()) return false
        _events.emit(
            BridgeEvent.MessageChanged(
                chatId = chatId,
                messageId = messageId,
                text = newText.trim(),
                edited = true,
            ),
        )
        return true
    }

    override suspend fun sendReaction(chatId: String, messageId: String, emoji: String): Boolean {
        if (!linked) return false
        val reactions = if (emoji.isBlank()) {
            emptyList()
        } else {
            listOf(MessageReaction(emoji, senderKey = "me", fromMe = true))
        }
        _events.emit(
            BridgeEvent.MessageChanged(
                chatId = chatId,
                messageId = messageId,
                reactions = reactions,
            ),
        )
        return true
    }

    override suspend fun requestMediaDownload(chatId: String, messageId: String): Boolean {
        if (!linked) return false
        _events.emit(
            BridgeEvent.MessageChanged(
                chatId = chatId,
                messageId = messageId,
                mediaState = "FAILED",
                mediaError = "demo-no-real-media",
            ),
        )
        return true
    }

    override suspend fun verifyPhoneNumbers(phonesCsv: String): List<PhoneLookupResult> {
        val queries = phonesCsv.split(',').map { it.trim() }.filter { it.isNotEmpty() }
        return queries.map { query ->
            if (query.contains("0000")) {
                PhoneLookupResult(query = query, jid = "unregistered@demo.local", isIn = false)
            } else {
                PhoneLookupResult(
                    query = query,
                    jid = "member1@demo.local",
                    isIn = true,
                    businessName = "Demo on WhatsApp",
                )
            }
        }
    }
    override suspend fun syncContacts(): Boolean = linked
    override suspend fun fetchGroupSummary(groupJid: String): GroupSummary? {
        val chat = DemoFixtures.chats().firstOrNull { it.id == groupJid && it.isGroup } ?: return null
        val members = when (groupJid) {
            "design" -> listOf(
                "Aisha Khan" to true, "Maya Chen" to false, "Luca Bianchi" to false, "Elena Rossi" to false,
            )
            "weekend" -> listOf(
                "Luca Bianchi" to true, "Maya Chen" to false, "Aisha Khan" to false, "Elena Rossi" to false,
            )
            "book-club" -> listOf("Priya Nair" to true, "Maya Chen" to false, "Elena Rossi" to false)
            "old-projects" -> listOf("Jon Bell" to true, "Maya Chen" to false, "Luca Bianchi" to false)
            else -> emptyList()
        }
        val participants = listOf(
            GroupParticipant("me@demo.local", name = "Me (demo)", isAdmin = true),
        ) + members.mapIndexed { index, (name, admin) ->
            GroupParticipant("member${index + 1}@demo.local", name = name, isAdmin = admin)
        }
        return GroupSummary(
            jid = groupJid,
            subject = chat.name,
            description = "Demo group · local fixtures only",
            participantCount = participants.size,
            participants = participants,
        )
    }
    override suspend fun sendMedia(
        chatId: String,
        filePath: String,
        mimeType: String,
        caption: String,
        clientId: String,
    ): BridgeSendAck {
        if (!linked) return BridgeSendAck(false, error = "demo-not-linked")
        val session = generation
        scope.launch {
            delay(350)
            if (session != generation || !linked) return@launch
            _events.emit(
                BridgeEvent.MessageChanged(
                    chatId = chatId,
                    messageId = clientId,
                    status = MessageStatus.Sent,
                ),
            )
            delay(700)
            if (session != generation || !linked) return@launch
            _events.emit(
                BridgeEvent.MessageChanged(
                    chatId = chatId,
                    messageId = clientId,
                    status = MessageStatus.Delivered,
                ),
            )
            delay(900)
            if (session != generation || !linked) return@launch
            _events.emit(
                BridgeEvent.MessageChanged(
                    chatId = chatId,
                    messageId = clientId,
                    status = MessageStatus.Read,
                ),
            )
        }
        return BridgeSendAck(accepted = true, remoteId = clientId)
    }
    override suspend fun resolveParticipantNames(jids: List<String>): Map<String, String> = emptyMap()

    /**
     * Demo-only control: show a typing indicator, then add a local incoming
     * message. Real adapters never call this helper.
     */
    fun simulateIncoming(chatId: String) {
        if (!linked) return
        val chat = DemoFixtures.chats().firstOrNull { it.id == chatId } ?: return
        val sender = when (chatId) {
            "design" -> "Aisha Khan"
            "weekend" -> "Luca Bianchi"
            "book-club" -> "Priya Nair"
            "old-projects" -> "Jon Bell"
            else -> chat.name
        }
        val session = generation
        scope.launch {
            _events.emit(BridgeEvent.TypingChanged(chatId, sender, active = true))
            delay(1_100)
            if (session != generation || !linked) return@launch
            incomingCounter += 1
            val now = System.currentTimeMillis()
            val message = WebMessage(
                id = "demo-in-$incomingCounter-$now",
                chatId = chatId,
                fromMe = false,
                text = DemoFixtures.incomingText(chatId),
                timestamp = now,
                senderName = sender,
                status = MessageStatus.Read,
            )
            _events.emit(BridgeEvent.TypingChanged(chatId, null, active = false))
            _events.emit(BridgeEvent.MessageAdded(message))
        }
    }

    override suspend fun stop() {
        started = false
        linked = false
        generation += 1
    }

    private companion object {
        const val QR_DELAY_MS = 380L
        const val REVOKED_TEXT = "此消息已撤回"
    }
}
