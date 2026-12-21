package com.ctomall.waweb.data

import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WebUiState(
    val connection: ConnectionState = ConnectionState.Starting,
    val qrPayload: String? = null,
    val isDemoTransport: Boolean = false,
    val selfJid: String? = null,
    val chats: List<WebChat> = emptyList(),
    val messagesByChat: Map<String, List<WebMessage>> = emptyMap(),
    val activeChatId: String? = null,
    val typingByChat: Map<String, String> = emptyMap(),
    val linkError: String? = null,
    val contactLookup: List<PhoneLookupResult> = emptyList(),
    val contactLookupError: String? = null,
    val contactSyncing: Boolean = false,
    val groupSummary: GroupSummary? = null,
    val groupSummaryLoading: Boolean = false,
    val groupSummaryError: String? = null,
) {
    val isLinked: Boolean get() = connection == ConnectionState.Connected
    val isDemoSession: Boolean get() = isLinked && isDemoTransport
    val activeChat: WebChat? get() = chats.firstOrNull { it.id == activeChatId }
    val activeMessages: List<WebMessage> get() = messagesByChat[activeChatId].orEmpty()
    val archivedChats: List<WebChat> get() = chats.filter { it.isArchived }
}

/**
 * Owns all optimistic UI state and merges bridge events. ACKs—not the return
 * value of sendText—drive the delivery/read state of outgoing messages.
 */
class WebClientStore(
    private val bridge: WhatsAppBridge,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow(WebUiState(isDemoTransport = bridge.isDemo))
    val state: StateFlow<WebUiState> = _state.asStateFlow()

    private var collectJob: Job? = null
    private var started = false

    fun start() {
        if (started) return
        started = true
        collectJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            bridge.events.collect { onEvent(it) }
        }
        scope.launch { bridge.start() }
    }

    fun requestQr() {
        scope.launch { bridge.requestQr() }
    }

    fun enterDemo() {
        val demo = bridge as? DemoWhatsAppBridge ?: return
        scope.launch { demo.enterDemo() }
    }

    fun leaveDemo() {
        val demo = bridge as? DemoWhatsAppBridge ?: return
        _state.value = WebUiState(
            connection = ConnectionState.Starting,
            isDemoTransport = true,
        )
        scope.launch { demo.returnToLink() }
    }

    fun openChat(chatId: String) {
        val before = _state.value
        val pendingReceiptIds = before.messagesByChat[chatId]
            .orEmpty()
            .filterNot { it.fromMe }
            .map { it.id }
        _state.update { current ->
            current.copy(
                activeChatId = chatId,
                chats = current.chats.map { chat ->
                    if (chat.id == chatId) chat.copy(unreadCount = 0) else chat
                },
            )
        }
        if (pendingReceiptIds.isNotEmpty()) {
            scope.launch { bridge.markRead(chatId, pendingReceiptIds) }
        }
    }

    fun closeChat() {
        _state.update { it.copy(activeChatId = null) }
    }

    fun clearLinkError() {
        _state.update { it.copy(linkError = null) }
    }

    fun sendMessage(chatId: String, rawText: String, replyToMessageId: String? = null) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        val current = _state.value
        val chat = current.chats.firstOrNull { it.id == chatId } ?: return
        val reply = replyToMessageId?.let { parentId ->
            current.messagesByChat[chatId]
                ?.firstOrNull { it.id == parentId }
                ?.let { parent ->
                    MessageReply(
                        messageId = parent.id,
                        senderName = if (parent.fromMe) null else parent.senderName ?: chat.name,
                        preview = parent.text.replace('\n', ' ').take(140),
                    )
                }
        }
        val clientId = "local-${UUID.randomUUID()}"
        val optimistic = WebMessage(
            id = clientId,
            chatId = chatId,
            fromMe = true,
            text = text,
            timestamp = System.currentTimeMillis(),
            senderName = null,
            status = MessageStatus.Sending,
            replyTo = reply,
        )
        onEvent(BridgeEvent.MessageAdded(optimistic))
        scope.launch {
            val ack = runCatching {
                bridge.sendText(
                    chatId = chatId,
                    text = text,
                    replyToMessageId = replyToMessageId,
                    clientId = clientId,
                )
            }.getOrElse { error ->
                BridgeSendAck(false, error = error.message ?: error.javaClass.simpleName)
            }
            if (!ack.accepted) {
                onEvent(
                    BridgeEvent.MessageChanged(
                        chatId = chatId,
                        messageId = clientId,
                        status = MessageStatus.Failed,
                    ),
                )
            }
        }
    }

    /** v1.12.0 outgoing image: optimistic local media bubble, then bridge ack/events advance status. */
    fun sendMedia(
        chatId: String,
        filePath: String,
        mimeType: String,
        caption: String = "",
        fileName: String? = null,
    ) {
        val current = _state.value
        if (current.chats.none { it.id == chatId }) return
        val clientId = "local-${UUID.randomUUID()}"
        val kind = when {
            mimeType.startsWith("image/") -> "IMAGE"
            mimeType.startsWith("video/") -> "VIDEO"
            mimeType.startsWith("audio/") -> "AUDIO"
            else -> "DOCUMENT"
        }
        val placeholder = when (kind) {
            "IMAGE" -> "📷 图片"
            "VIDEO" -> "🎥 视频"
            "AUDIO" -> "🎤 语音"
            else -> "📄 文件"
        }
        val optimistic = WebMessage(
            id = clientId,
            chatId = chatId,
            fromMe = true,
            text = caption.trim().ifBlank { placeholder },
            timestamp = System.currentTimeMillis(),
            senderName = null,
            status = MessageStatus.Sending,
            msgType = kind,
            mimeType = mimeType,
            fileName = fileName?.takeIf { it.isNotBlank() } ?: filePath.substringAfterLast('/').takeIf { it.isNotBlank() },
            localPath = filePath,
            mediaState = "DOWNLOADED",
        )
        onEvent(BridgeEvent.MessageAdded(optimistic))
        scope.launch {
            val ack = runCatching {
                bridge.sendMedia(chatId, filePath, mimeType, caption.trim(), clientId)
            }.getOrElse { error ->
                BridgeSendAck(false, error = error.message ?: error.javaClass.simpleName)
            }
            if (!ack.accepted) {
                onEvent(
                    BridgeEvent.MessageChanged(
                        chatId = chatId,
                        messageId = clientId,
                        status = MessageStatus.Failed,
                    ),
                )
            }
        }
    }

    fun deleteMessage(chatId: String, messageId: String) {
        scope.launch { bridge.deleteLocal(chatId, messageId) }
    }

    /** v1.6.0 conversation actions: call the bridge; UI updates arrive via ChatsReplaced. */
    fun setPinned(chatId: String, pinned: Boolean, onResult: (Boolean) -> Unit = {}) {
        applyChatFlag(onResult) { bridge.setPinned(chatId, pinned) }
    }

    fun setMuted(chatId: String, muted: Boolean, onResult: (Boolean) -> Unit = {}) {
        applyChatFlag(onResult) { bridge.setMuted(chatId, muted) }
    }

    fun setArchived(chatId: String, archived: Boolean, onResult: (Boolean) -> Unit = {}) {
        applyChatFlag(onResult) { bridge.setArchived(chatId, archived) }
    }

    /** v1.7.0 message actions: call the bridge; UI changes arrive via MessageChanged events. */
    fun revokeMessage(chatId: String, messageId: String, onResult: (Boolean) -> Unit = {}) {
        applyChatFlag(onResult) { bridge.revokeMessage(chatId, messageId) }
    }

    fun editMessage(chatId: String, messageId: String, newText: String, onResult: (Boolean) -> Unit = {}) {
        applyChatFlag(onResult) { bridge.editMessage(chatId, messageId, newText) }
    }

    fun reactToMessage(chatId: String, messageId: String, emoji: String, onResult: (Boolean) -> Unit = {}) {
        applyChatFlag(onResult) { bridge.sendReaction(chatId, messageId, emoji) }
    }

    /** v1.8.0: request real media download; progress/path arrive via MessageChanged. */
    fun requestMediaDownload(chatId: String, messageId: String, onResult: (Boolean) -> Unit = {}) {
        applyChatFlag(onResult) { bridge.requestMediaDownload(chatId, messageId) }
    }

    /** v1.9.0: check phone numbers on WhatsApp (comma separated, server limit 25 per 30s). */
    fun lookupPhoneNumbers(rawCsv: String) {
        val csv = rawCsv.trim()
        if (csv.isEmpty()) return
        _state.update { it.copy(contactLookupError = null) }
        scope.launch {
            val result = runCatching { bridge.verifyPhoneNumbers(csv) }
            val list = result.getOrNull()
            val error = when {
                result.isFailure -> "查询失败：${result.exceptionOrNull()?.message ?: "未连接协议桥"}"
                list.isNullOrEmpty() -> "未查询到结果（请检查号码格式或 30 秒内不要重复查询）"
                else -> null
            }
            _state.update { it.copy(contactLookup = list.orEmpty(), contactLookupError = error) }
        }
    }

    fun syncContacts(onResult: (Boolean) -> Unit = {}) {
        if (_state.value.contactSyncing) return
        _state.update { it.copy(contactSyncing = true) }
        scope.launch {
            val ok = runCatching { bridge.syncContacts() }.getOrDefault(false)
            _state.update { it.copy(contactSyncing = false) }
            onResult(ok)
        }
    }

    /** v1.11.1: load real group info through the protocol bridge for the group-info sheet. */
    fun loadGroupSummary(groupJid: String) {
        if (_state.value.groupSummaryLoading) return
        _state.update { it.copy(groupSummary = null, groupSummaryLoading = true, groupSummaryError = null) }
        scope.launch {
            val result = runCatching { bridge.fetchGroupSummary(groupJid) }
            val rawSummary = result.getOrNull()
            val summary = if (rawSummary != null && rawSummary.participants.isNotEmpty()) {
                val names = runCatching {
                    bridge.resolveParticipantNames(rawSummary.participants.map { it.jid })
                }.getOrDefault(emptyMap())
                rawSummary.copy(
                    participants = rawSummary.participants.map { p ->
                        p.copy(
                            name = p.name ?: names[p.jid] ?: p.phoneJid?.let { names[it] },
                        )
                    },
                )
            } else {
                rawSummary
            }
            val error = when {
                result.isFailure -> "加载群资料失败：${result.exceptionOrNull()?.message ?: "未连接协议桥"}"
                summary == null -> "无法获取群资料（未连接协议桥或该会话不是群聊）"
                else -> null
            }
            _state.update {
                it.copy(groupSummary = summary, groupSummaryLoading = false, groupSummaryError = error)
            }
        }
    }

    fun clearGroupSummary() {
        _state.update { it.copy(groupSummary = null, groupSummaryError = null, groupSummaryLoading = false) }
    }

    private fun applyChatFlag(onResult: (Boolean) -> Unit, action: suspend () -> Boolean) {
        scope.launch {
            val ok = runCatching { action() }.getOrDefault(false)
            onResult(ok)
        }
    }

    fun simulateIncoming(chatId: String? = null) {
        val target = chatId ?: _state.value.activeChatId ?: return
        (bridge as? DemoWhatsAppBridge)?.simulateIncoming(target)
    }

    private fun onEvent(event: BridgeEvent) {
        when (event) {
            is BridgeEvent.ConnectionChanged -> _state.update { state ->
                state.copy(
                    connection = event.state,
                    selfJid = event.selfJid ?: state.selfJid,
                    linkError = event.error ?: if (event.state == ConnectionState.Connected) {
                        null
                    } else {
                        state.linkError
                    },
                )
            }

            is BridgeEvent.QrChanged -> _state.update {
                it.copy(qrPayload = event.payload, linkError = null)
            }

            is BridgeEvent.ChatsReplaced -> _state.update { state ->
                state.copy(
                    chats = event.chats,
                    activeChatId = state.activeChatId?.takeIf { id ->
                        event.chats.any { it.id == id }
                    },
                )
            }

            is BridgeEvent.MessagesReplaced -> _state.update { state ->
                val messages = event.messages.sortedBy { it.timestamp }
                val updatedChat = state.chats
                    .firstOrNull { it.id == event.chatId }
                    ?.let { summarize(it, messages) }
                state.copy(
                    messagesByChat = state.messagesByChat + (event.chatId to messages),
                    chats = if (updatedChat == null) {
                        state.chats
                    } else {
                        state.chats.map { if (it.id == updatedChat.id) updatedChat else it }
                    },
                )
            }

            is BridgeEvent.MessageAdded -> _state.update { state ->
                val message = event.message
                val chat = state.chats.firstOrNull { it.id == message.chatId }
                    ?: return@update state
                val existing = state.messagesByChat[message.chatId].orEmpty()
                if (existing.any { it.id == message.id }) return@update state
                val messages = (existing + message).sortedBy { it.timestamp }
                val unread = when {
                    message.fromMe -> chat.unreadCount
                    state.activeChatId == message.chatId -> 0
                    else -> chat.unreadCount + 1
                }
                val updatedChat = chat.copy(
                    lastText = previewText(chat, message),
                    lastTimestamp = message.timestamp,
                    lastFromMe = message.fromMe,
                    lastStatus = if (message.fromMe) message.status else null,
                    unreadCount = unread,
                )
                state.copy(
                    messagesByChat = state.messagesByChat + (message.chatId to messages),
                    chats = state.chats.map {
                        if (it.id == updatedChat.id) updatedChat else it
                    },
                )
            }

            is BridgeEvent.MessageChanged -> _state.update { state ->
                val messages = state.messagesByChat[event.chatId].orEmpty()
                val index = messages.indexOfFirst { it.id == event.messageId }
                if (index < 0) return@update state
                val previous = messages[index]
                val changed = previous.copy(
                    status = event.status?.let { nextStatus(previous.status, it) }
                        ?: previous.status,
                    text = event.text ?: previous.text,
                    edited = event.edited ?: previous.edited,
                    isRevoked = event.revoked ?: previous.isRevoked,
                    reactions = event.reactions ?: previous.reactions,
                    mediaState = event.mediaState ?: previous.mediaState,
                    localPath = event.mediaLocalPath ?: previous.localPath,
                    mediaError = if (event.mediaState != null) event.mediaError else previous.mediaError,
                )
                val updatedMessages = messages.toMutableList().also { it[index] = changed }
                val isLast = updatedMessages.lastOrNull()?.id == changed.id
                val chat = state.chats.firstOrNull { it.id == event.chatId }
                val updatedChat = if (chat != null && isLast) {
                    summarize(chat, updatedMessages)
                } else {
                    chat
                }
                state.copy(
                    messagesByChat = state.messagesByChat + (event.chatId to updatedMessages),
                    chats = if (updatedChat == null) {
                        state.chats
                    } else {
                        state.chats.map { if (it.id == updatedChat.id) updatedChat else it }
                    },
                )
            }

            is BridgeEvent.MessageRemoved -> _state.update { state ->
                val messages = state.messagesByChat[event.chatId].orEmpty()
                val remaining = messages.filterNot { it.id == event.messageId }
                val chat = state.chats.firstOrNull { it.id == event.chatId }
                val updatedChat = chat?.let { summarize(it, remaining) }
                state.copy(
                    messagesByChat = state.messagesByChat + (event.chatId to remaining),
                    chats = if (updatedChat == null) {
                        state.chats
                    } else {
                        state.chats.map { if (it.id == updatedChat.id) updatedChat else it }
                    },
                )
            }

            is BridgeEvent.TypingChanged -> _state.update { state ->
                val typing = if (event.active) {
                    val name = event.name ?: state.typingByChat[event.chatId] ?: ""
                    state.typingByChat + (event.chatId to name)
                } else {
                    state.typingByChat - event.chatId
                }
                state.copy(typingByChat = typing)
            }

            is BridgeEvent.Error -> _state.update { it.copy(linkError = event.message) }
        }
    }

    private fun previewText(chat: WebChat, message: WebMessage): String {
        if (chat.isGroup && !message.fromMe) {
            val firstName = message.senderName
                ?.trim()
                ?.split(' ')
                ?.firstOrNull()
                .orEmpty()
            return if (firstName.isEmpty()) message.text else "$firstName: ${message.text}"
        }
        return message.text
    }

    private fun summarize(chat: WebChat, messages: List<WebMessage>): WebChat {
        val last = messages.lastOrNull { it.kind != MessageKind.System }
            ?: return chat.copy(
                lastText = "",
                lastTimestamp = 0L,
                lastFromMe = false,
                lastStatus = null,
            )
        return chat.copy(
            lastText = previewText(chat, last),
            lastTimestamp = last.timestamp,
            lastFromMe = last.fromMe,
            lastStatus = if (last.fromMe) last.status else null,
        )
    }

    private fun nextStatus(old: MessageStatus, incoming: MessageStatus): MessageStatus {
        if (incoming == MessageStatus.Failed) return MessageStatus.Failed
        if (old == MessageStatus.Failed) return incoming
        return if (incoming.rank > old.rank) incoming else old
    }

    fun dispose() {
        collectJob?.cancel()
        started = false
    }
}
