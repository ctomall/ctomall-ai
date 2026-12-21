package com.ctomall.waweb.data

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WebClientStoreTest {
    @Test
    fun acceptedSendStaysSendingUntilBridgeEventsAdvanceIt() = runTest {
        val harness = StoreHarness(this)
        harness.emit(
            BridgeEvent.ChatsReplaced(
                listOf(chat(lastText = "Older message", lastTimestamp = 1_000L)),
            ),
        )
        harness.emit(
            BridgeEvent.MessagesReplaced(
                "maya",
                listOf(incoming("old", text = "Older message", timestamp = 1_000L)),
            ),
        )

        harness.store.sendMessage("maya", "Hello from the test")
        val optimistic = harness.store.state.value.messagesByChat.getValue("maya").last()
        assertTrue(optimistic.fromMe)
        assertEquals(MessageStatus.Sending, optimistic.status)
        assertEquals("Hello from the test", harness.store.state.value.chats.first().lastText)
        assertEquals(MessageStatus.Sending, harness.store.state.value.chats.first().lastStatus)

        harness.runCurrent()
        val request = harness.bridge.sent.single()
        assertEquals(optimistic.id, request.clientId)
        assertEquals("Hello from the test", request.text)
        // accepted=true only means the bridge took ownership; it is not a receipt.
        assertEquals(MessageStatus.Sending, harness.lastMessage().status)

        harness.emit(BridgeEvent.MessageChanged("maya", optimistic.id, status = MessageStatus.Sent))
        assertEquals(MessageStatus.Sent, harness.lastMessage().status)

        harness.emit(
            BridgeEvent.MessageChanged("maya", optimistic.id, status = MessageStatus.Delivered),
        )
        assertEquals(MessageStatus.Delivered, harness.lastMessage().status)
        assertEquals(MessageStatus.Delivered, harness.store.state.value.chats.first().lastStatus)

        harness.emit(BridgeEvent.MessageChanged("maya", optimistic.id, status = MessageStatus.Read))
        assertEquals(MessageStatus.Read, harness.lastMessage().status)

        // A late/out-of-order lower receipt must not visually downgrade a read message.
        harness.emit(BridgeEvent.MessageChanged("maya", optimistic.id, status = MessageStatus.Sent))
        assertEquals(MessageStatus.Read, harness.lastMessage().status)
    }

    @Test
    fun rejectedSendBecomesFailed() = runTest {
        val harness = StoreHarness(
            testScope = this,
            ack = BridgeSendAck(false, error = "demo-not-linked"),
        )
        harness.emit(BridgeEvent.ChatsReplaced(listOf(chat())))
        harness.emit(
            BridgeEvent.MessagesReplaced(
                "maya",
                listOf(incoming("old", text = "Older", timestamp = 1_000L)),
            ),
        )

        harness.store.sendMessage("maya", "This should fail")
        harness.runCurrent()

        val failed = harness.lastMessage()
        assertEquals("This should fail", failed.text)
        assertEquals(MessageStatus.Failed, failed.status)
        assertEquals(MessageStatus.Failed, harness.store.state.value.chats.first().lastStatus)
    }

    @Test
    fun openChatMarksIncomingAsReadAndOtherwiseIncomingIncrementsUnread() = runTest {
        val harness = StoreHarness(this)
        harness.emit(
            BridgeEvent.ChatsReplaced(
                listOf(
                    chat(
                        unreadCount = 2,
                        lastText = "Second",
                        lastTimestamp = 2_000L,
                    ),
                ),
            ),
        )
        harness.emit(
            BridgeEvent.MessagesReplaced(
                "maya",
                listOf(
                    incoming("one", text = "First", timestamp = 1_000L),
                    incoming("two", text = "Second", timestamp = 2_000L),
                ),
            ),
        )
        assertEquals(2, harness.store.state.value.chats.first().unreadCount)

        harness.store.openChat("maya")
        assertEquals(0, harness.store.state.value.chats.first().unreadCount)
        harness.runCurrent()
        assertEquals(listOf("one", "two"), harness.bridge.readCalls.single().second)

        // The open chat is read immediately and does not grow its badge.
        harness.emit(
            BridgeEvent.MessageAdded(
                incoming("three", text = "While open", timestamp = 3_000L),
            ),
        )
        assertEquals(0, harness.store.state.value.chats.first().unreadCount)
        assertEquals("While open", harness.store.state.value.chats.first().lastText)

        harness.store.closeChat()
        harness.emit(
            BridgeEvent.MessageAdded(
                incoming("four", text = "While away", timestamp = 4_000L),
            ),
        )
        assertEquals(1, harness.store.state.value.chats.first().unreadCount)
        assertEquals("While away", harness.store.state.value.chats.first().lastText)
    }

    @Test
    fun groupPreviewUsesFirstNameAndRemovingLastMessageRebuildsSummary() = runTest {
        val harness = StoreHarness(this)
        harness.emit(
            BridgeEvent.ChatsReplaced(
                listOf(
                    chat(
                        id = "design",
                        name = "Design Crew",
                        isGroup = true,
                        unreadCount = 0,
                        lastText = "",
                        lastTimestamp = 0L,
                    ),
                ),
            ),
        )
        harness.emit(
            BridgeEvent.MessagesReplaced(
                "design",
                listOf(
                    incoming(
                        id = "g1",
                        chatId = "design",
                        senderName = "Aisha Khan",
                        text = "Updated screens are in Figma",
                        timestamp = 1_000L,
                    ),
                ),
            ),
        )
        assertEquals(
            "Aisha: Updated screens are in Figma",
            harness.store.state.value.chats.first().lastText,
        )

        harness.emit(
            BridgeEvent.MessageAdded(
                incoming(
                    id = "g2",
                    chatId = "design",
                    senderName = "Luca Bianchi",
                    text = "Looks good",
                    timestamp = 2_000L,
                ),
            ),
        )
        assertEquals("Luca: Looks good", harness.store.state.value.chats.first().lastText)
        assertEquals(1, harness.store.state.value.chats.first().unreadCount)

        harness.emit(BridgeEvent.MessageRemoved("design", "g2"))
        val reverted = harness.store.state.value.chats.first()
        assertEquals("Aisha: Updated screens are in Figma", reverted.lastText)
        assertEquals(1_000L, reverted.lastTimestamp)
        assertFalse(reverted.lastFromMe)
        assertEquals(listOf("g1"), harness.store.state.value.messagesByChat.getValue("design").map { it.id })
    }

    @Test
    fun conversationActionsCallBridgeAndMetaEventsUpdateUiState() = runTest {
        val harness = StoreHarness(this)
        harness.emit(BridgeEvent.ChatsReplaced(listOf(chat(name = "Maya Chen"))))

        var pinnedResult: Boolean? = null
        harness.store.setPinned("maya", true) { pinnedResult = it }
        harness.runCurrent()
        assertEquals(listOf("maya" to true), harness.bridge.pinnedCalls)
        assertTrue(pinnedResult == true)

        var mutedResult: Boolean? = null
        harness.store.setMuted("maya", true) { mutedResult = it }
        harness.runCurrent()
        assertEquals(listOf("maya" to true), harness.bridge.mutedCalls)
        assertTrue(mutedResult == true)

        var archivedResult: Boolean? = null
        harness.store.setArchived("maya", true) { archivedResult = it }
        harness.runCurrent()
        assertEquals(listOf("maya" to true), harness.bridge.archivedCalls)
        assertTrue(archivedResult == true)

        // Native/local bridge confirms via ChatsReplaced (or CHAT_META_UPDATE -> ChatsReplaced).
        harness.emit(
            BridgeEvent.ChatsReplaced(
                listOf(chat(isPinned = true, isMuted = true, isArchived = true)),
            ),
        )
        val flagged = harness.store.state.value.chats.single()
        assertTrue(flagged.isPinned)
        assertTrue(flagged.isMuted)
        assertTrue(flagged.isArchived)
        assertEquals(listOf("maya"), harness.store.state.value.archivedChats.map { it.id })

        // Un-archive restores the row to the regular inbox list.
        harness.emit(
            BridgeEvent.ChatsReplaced(listOf(chat(isPinned = true, isMuted = true, isArchived = false))),
        )
        assertTrue(harness.store.state.value.archivedChats.isEmpty())
        assertEquals(1, harness.store.state.value.chats.size)
    }

    @Test
    fun messageActionsCallBridgeAndEventsUpdateEditedRevokedReactions() = runTest {
        val harness = StoreHarness(this)
        harness.emit(BridgeEvent.ChatsReplaced(listOf(chat(lastText = "hi", lastTimestamp = 2_000L))))
        val own = WebMessage(
            id = "local-own",
            chatId = "maya",
            fromMe = true,
            text = "hi",
            timestamp = 2_000L,
            status = MessageStatus.Sent,
        )
        harness.emit(BridgeEvent.MessagesReplaced("maya", listOf(own)))

        var editResult: Boolean? = null
        harness.store.editMessage("maya", "local-own", "edited text") { editResult = it }
        harness.runCurrent()
        assertEquals(listOf(Triple("maya", "local-own", "edited text")), harness.bridge.editCalls)
        assertTrue(editResult == true)
        harness.emit(
            BridgeEvent.MessageChanged("maya", "local-own", text = "edited text", edited = true),
        )
        assertEquals("edited text", harness.lastMessage().text)
        assertTrue(harness.lastMessage().edited)
        assertEquals("edited text", harness.store.state.value.chats.first().lastText)

        var reactionResult: Boolean? = null
        harness.store.reactToMessage("maya", "local-own", "👍") { reactionResult = it }
        harness.runCurrent()
        assertEquals(listOf(Triple("maya", "local-own", "👍")), harness.bridge.reactionCalls)
        assertTrue(reactionResult == true)
        harness.emit(
            BridgeEvent.MessageChanged(
                "maya",
                "local-own",
                reactions = listOf(MessageReaction("👍", "me", fromMe = true)),
            ),
        )
        assertEquals("👍", harness.lastMessage().reactions.single().emoji)
        assertTrue(harness.lastMessage().reactions.single().fromMe)

        var revokeResult: Boolean? = null
        harness.store.revokeMessage("maya", "local-own") { revokeResult = it }
        harness.runCurrent()
        assertEquals(listOf("maya" to "local-own"), harness.bridge.revokeCalls)
        assertTrue(revokeResult == true)
        harness.emit(
            BridgeEvent.MessageChanged(
                "maya",
                "local-own",
                text = "此消息已撤回",
                revoked = true,
            ),
        )
        assertTrue(harness.lastMessage().isRevoked)
        assertEquals("此消息已撤回", harness.lastMessage().text)
        assertEquals("此消息已撤回", harness.store.state.value.chats.first().lastText)
    }

    @Test
    fun mediaDownloadCallsBridgeAndEventsUpdateStateAndLocalPath() = runTest {
        val harness = StoreHarness(this)
        harness.emit(BridgeEvent.ChatsReplaced(listOf(chat())))
        val image = incoming("img-1", text = "📷 图片", timestamp = 2_000L).copy(
            msgType = "IMAGE",
            fileName = "photo.jpg",
            mediaState = null,
        )
        harness.emit(BridgeEvent.MessagesReplaced("maya", listOf(image)))

        var result: Boolean? = null
        harness.store.requestMediaDownload("maya", "img-1") { result = it }
        harness.runCurrent()
        assertEquals(listOf("maya" to "img-1"), harness.bridge.mediaCalls)
        assertTrue(result == true)

        harness.emit(BridgeEvent.MessageChanged("maya", "img-1", mediaState = "DOWNLOADING"))
        assertEquals("DOWNLOADING", harness.lastMessage().mediaState)
        harness.emit(
            BridgeEvent.MessageChanged("maya", "img-1", mediaState = "FAILED", mediaError = "404"),
        )
        assertEquals("FAILED", harness.lastMessage().mediaState)
        assertEquals("404", harness.lastMessage().mediaError)
        harness.emit(
            BridgeEvent.MessageChanged(
                "maya",
                "img-1",
                mediaState = "DOWNLOADED",
                mediaLocalPath = "/data/user/0/com.ctomall.ai/media/img-1.jpg",
            ),
        )
        assertEquals("DOWNLOADED", harness.lastMessage().mediaState)
        assertEquals("/data/user/0/com.ctomall.ai/media/img-1.jpg", harness.lastMessage().localPath)
        assertEquals("IMAGE", harness.lastMessage().msgType)
        assertEquals("photo.jpg", harness.lastMessage().fileName)
    }

    @Test
    fun groupSummaryLoadsThroughBridgeAndClearResetsState() = runTest {
        val harness = StoreHarness(this)
        val summary = GroupSummary(
            jid = "1203@g.us",
            subject = "Ctomall QA",
            description = "test group",
            participantCount = 2,
            participants = listOf(
                GroupParticipant("111@s.whatsapp.net", isAdmin = true),
                GroupParticipant("222@lid"),
            ),
        )
        harness.bridge.groupSummaryResult = summary
        harness.bridge.participantNamesResult = mapOf("111@s.whatsapp.net" to "Alice")
        harness.store.loadGroupSummary("1203@g.us")
        harness.runCurrent()
        val state = harness.store.state.value
        assertEquals("Ctomall QA", state.groupSummary?.subject)
        assertEquals(2, state.groupSummary?.participantCount)
        assertTrue(state.groupSummary?.participants?.first()?.isAdmin == true)
        assertEquals("Alice", state.groupSummary?.participants?.first()?.name)
        assertFalse(state.groupSummaryLoading)
        assertNull(state.groupSummaryError)

        harness.store.clearGroupSummary()
        assertNull(harness.store.state.value.groupSummary)
        assertNull(harness.store.state.value.groupSummaryError)
    }

    @Test
    fun outgoingImageIsOptimisticAndAdvancesOnlyByEvents() = runTest {
        val harness = StoreHarness(this)
        harness.emit(BridgeEvent.ChatsReplaced(listOf(chat())))
        harness.store.sendMedia("maya", "/tmp/photo.jpg", "image/jpeg")
        val optimistic = harness.lastMessage()
        assertTrue(optimistic.fromMe)
        assertEquals("IMAGE", optimistic.msgType)
        assertEquals("/tmp/photo.jpg", optimistic.localPath)
        assertEquals("DOWNLOADED", optimistic.mediaState)
        assertEquals(MessageStatus.Sending, optimistic.status)
        assertEquals("📷 图片", optimistic.text)
        harness.runCurrent()
        assertEquals(
            listOf(Triple("maya", "/tmp/photo.jpg", "image/jpeg")),
            harness.bridge.mediaSendCalls,
        )
        // accepted=true only means the bridge took ownership; the bubble stays Sending.
        assertEquals(MessageStatus.Sending, harness.lastMessage().status)
        harness.emit(BridgeEvent.MessageChanged("maya", optimistic.id, status = MessageStatus.Sent))
        assertEquals(MessageStatus.Sent, harness.lastMessage().status)
    }

    @Test
    fun outgoingImageCarriesDraftCaptionToBridge() = runTest {
        val harness = StoreHarness(this)
        harness.emit(BridgeEvent.ChatsReplaced(listOf(chat())))
        harness.store.sendMedia("maya", "/tmp/photo.jpg", "image/jpeg", "hello caption")
        val optimistic = harness.lastMessage()
        assertEquals("hello caption", optimistic.text)
        assertEquals("IMAGE", optimistic.msgType)
        assertEquals("DOWNLOADED", optimistic.mediaState)
        harness.runCurrent()
        assertEquals(listOf("hello caption"), harness.bridge.mediaSendCaptions)
    }

    @Test
    fun outgoingDocumentUsesDocumentKindAndFilePlaceholder() = runTest {
        val harness = StoreHarness(this)
        harness.emit(BridgeEvent.ChatsReplaced(listOf(chat())))
        harness.store.sendMedia("maya", "/tmp/report.pdf", "application/pdf")
        val optimistic = harness.lastMessage()
        assertTrue(optimistic.fromMe)
        assertEquals("DOCUMENT", optimistic.msgType)
        assertEquals("application/pdf", optimistic.mimeType)
        assertEquals("📄 文件", optimistic.text)
        assertEquals("report.pdf", optimistic.fileName)
        assertEquals("/tmp/report.pdf", optimistic.localPath)
        harness.runCurrent()
        assertEquals(
            listOf(Triple("maya", "/tmp/report.pdf", "application/pdf")),
            harness.bridge.mediaSendCalls,
        )
    }

    @Test
    fun qrAndConnectionEventsAreExposedToTheUiState() = runTest {
        val harness = StoreHarness(this)
        harness.emit(BridgeEvent.QrChanged("waweb-demo://test"))
        harness.emit(BridgeEvent.ConnectionChanged(ConnectionState.QrReady))

        assertTrue(harness.store.state.value.isDemoTransport)
        assertEquals("waweb-demo://test", harness.store.state.value.qrPayload)
        assertEquals(ConnectionState.QrReady, harness.store.state.value.connection)
        assertFalse(harness.store.state.value.isLinked)
    }

    private class StoreHarness(
        private val testScope: TestScope,
        ack: BridgeSendAck = BridgeSendAck(accepted = true),
    ) {
        val bridge = RecordingBridge(ack)
        val store = WebClientStore(bridge, testScope.backgroundScope).also { it.start() }

        suspend fun emit(event: BridgeEvent) {
            bridge.emit(event)
            testScope.runCurrent()
        }

        fun runCurrent() {
            testScope.runCurrent()
        }

        fun lastMessage(): WebMessage =
            store.state.value.messagesByChat.getValue("maya").last()
    }

    private class RecordingBridge(
        private val ack: BridgeSendAck,
    ) : WhatsAppBridge {
        override val isDemo: Boolean = true
        private val _events = MutableSharedFlow<BridgeEvent>(extraBufferCapacity = 128)
        override val events: Flow<BridgeEvent> = _events
        override suspend fun start() = Unit
        override suspend fun requestQr() = Unit

        val sent = mutableListOf<SentRequest>()
        val readCalls = mutableListOf<Pair<String, List<String>>>()
        val pinnedCalls = mutableListOf<Pair<String, Boolean>>()
        val mutedCalls = mutableListOf<Pair<String, Boolean>>()
        val archivedCalls = mutableListOf<Pair<String, Boolean>>()
        val editCalls = mutableListOf<Triple<String, String, String>>()
        val revokeCalls = mutableListOf<Pair<String, String>>()
        val reactionCalls = mutableListOf<Triple<String, String, String>>()
        val mediaCalls = mutableListOf<Pair<String, String>>()
        var groupSummaryResult: GroupSummary? = null
        var participantNamesResult: Map<String, String> = emptyMap()
        val mediaSendCalls = mutableListOf<Triple<String, String, String>>()
        val mediaSendCaptions = mutableListOf<String>()

        override suspend fun sendText(
            chatId: String,
            text: String,
            replyToMessageId: String?,
            clientId: String,
        ): BridgeSendAck {
            sent += SentRequest(chatId, text, replyToMessageId, clientId)
            return ack.copy(accepted = ack.accepted, remoteId = clientId)
        }

        override suspend fun markRead(chatId: String, messageIds: List<String>) {
            readCalls += chatId to messageIds
        }

        override suspend fun deleteLocal(chatId: String, messageId: String): Boolean = true
        override suspend fun setPinned(chatId: String, pinned: Boolean): Boolean {
            pinnedCalls += chatId to pinned
            return true
        }
        override suspend fun setMuted(chatId: String, muted: Boolean): Boolean {
            mutedCalls += chatId to muted
            return true
        }
        override suspend fun setArchived(chatId: String, archived: Boolean): Boolean {
            archivedCalls += chatId to archived
            return true
        }
        override suspend fun revokeMessage(chatId: String, messageId: String): Boolean {
            revokeCalls += chatId to messageId
            return true
        }
        override suspend fun editMessage(chatId: String, messageId: String, newText: String): Boolean {
            editCalls += Triple(chatId, messageId, newText)
            return true
        }
        override suspend fun sendReaction(chatId: String, messageId: String, emoji: String): Boolean {
            reactionCalls += Triple(chatId, messageId, emoji)
            return true
        }
        override suspend fun requestMediaDownload(chatId: String, messageId: String): Boolean {
            mediaCalls += chatId to messageId
            return true
        }
        override suspend fun verifyPhoneNumbers(phonesCsv: String): List<PhoneLookupResult> = emptyList()
        override suspend fun syncContacts(): Boolean = true
        override suspend fun fetchGroupSummary(groupJid: String): GroupSummary? = groupSummaryResult
        override suspend fun sendMedia(
            chatId: String,
            filePath: String,
            mimeType: String,
            caption: String,
            clientId: String,
        ): BridgeSendAck {
            mediaSendCalls += Triple(chatId, filePath, mimeType)
            mediaSendCaptions += caption
            return ack.copy(accepted = ack.accepted, remoteId = clientId)
        }
        override suspend fun resolveParticipantNames(jids: List<String>): Map<String, String> =
            participantNamesResult.filterKeys { it in jids }
        override suspend fun stop() = Unit

        suspend fun emit(event: BridgeEvent) {
            _events.emit(event)
        }
    }

    private data class SentRequest(
        val chatId: String,
        val text: String,
        val replyToId: String?,
        val clientId: String,
    )
}

private fun chat(
    id: String = "maya",
    name: String = "Maya Chen",
    isGroup: Boolean = false,
    isPinned: Boolean = false,
    isMuted: Boolean = false,
    isArchived: Boolean = false,
    unreadCount: Int = 2,
    lastText: String = "",
    lastTimestamp: Long = 0L,
    lastFromMe: Boolean = false,
    lastStatus: MessageStatus? = null,
) = WebChat(
    id = id,
    name = name,
    isGroup = isGroup,
    isPinned = isPinned,
    isMuted = isMuted,
    isArchived = isArchived,
    unreadCount = unreadCount,
    lastText = lastText,
    lastTimestamp = lastTimestamp,
    lastFromMe = lastFromMe,
    lastStatus = lastStatus,
    avatarTone = AvatarTone.Blue,
)

private fun incoming(
    id: String,
    chatId: String = "maya",
    senderName: String = "Maya Chen",
    text: String,
    timestamp: Long,
) = WebMessage(
    id = id,
    chatId = chatId,
    fromMe = false,
    text = text,
    timestamp = timestamp,
    senderName = senderName,
    status = MessageStatus.Read,
)
