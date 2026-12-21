package com.ctomall.waweb.data

import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.ctomall.ai.LegacyExportService
import com.ctomall.waweb.BridgeKeepAliveService
import com.ctomall.waweb.BridgeNotifier
import com.wa.bridge.whatsbridge.Whatsbridge
import java.io.File
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Real bridge backed by the MIT-licensed whatsbridge_rs native library.
 *
 * The native library emits JSON events on a JNI thread. We enqueue events into
 * an unlimited channel so the JNI callback never blocks, then map them to the
 * project-owned BridgeEvent contract. Outgoing sends use a local id from the
 * store; we map that to the server message id and let SENDER/DELIVERED/READ
 * receipts advance the bubble.
 */
class WuppWhatsAppBridge(
    private val context: Context,
) : WhatsAppBridge {
    override val isDemo: Boolean = false

    private val eventChannel = Channel<BridgeEvent>(Channel.UNLIMITED)
    override val events: Flow<BridgeEvent> = eventChannel.receiveAsFlow()
    private val legacyScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val lock = Any()
    private val contacts = mutableMapOf<String, String>()
    private val chats = linkedMapOf<String, WebChat>()
    private val chatForAlt = mutableMapOf<String, String>()
    private val messagesByChat = mutableMapOf<String, MutableList<WebMessage>>()
    private val senderByMessage = mutableMapOf<String, String>()
    private val pendingServerToLocal = mutableMapOf<String, String>()
    private val pendingChatForServer = mutableMapOf<String, String>()
    private val seenIds = mutableSetOf<String>()

    private var started = false
    private var linked = false
    private var selfJid: String? = null
    private var contactEventCount = 0
    @Volatile
    private var loggedOutRecoveryStarted = false

    override suspend fun start() {
        synchronized(lock) {
            if (started) return
            started = true
            loggedOutRecoveryStarted = false
        }
        emit(BridgeEvent.ConnectionChanged(ConnectionState.Starting))
        // v1.3.2 cold-start optimization: Keystore decrypt + cache/server-id load +
        // legacy checks + foreground-service start all happen off the main thread,
        // so the first Compose frame is not blocked by disk/crypto work.
        withContext(Dispatchers.IO) {
            synchronized(lock) { loadServerIdsLocked() }
            BridgeKeepAliveService.start(context)
            ensureSessionMigration()
            ensureLegacyExportAndWait()
            loadSeedIfPresent()
        }
        withContext(Dispatchers.IO) {
            try {
                Whatsbridge.initClient(context.filesDir.absolutePath) { eventType, payload ->
                    try {
                        onNativeEvent(eventType, payload)
                    } catch (t: Throwable) {
                        Log.e(TAG, "native event mapping failed: $eventType", t)
                    }
                }
                val own = Whatsbridge.getOwnJID()
                val loggedIn = Whatsbridge.isLoggedIn()
                if (loggedIn || Whatsbridge.isConnected()) {
                    linked = true
                    if (own.isNotBlank()) selfJid = own
                    emit(BridgeEvent.QrChanged(null))
                    emit(BridgeEvent.ConnectionChanged(ConnectionState.Connected, selfJid = selfJid))
                }
            } catch (t: Throwable) {
                Log.e(TAG, "initClient failed", t)
                emit(BridgeEvent.Error(t.message ?: t.javaClass.simpleName))
                emit(BridgeEvent.ConnectionChanged(ConnectionState.Error, error = t.message))
            }
        }
    }

    override suspend fun requestQr() {
        if (linked) return
        withContext(Dispatchers.IO) {
            val first = runCatching { Whatsbridge.connectClient() }
            val error = first.exceptionOrNull()?.message ?: return@withContext
            if (!isTerminalBridgeConnectError(error)) {
                emit(BridgeEvent.Error(error))
                return@withContext
            }
            // Server verdict / dead runtime: the old linked session can be rejected forever
            // (initClient alone reloads the same invalid credentials and never shows a QR).
            // Reset the invalid local pairing session only; UI cache/seed/ring history stay.
            Log.d(TAG, "terminal session ($error); resetting local pairing session for fresh QR")
            linked = false
            selfJid = null
            runCatching {
                runCatching { Whatsbridge.logoutClient() }
                runCatching { Whatsbridge.shutdownClient() }
                val dir = context.filesDir
                listOf("wa_rust.db", "wa_rust.db-wal", "wa_rust.db-shm", "android_companion_mode.json")
                    .forEach { name -> runCatching { File(dir, name).delete() } }
                writeCompanionConfig(dir)
                Whatsbridge.initClient(dir.absolutePath) { eventType, payload ->
                    try {
                        onNativeEvent(eventType, payload)
                    } catch (t: Throwable) {
                        Log.e(TAG, "native event mapping failed: $eventType", t)
                    }
                }
                Whatsbridge.connectClient()
            }.onFailure { emit(BridgeEvent.Error(it.message ?: error)) }
        }
    }

    override suspend fun sendText(
        chatId: String,
        text: String,
        replyToMessageId: String?,
        clientId: String,
    ): BridgeSendAck {
        if (text.isBlank()) return BridgeSendAck(false, error = "empty-text")
        if (!Whatsbridge.isLoggedIn()) return BridgeSendAck(false, error = "bridge-not-logged-in")
        val connected = withContext(Dispatchers.IO) {
            val deadline = System.currentTimeMillis() + 8_000
            while (!Whatsbridge.isConnected() && System.currentTimeMillis() < deadline) {
                Thread.sleep(250)
            }
            Whatsbridge.isConnected()
        }
        if (!connected) {
            // The MIT companion bridge can receive/send while its isConnected flag stays false
            // (no CONNECTION_STATE observed); do not reject a logged-in session on that flag.
            Log.w(TAG, "isConnected=false after wait; attempting send anyway chat=$chatId")
        }
        val generated = Whatsbridge.generateMessageId().ifBlank { UUID.randomUUID().toString() }
        val quote = synchronized(lock) {
            replyToMessageId?.let { id ->
                messagesByChat[chatId]?.firstOrNull { it.id == id }
            }
        }
        val returned = withContext(Dispatchers.IO) {
            runCatching {
                Whatsbridge.sendTextMessage(
                    chatJid = chatId,
                    text = text,
                    quotedId = quote?.id.orEmpty(),
                    quotedSender = quote?.let { senderByMessage[it.id].orEmpty() }.orEmpty(),
                    quotedBody = quote?.text.orEmpty(),
                    mentionsCsv = "",
                    ghostTyping = false,
                    linkPreviewJson = "",
                    messageId = generated,
                    forwardingScore = 0,
                )
            }.getOrElse { error ->
                Log.e(TAG, "sendTextMessage failed", error)
                emit(BridgeEvent.Error(error.message ?: "send failed"))
                ""
            }
        }
        if (returned.isBlank()) {
            Log.w(TAG, "native send returned blank chat=$chatId generated=$generated")
            return BridgeSendAck(false, error = "native-send-failed")
        }
        synchronized(lock) {
            pendingServerToLocal[returned] = clientId
            pendingChatForServer[returned] = chatId
            persistServerIdsLocked()
            val list = messagesByChat.getOrPut(chatId) { mutableListOf() }
            if (list.none { it.id == clientId }) {
                list.add(
                    WebMessage(
                        id = clientId,
                        chatId = chatId,
                        fromMe = true,
                        text = text,
                        timestamp = System.currentTimeMillis(),
                        senderName = null,
                        status = MessageStatus.Sent,
                        replyTo = quote?.let { parent ->
                            MessageReply(
                                messageId = parent.id,
                                senderName = if (parent.fromMe) null else parent.senderName,
                                preview = parent.text.replace('\n', ' ').take(140),
                            )
                        },
                    ),
                )
                list.sortBy { it.timestamp }
                seenIds.add(clientId)
                refreshChatSummaryLocked(chatId)
            }
            persistLocked()
        }
        emit(BridgeEvent.MessageChanged(chatId, clientId, status = MessageStatus.Sent))
        return BridgeSendAck(accepted = true, remoteId = returned)
    }

    override suspend fun markRead(chatId: String, messageIds: List<String>) {
        if (messageIds.isEmpty()) return
        val sender = synchronized(lock) {
            messageIds.firstNotNullOfOrNull { senderByMessage[it] }.orEmpty()
        }
        withContext(Dispatchers.IO) {
            runCatching {
                Whatsbridge.markReadManual(chatId, sender, messageIds.joinToString(","))
            }.onFailure { Log.w(TAG, "markReadManual failed: ${it.message}") }
        }
    }

    override suspend fun deleteLocal(chatId: String, messageId: String): Boolean {
        synchronized(lock) {
            val list = messagesByChat[chatId] ?: return false
            if (list.none { it.id == messageId }) return false
            messagesByChat[chatId] = list.filterNot { it.id == messageId }.toMutableList()
            seenIds.remove(messageId)
            refreshChatSummaryLocked(chatId)
            persistLocked()
        }
        emit(BridgeEvent.MessageRemoved(chatId, messageId))
        return true
    }

    /**
     * v1.6.0: call the real protocol bridge for a conversation flag, then apply the
     * same change locally (idempotent with a later CHAT_META_UPDATE from native)
     * and emit ChatsReplaced so the UI reflects it immediately.
     */
    private suspend fun applyChatFlag(
        chatId: String,
        nativeCall: () -> Unit,
        transform: (WebChat) -> WebChat,
    ): Boolean {
        val accepted = withContext(Dispatchers.IO) {
            runCatching { nativeCall(); true }
                .onFailure { Log.w(TAG, "chat action failed chat=$chatId: ${it.message}") }
                .getOrDefault(false)
        }
        if (!accepted) return false
        var changed = false
        synchronized(lock) {
            val target = chats[chatId] ?: chatForAlt[chatId]?.let { chats[it] }
            if (target != null) {
                val next = transform(target)
                if (next != target) {
                    chats[target.id] = next
                    changed = true
                    persistLocked()
                }
            }
        }
        if (changed) emit(BridgeEvent.ChatsReplaced(chatsSnapshot()))
        return true
    }

    override suspend fun setPinned(chatId: String, pinned: Boolean): Boolean =
        applyChatFlag(chatId, { Whatsbridge.pinChat(chatId, pinned) }) { it.copy(isPinned = pinned) }

    override suspend fun setMuted(chatId: String, muted: Boolean): Boolean =
        applyChatFlag(chatId, { Whatsbridge.muteChat(chatId, muted) }) { it.copy(isMuted = muted) }

    override suspend fun setArchived(chatId: String, archived: Boolean): Boolean =
        applyChatFlag(chatId, { Whatsbridge.archiveChat(chatId, archived) }) { it.copy(isArchived = archived) }

    private fun serverIdForLocked(messageId: String): String =
        pendingServerToLocal.entries.firstOrNull { it.value == messageId }?.key ?: messageId

    override suspend fun revokeMessage(chatId: String, messageId: String): Boolean {
        val serverId = synchronized(lock) {
            val target = messagesByChat[chatId]?.firstOrNull { it.id == messageId } ?: return false
            if (!target.fromMe || target.isRevoked) return false
            serverIdForLocked(messageId)
        }
        val accepted = withContext(Dispatchers.IO) {
            runCatching { Whatsbridge.revokeMessage(chatId, serverId); true }
                .onFailure { Log.w(TAG, "revokeMessage failed: ${it.message}") }
                .getOrDefault(false)
        }
        if (!accepted) return false
        var changed = false
        synchronized(lock) {
            val list = messagesByChat[chatId] ?: return@synchronized
            val index = list.indexOfFirst { it.id == messageId }
            if (index >= 0) {
                val previous = list[index]
                if (!previous.isRevoked) {
                    list[index] = previous.copy(isRevoked = true, text = "此消息已撤回", edited = false)
                    refreshChatSummaryLocked(chatId)
                    persistLocked()
                    changed = true
                }
            }
        }
        if (changed) {
            emit(
                BridgeEvent.MessageChanged(
                    chatId,
                    messageId,
                    text = "此消息已撤回",
                    revoked = true,
                ),
            )
        }
        return true
    }

    override suspend fun editMessage(chatId: String, messageId: String, newText: String): Boolean {
        val text = newText.trim()
        if (text.isEmpty()) return false
        val serverId = synchronized(lock) {
            val target = messagesByChat[chatId]?.firstOrNull { it.id == messageId } ?: return false
            if (!target.fromMe || target.isRevoked) return false
            serverIdForLocked(messageId)
        }
        val accepted = withContext(Dispatchers.IO) {
            runCatching { Whatsbridge.editMessage(chatId, serverId, text); true }
                .onFailure { Log.w(TAG, "editMessage failed: ${it.message}") }
                .getOrDefault(false)
        }
        if (!accepted) return false
        var changed = false
        synchronized(lock) {
            val list = messagesByChat[chatId] ?: return@synchronized
            val index = list.indexOfFirst { it.id == messageId }
            if (index >= 0) {
                val previous = list[index]
                if (!previous.isRevoked && (previous.text != text || !previous.edited)) {
                    list[index] = previous.copy(text = text, edited = true)
                    refreshChatSummaryLocked(chatId)
                    persistLocked()
                    changed = true
                }
            }
        }
        if (changed) emit(BridgeEvent.MessageChanged(chatId, messageId, text = text, edited = true))
        return true
    }

    override suspend fun sendReaction(chatId: String, messageId: String, emoji: String): Boolean {
        val target = synchronized(lock) {
            val msg = messagesByChat[chatId]?.firstOrNull { it.id == messageId } ?: return false
            val serverId = serverIdForLocked(messageId)
            val senderJid = if (msg.fromMe) {
                senderByMessage[messageId]?.takeIf { it.isNotBlank() }
                    ?: selfJid
                    ?: runCatching { Whatsbridge.getOwnJID() }.getOrDefault("")
            } else {
                senderByMessage[messageId].orEmpty()
            }
            Triple(serverId, msg.fromMe, senderJid)
        }
        val accepted = withContext(Dispatchers.IO) {
            runCatching {
                Whatsbridge.sendReaction(chatId, target.first, target.third, target.second, emoji)
                true
            }.onFailure { Log.w(TAG, "sendReaction failed: ${it.message}") }.getOrDefault(false)
        }
        if (!accepted) return false
        var updated: List<MessageReaction>? = null
        synchronized(lock) {
            val list = messagesByChat[chatId] ?: return@synchronized
            val index = list.indexOfFirst { it.id == messageId }
            if (index >= 0) {
                val previous = list[index]
                val next = previous.reactions.filterNot { it.fromMe }.toMutableList()
                if (emoji.isNotBlank()) next.add(MessageReaction(emoji, "me", null, fromMe = true))
                if (next != previous.reactions) {
                    list[index] = previous.copy(reactions = next)
                    persistLocked()
                    updated = next
                }
            }
        }
        val reactions = updated
        if (reactions != null) emit(BridgeEvent.MessageChanged(chatId, messageId, reactions = reactions))
        return true
    }

    override suspend fun requestMediaDownload(chatId: String, messageId: String): Boolean {
        val info = synchronized(lock) {
            val msg = messagesByChat[chatId]?.firstOrNull { it.id == messageId } ?: return false
            val serverId = serverIdForLocked(messageId)
            val senderJid = if (msg.fromMe) {
                senderByMessage[messageId]?.takeIf { it.isNotBlank() }
                    ?: selfJid
                    ?: runCatching { Whatsbridge.getOwnJID() }.getOrDefault("")
            } else {
                senderByMessage[messageId].orEmpty()
            }
            Triple(serverId, senderJid, msg.timestamp)
        }
        val accepted = withContext(Dispatchers.IO) {
            runCatching {
                Whatsbridge.requestMediaDownload(chatId, info.second, info.first, info.third)
                true
            }.onFailure { Log.w(TAG, "requestMediaDownload failed: ${it.message}") }.getOrDefault(false)
        }
        if (!accepted) return false
        var changed = false
        synchronized(lock) {
            val list = messagesByChat[chatId] ?: return@synchronized
            val index = list.indexOfFirst { it.id == messageId }
            if (index >= 0) {
                val previous = list[index]
                if (previous.mediaState != "DOWNLOADING" && previous.mediaState != "DOWNLOADED") {
                    list[index] = previous.copy(mediaState = "DOWNLOADING", mediaError = null)
                    persistLocked()
                    changed = true
                }
            }
        }
        if (changed) emit(BridgeEvent.MessageChanged(chatId, messageId, mediaState = "DOWNLOADING", mediaError = null))
        return true
    }

    override suspend fun verifyPhoneNumbers(phonesCsv: String): List<PhoneLookupResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                parsePhoneLookupJson(Whatsbridge.verifyNumbersOnWhatsApp(phonesCsv))
            }.onFailure { Log.w(TAG, "verifyPhoneNumbers failed: ${it.message}") }
                .getOrDefault(emptyList())
        }

    override suspend fun syncContacts(): Boolean = withContext(Dispatchers.IO) {
        runCatching { Whatsbridge.syncContactsAndAvatars(""); true }
            .onFailure { Log.w(TAG, "syncContacts failed: ${it.message}") }
            .getOrDefault(false)
    }

    override suspend fun fetchGroupSummary(groupJid: String): GroupSummary? =
        withContext(Dispatchers.IO) {
            runCatching {
                parseGroupInfoJson(Whatsbridge.getGroupInfoJson(groupJid))
            }.onFailure { Log.w(TAG, "fetchGroupSummary failed: ${it.message}") }
                .getOrNull()
        }

    override suspend fun sendMedia(
        chatId: String,
        filePath: String,
        mimeType: String,
        caption: String,
        clientId: String,
    ): BridgeSendAck {
        val file = File(filePath)
        if (!file.exists() || file.length() == 0L) {
            return BridgeSendAck(false, error = "media-file-missing")
        }
        val generated = Whatsbridge.generateMessageId().ifBlank { UUID.randomUUID().toString() }
        val returned = withContext(Dispatchers.IO) {
            runCatching {
                Whatsbridge.sendMediaMessage(
                    chatJid = chatId,
                    filePath = filePath,
                    mimeType = mimeType,
                    caption = caption,
                    qualityMode = "",
                    isVoiceNote = false,
                    durationSec = 0,
                    waveformCsv = "",
                    messageId = generated,
                )
            }.getOrElse { error ->
                Log.e(TAG, "sendMediaMessage failed", error)
                emit(BridgeEvent.Error(error.message ?: "send media failed"))
                ""
            }
        }
        if (returned.isBlank()) {
            Log.w(TAG, "native media send returned blank chat=$chatId generated=$generated")
            return BridgeSendAck(false, error = "native-media-send-failed")
        }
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
        val now = System.currentTimeMillis()
        synchronized(lock) {
            pendingServerToLocal[returned] = clientId
            pendingChatForServer[returned] = chatId
            persistServerIdsLocked()
            val list = messagesByChat.getOrPut(chatId) { mutableListOf() }
            if (list.none { it.id == clientId }) {
                list.add(
                    WebMessage(
                        id = clientId,
                        chatId = chatId,
                        fromMe = true,
                        text = caption.ifBlank { placeholder },
                        timestamp = now,
                        senderName = null,
                        status = MessageStatus.Sent,
                        msgType = kind,
                        mimeType = mimeType,
                        fileName = file.name,
                        localPath = filePath,
                        mediaState = "DOWNLOADED",
                    ),
                )
                list.sortBy { it.timestamp }
                seenIds.add(clientId)
                refreshChatSummaryLocked(chatId)
            }
            persistLocked()
        }
        emit(BridgeEvent.MessageChanged(chatId, clientId, status = MessageStatus.Sent))
        return BridgeSendAck(accepted = true, remoteId = returned)
    }

    override suspend fun resolveParticipantNames(jids: List<String>): Map<String, String> =
        withContext(Dispatchers.IO) {
            val csv = jids.filter { it.isNotBlank() }.distinct().take(100).joinToString(",")
            if (csv.isBlank()) return@withContext emptyMap<String, String>()
            runCatching {
                parseParticipantNamesJson(Whatsbridge.resolveParticipantNamesJson(csv))
            }.onFailure { Log.w(TAG, "resolveParticipantNames failed: ${it.message}") }
                .getOrDefault(emptyMap())
        }

    override suspend fun stop() {
        withContext(Dispatchers.IO) {
            runCatching { Whatsbridge.disconnectClient() }
        }
    }

    private fun emit(event: BridgeEvent) {
        eventChannel.trySend(event)
    }

    private fun appendBridgeRing(line: String) {
        runCatching {
            val file = File(context.filesDir, "bridge_events_ring.log")
            if (file.exists() && file.length() > 256 * 1024L) file.delete()
            file.appendText("${System.currentTimeMillis()} $line\n")
        }
    }

    /**
     * v1.0.1: if upgrading from the old glassbridge client and no migration
     * seed/cache exists yet, let the embedded legacy native bridge (in a
     * separate process) export its decrypted local history once, then kill
     * that helper process before the MIT bridge connects.
     */
    private fun ensureLegacyExportAndWait() {
        val dir = context.filesDir
        val seed = File(dir, "ctomall_seed_v1.json")
        val cache = File(dir, "ctomall_cache_v1.json")
        val glass = File(dir, "glass.db")
        if ((seed.exists() && seed.length() > 0) ||
            (cache.exists() && cache.length() > 0) ||
            !glass.exists()
        ) return
        val marker = File(dir, ".legacy_export_attempted")
        if (marker.exists()) return
        runCatching {
            marker.writeText("1")
            Log.d(TAG, "starting legacy export helper")
            context.startForegroundService(Intent(context, LegacyExportService::class.java))
            legacyScope.launch {
                val deadline = System.currentTimeMillis() + 180_000L
                while (System.currentTimeMillis() < deadline) {
                    if (seed.exists() && seed.length() > 0) {
                        Log.d(TAG, "legacy export seed appeared bytes=${seed.length()}; loading")
                        loadSeedIfPresent()
                        return@launch
                    }
                    delay(500)
                }
                Log.w(TAG, "legacy export watcher timed out without seed")
            }
        }.onFailure { Log.w(TAG, "legacy export start failed: ${it.message}") }
    }

    /**
     * Same-package upgrade path from the previous Ctomall client: its linked
     * whatsapp-rust store is `wa_mobile.db`, while the MIT bridge opens
     * `wa_rust.db` and needs an Android-companion profile file on first load.
     */
    private fun ensureSessionMigration() {
        val dir = context.filesDir
        val target = File(dir, "wa_rust.db")
        if (target.exists() && target.length() > 0L) return
        val legacy = File(dir, "wa_mobile.db")
        val migrating = legacy.exists() && legacy.length() > 0L
        runCatching {
            if (migrating) {
                legacy.copyTo(target, overwrite = true)
                // The old client may keep almost all state in the SQLite WAL;
                // copying only the 4KB main file loses the linked session.
                listOf("-wal", "-shm").forEach { suffix ->
                    val source = File(dir, "wa_mobile.db$suffix")
                    val dest = File(dir, "wa_rust.db$suffix")
                    if (source.exists()) {
                        source.copyTo(dest, overwrite = true)
                    } else {
                        dest.delete()
                    }
                }
            }
            val cfg = File(dir, "android_companion_mode.json")
            if (!cfg.exists() || cfg.length() == 0L) {
                writeCompanionConfig(dir)
            }
            if (migrating) {
                Log.d(TAG, "migrated legacy wa_mobile.db to wa_rust.db + companion config")
            } else if (target.exists() && target.length() == 0L) {
                target.delete()
                Log.d(TAG, "fresh install: companion config created for QR pairing")
            } else {
                Log.d(TAG, "fresh install: companion config created for QR pairing")
            }
        }.onFailure { Log.w(TAG, "session migration failed: ${it.message}") }
    }

    /** Creates the Android-companion profile used for pairing QR; no legacy DB is copied here. */
    private fun writeCompanionConfig(dir: File) {
        val cfg = File(dir, "android_companion_mode.json")
        val phoneId = File(dir, "phone_id").takeIf { it.exists() }
            ?.readText()?.trim()?.takeIf { it.isNotBlank() }
            ?: UUID.randomUUID().toString().replace("-", "")
        val locale = Locale.getDefault()
        val json = JSONObject()
            .put("enabled", true)
            .put("appVersion", JSONArray().put(2).put(26).put(48).put(5))
            .put("osVersion", Build.VERSION.RELEASE ?: "16")
            .put("osBuildNumber", Build.ID ?: "UP1A.231005.007")
            .put("manufacturer", Build.MANUFACTURER ?: "Google")
            .put("device", Build.MODEL ?: "Android")
            .put("deviceBoard", Build.BOARD ?: "")
            .put("phoneId", phoneId)
            .put("localeLanguage", locale.language.takeIf { it.length == 2 } ?: "en")
            .put("localeCountry", locale.country.takeIf { it.length == 2 } ?: "US")
            .put("mcc", "310")
            .put("mnc", "260")
        cfg.writeText(json.toString())
    }

    private fun statusName(status: MessageStatus): String = when (status) {
        MessageStatus.Read -> "read"
        MessageStatus.Delivered -> "delivered"
        MessageStatus.Failed -> "failed"
        MessageStatus.Sent -> "sent"
        MessageStatus.Sending -> "sending"
    }

    private fun nextStatus(old: MessageStatus, incoming: MessageStatus): MessageStatus {
        if (incoming == MessageStatus.Failed) return MessageStatus.Failed
        if (old == MessageStatus.Failed) return incoming
        return if (incoming.rank > old.rank) incoming else old
    }

    private fun refreshChatSummaryLocked(chatId: String) {
        val chat = chats[chatId] ?: return
        val last = messagesByChat[chatId]?.lastOrNull() ?: return
        val preview = if (chat.isGroup && !last.fromMe) {
            val first = last.senderName?.trim()?.split(' ')?.firstOrNull().orEmpty()
            if (first.isEmpty()) last.text else "$first: ${last.text}"
        } else {
            last.text
        }
        chats[chatId] = chat.copy(
            lastText = preview,
            lastTimestamp = last.timestamp,
            lastFromMe = last.fromMe,
            lastStatus = if (last.fromMe) last.status else null,
        )
    }

    /** Persist the live UI cache in app-private filesDir after mutations. Caller holds [lock]. */
    private fun persistLocked() {
        val cache = java.io.File(context.filesDir, "ctomall_cache_v1.json")
        val root = JSONObject().put("version", 1)
        val chatArray = JSONArray()
        chats.values.forEach { c ->
            chatArray.put(
                JSONObject()
                    .put("id", c.id)
                    .put("name", c.name)
                    .put("lastText", c.lastText)
                    .put("lastTimestamp", c.lastTimestamp)
                    .put("isGroup", c.isGroup)
                    .put("isPinned", c.isPinned)
                    .put("isMuted", c.isMuted)
                    .put("isArchived", c.isArchived)
                    .put("isFavorite", c.isFavorite)
                    .put("unreadCount", c.unreadCount),
            )
        }
        val messageArray = JSONArray()
        messagesByChat.forEach { (chatId, list) ->
            list.forEach { m ->
                messageArray.put(
                    JSONObject()
                        .put("id", m.id)
                        .put("chatId", chatId)
                        .put("fromMe", m.fromMe)
                        .put("text", m.text)
                        .put("timestamp", m.timestamp)
                        .put("status", statusName(m.status))
                        .put("senderName", m.senderName ?: JSONObject.NULL)
                        .put("edited", m.edited)
                        .put("isRevoked", m.isRevoked)
                        .put("msgType", m.msgType)
                        .put("mimeType", m.mimeType ?: JSONObject.NULL)
                        .put("fileName", m.fileName ?: JSONObject.NULL)
                        .put("durationSec", m.durationSec)
                        .put("localPath", m.localPath ?: JSONObject.NULL)
                        .put("mediaState", m.mediaState ?: JSONObject.NULL)
                        .put(
                            "reactions",
                            JSONArray().also { arr ->
                                m.reactions.forEach { r ->
                                    arr.put(
                                        JSONObject()
                                            .put("emoji", r.emoji)
                                            .put("senderKey", r.senderKey)
                                            .put("senderName", r.senderName ?: JSONObject.NULL)
                                            .put("fromMe", r.fromMe),
                                    )
                                }
                            },
                        ),
                )
            }
        }
        root.put("chats", chatArray).put("messages", messageArray)
        runCatching {
            val tmp = java.io.File(context.filesDir, "ctomall_cache_v1.json.tmp")
            tmp.writeText(LocalSecretCodec.encrypt(context, root.toString()))
            if (cache.exists()) cache.delete()
            if (!tmp.renameTo(cache)) tmp.copyTo(cache, overwrite = true)
        }.onFailure { Log.w(TAG, "persist cache failed: ${it.message}") }
    }

    /**
     * v1.1.3: receipts for locally sent messages reference the server message id,
     * while the cache/UI stores the local client id. Keep that mapping across
     * restarts/OTAs so a later DELIVERED/READ receipt can still find the bubble.
     */
    private fun persistServerIdsLocked() {
        val file = java.io.File(context.filesDir, "ctomall_server_ids_v1.json")
        val root = JSONObject()
        val serverToLocal = JSONObject()
        pendingServerToLocal.forEach { (server, local) -> serverToLocal.put(server, local) }
        val chatForServer = JSONObject()
        pendingChatForServer.forEach { (server, chat) -> chatForServer.put(server, chat) }
        root.put("serverToLocal", serverToLocal).put("chatForServer", chatForServer)
        runCatching {
            val tmp = java.io.File(context.filesDir, "ctomall_server_ids_v1.json.tmp")
            tmp.writeText(LocalSecretCodec.encrypt(context, root.toString()))
            if (file.exists()) file.delete()
            if (!tmp.renameTo(file)) tmp.copyTo(file, overwrite = true)
        }.onFailure { Log.w(TAG, "persist server ids failed: ${it.message}") }
    }

    private fun loadServerIdsLocked() {
        val file = java.io.File(context.filesDir, "ctomall_server_ids_v1.json")
        if (!file.exists()) return
        runCatching {
            val stored = file.readText()
            val plain = LocalSecretCodec.decrypt(context, stored)
            if (plain == null) {
                Log.w(TAG, "server id map decrypt failed; keeping file untouched")
                return
            }
            val root = JSONObject(plain)
            root.optJSONObject("serverToLocal")?.let { map ->
                map.keys().forEach { server ->
                    val local = map.optString(server)
                    if (server.isNotBlank() && local.isNotBlank()) pendingServerToLocal[server] = local
                }
            }
            root.optJSONObject("chatForServer")?.let { map ->
                map.keys().forEach { server ->
                    val chat = map.optString(server)
                    if (server.isNotBlank() && chat.isNotBlank()) pendingChatForServer[server] = chat
                }
            }
            Log.d(TAG, "server id map loaded mappings=${pendingServerToLocal.size}")
            // First load of a legacy plaintext mapping: rewrite it in CTENC1 form now.
            if (!LocalSecretCodec.isEncrypted(stored)) persistServerIdsLocked()
        }.onFailure { Log.w(TAG, "load server ids failed: ${it.message}") }
    }

    /**
     * One-time migration cache exported from the previous Ctomall client
     * (`ctomall_seed_v1.json` in filesDir). It only seeds the UI; all new
     * activity, sends and receipts still go through the native bridge.
     * A fresh install without the seed simply starts with QR pairing.
     */
    private fun loadSeedIfPresent() {
        val cache = java.io.File(context.filesDir, "ctomall_cache_v1.json")
        val seed = java.io.File(context.filesDir, "ctomall_seed_v1.json")
        val file = if (cache.exists()) cache else seed
        if (!file.exists()) return
        val stored = runCatching { file.readText() }.getOrNull() ?: return
        val plain = LocalSecretCodec.decrypt(context, stored)
        if (plain == null) {
            Log.w(TAG, "cache decrypt failed; keeping file untouched")
            return
        }
        val root = runCatching { JSONObject(plain) }.getOrNull() ?: return
        val chatArray = root.optJSONArray("chats") ?: JSONArray()
        val messageArray = root.optJSONArray("messages") ?: JSONArray()
        var seededChats: List<WebChat> = emptyList()
        var seededMessages: Map<String, List<WebMessage>> = emptyMap()
        synchronized(lock) {
            for (i in 0 until chatArray.length()) {
                val o = chatArray.optJSONObject(i) ?: continue
                val id = o.optString("id")
                if (id.isBlank()) continue
                if (chats[id] != null) continue
                chats[id] = WebChat(
                    id = id,
                    name = o.optString("name").ifBlank { prettyJid(id) },
                    lastText = o.optString("lastText"),
                    lastTimestamp = o.optLong("lastTimestamp", 0L),
                    isGroup = o.optBoolean("isGroup") || id.endsWith("@g.us"),
                    isPinned = o.optBoolean("isPinned", false),
                    isMuted = o.optBoolean("isMuted", false),
                    isArchived = o.optBoolean("isArchived", false),
                    isFavorite = o.optBoolean("isFavorite", false),
                    unreadCount = o.optInt("unreadCount", 0),
                    avatarTone = AvatarTone.entries[(id.hashCode() and Int.MAX_VALUE) % AvatarTone.entries.size],
                )
            }
            for (i in 0 until messageArray.length()) {
                val o = messageArray.optJSONObject(i) ?: continue
                val id = o.optString("id")
                val chatId = o.optString("chatId")
                if (id.isBlank() || chatId.isBlank() || chats[chatId] == null) continue
                if (!seenIds.add(id)) continue
                val fromMe = o.optBoolean("fromMe")
                val status = if (fromMe) {
                    when (o.optString("status").lowercase(Locale.ROOT)) {
                        "read" -> MessageStatus.Read
                        "delivered" -> MessageStatus.Delivered
                        "failed", "error", "unconfirmed" -> MessageStatus.Failed
                        else -> MessageStatus.Sent
                    }
                } else {
                    MessageStatus.Sent
                }
                val text = o.optString("text")
                if (text.isBlank()) continue
                val senderName = o.optString("senderName").takeIf { it.isNotBlank() && it != "null" }
                val reactions = mutableListOf<MessageReaction>()
                o.optJSONArray("reactions")?.let { arr ->
                    for (j in 0 until arr.length()) {
                        val ro = arr.optJSONObject(j) ?: continue
                        val emoji = ro.optString("emoji")
                        if (emoji.isBlank()) continue
                        reactions.add(
                            MessageReaction(
                                emoji = emoji,
                                senderKey = ro.optString("senderKey").ifBlank { "unknown" },
                                senderName = ro.optString("senderName").takeIf { it.isNotBlank() && it != "null" },
                                fromMe = ro.optBoolean("fromMe", false),
                            ),
                        )
                    }
                }
                messagesByChat.getOrPut(chatId) { mutableListOf() }.add(
                    WebMessage(
                        id = id,
                        chatId = chatId,
                        fromMe = fromMe,
                        text = text,
                        timestamp = o.optLong("timestamp", 0L),
                        senderName = if (fromMe) null else senderName,
                        status = status,
                        edited = o.optBoolean("edited", false),
                        isRevoked = o.optBoolean("isRevoked", false),
                        reactions = reactions,
                        msgType = o.optString("msgType").ifBlank { "TEXT" },
                        mimeType = o.optString("mimeType").takeIf { it.isNotBlank() && it != "null" },
                        fileName = o.optString("fileName").takeIf { it.isNotBlank() && it != "null" },
                        durationSec = o.optInt("durationSec", 0),
                        localPath = o.optString("localPath").takeIf { it.isNotBlank() && it != "null" },
                        mediaState = o.optString("mediaState").takeIf { it.isNotBlank() && it != "null" },
                    ),
                )
            }
            messagesByChat.values.forEach { it.sortBy { message -> message.timestamp } }
            seededChats = chats.values.toList()
            seededMessages = messagesByChat.mapValues { it.value.toList() }
            // First load of legacy plaintext cache: migrate it to encrypted CTENC1 form now.
            if (file == seed || !LocalSecretCodec.isEncrypted(stored)) persistLocked()
        }
        emit(BridgeEvent.ChatsReplaced(seededChats))
        seededMessages.forEach { (chatId, list) -> emit(BridgeEvent.MessagesReplaced(chatId, list)) }
        Log.d(TAG, "cache loaded from=${file.name} chats=${seededChats.size} messages=${seededMessages.values.sumOf { it.size }}")
    }

    private fun onNativeEvent(type: String, payload: String) {
        if (type == "BRIDGE_LOG") {
            val o = runCatching { JSONObject(payload) }.getOrNull()
            val level = o?.optString("level").orEmpty()
            val msg = o?.optString("msg").orEmpty()
            if (level != "INFO" || msg.contains("fail", true) ||
                msg.contains("stream", true) || msg.contains("connect", true)
            ) {
                Log.d(TAG, "nativeLog level=$level msg=${msg.take(260)}")
            }
            // Wupp's terminal LoggedOut connect failure is reported as a BRIDGE_LOG
            // ("Got LoggedOut connect failure ...") / runner-exited log, not always as
            // a CONNECTION_STATE event. Treat it as a real disconnect so the UI leaves
            // the stale home screen, then auto-reset the invalid session to a fresh QR.
            val loggedOut = msg.contains("Got LoggedOut connect failure", ignoreCase = true) ||
                msg.contains("ConnectFailure(LoggedOut)", ignoreCase = true)
            val runnerExited = msg.contains("Bot runner exited", ignoreCase = true)
            if (loggedOut || runnerExited) {
                val shouldRecover = loggedOut && !loggedOutRecoveryStarted
                if (loggedOut) loggedOutRecoveryStarted = true
                var notify = false
                synchronized(lock) {
                    if (linked) notify = true
                    linked = false
                }
                if (notify) {
                    emit(BridgeEvent.Error("session-logged-out"))
                    emit(
                        BridgeEvent.ConnectionChanged(
                            ConnectionState.Disconnected,
                            selfJid = selfJid,
                            error = "session-logged-out",
                        ),
                    )
                }
                if (shouldRecover) {
                    Log.d(TAG, "LoggedOut 401 detected; auto-resetting local pairing session for a fresh QR")
                    legacyScope.launch { runCatching { requestQr() } }
                }
            }
            return
        }
        val json = runCatching { JSONObject(payload) }.getOrDefault(JSONObject())
        if (type == "MESSAGE_UPSERT" || type == "RECEIPT") {
            appendBridgeRing(
                if (type == "MESSAGE_UPSERT") {
                    "MESSAGE_UPSERT id=${json.optString("id")} chat=${json.optString("chatJid")} " +
                        "altChat=${json.optString("altChatJid")} fromMe=${json.optBoolean("isFromMe")} " +
                        "isGroup=${json.optBoolean("isGroup")} bodyLen=${(json.optString("body").ifBlank { json.optString("caption") }).length} " +
                        "msgType=${json.optString("msgType")} status=${json.optString("deliveryStatus")} " +
                        "keys=${json.keys().asSequence().toList()}"
                } else {
                    "RECEIPT type=${json.optString("receiptType")} chat=${json.optString("chatJid")} " +
                        "altChat=${json.optString("altChatJid")} isPrimaryActive=${json.optBoolean("isPrimaryActive")} " +
                        "ids=${json.optJSONArray("messageIds")} sender=${json.optString("senderJid")}"
                },
            )
        }
        if (type == "CHAT_META_UPDATE") {
            contactEventCount += 1
            if (contactEventCount <= 2) Log.d(TAG, "native event $type kind=${json.optString("kind")}")
        } else {
            Log.d(TAG, "native event $type len=${payload.length}")
        }
        when (type) {
            "QR" -> {
                val code = json.optString("code")
                if (code.isNotBlank()) {
                    emit(BridgeEvent.QrChanged(code))
                    emit(BridgeEvent.ConnectionChanged(ConnectionState.QrReady))
                }
            }
            "CONNECTION_STATE" -> {
                val raw = json.optString("state").filter { it.isLetter() || it == '_' }
                val logged = json.optBoolean("isLoggedIn")
                val own = json.optString("ownJid").takeIf { it.isNotBlank() }
                if (own != null) selfJid = own
                when (raw) {
                    "CONNECTED" -> {
                        linked = true
                        loggedOutRecoveryStarted = false
                        emit(BridgeEvent.QrChanged(null))
                        emit(BridgeEvent.ConnectionChanged(ConnectionState.Connected, selfJid = selfJid))
                    }
                    "DISCONNECTED", "DISCONNECT", "STREAM_REPLACED", "CONNECT_FAILURE",
                    "CONNECT_FAILED", "LOG_OUT", "LOGGED_OUT" -> {
                        linked = false
                        emit(
                            BridgeEvent.ConnectionChanged(
                                if (raw == "CONNECT_FAILURE" || raw == "CONNECT_FAILED") {
                                    ConnectionState.Error
                                } else {
                                    ConnectionState.Disconnected
                                },
                                selfJid = selfJid,
                                error = if (raw == "STREAM_REPLACED") "session-replaced" else null,
                            ),
                        )
                    }
                    "TEMPORARY_BAN" -> {
                        linked = false
                        emit(BridgeEvent.ConnectionChanged(ConnectionState.Error, selfJid = selfJid, error = "temporary-ban"))
                    }
                    "CLIENT_OUTDATED" -> {
                        linked = false
                        emit(BridgeEvent.ConnectionChanged(ConnectionState.Error, selfJid = selfJid, error = "client-outdated"))
                    }
                    "QR_EXPIRED" -> {
                        linked = false
                        emit(BridgeEvent.QrChanged(null))
                        emit(BridgeEvent.ConnectionChanged(ConnectionState.Starting, error = "qr-expired"))
                    }
                    "PAIRED", "AUTHENTICATED", "CONNECTING", "CONNECTING_WS" -> {
                        if (!logged && !linked) {
                            emit(BridgeEvent.ConnectionChanged(ConnectionState.Starting, selfJid = selfJid))
                        }
                    }
                }
                if (logged) linked = true
            }
            "CHAT_META_UPDATE" -> onChatMeta(json)
            "MESSAGE_UPSERT" -> onMessage(json)
            "HISTORY_SYNC_BATCH" -> onHistoryBatch(json)
            "RECEIPT" -> onReceipt(json)
            "MESSAGE_EDIT" -> onMessageEdit(json)
            "MESSAGE_REVOKE" -> onMessageRevoke(json)
            "MESSAGE_REACTION" -> onMessageReaction(json)
            "MEDIA_DOWNLOAD_STATUS" -> onMediaDownloadStatus(json)
            "MEDIA_DOWNLOADED" -> onMediaDownloaded(json)
            "ERROR" -> emit(BridgeEvent.Error(json.optString("message", "bridge error")))
        }
    }

    private fun findEventChatLocked(
        chatJid: String,
        altChat: String,
        localId: String,
        remoteId: String,
    ): String = when {
        chatJid.isNotBlank() && (
            chats.containsKey(chatJid) ||
                messagesByChat[chatJid]?.any { it.id == localId || it.id == remoteId } == true
            ) -> chatJid
        chatForAlt[chatJid] != null -> chatForAlt[chatJid]!!
        altChat.isNotBlank() && chats.containsKey(altChat) -> altChat
        chatForAlt[altChat] != null -> chatForAlt[altChat]!!
        pendingChatForServer[remoteId] != null -> pendingChatForServer[remoteId]!!
        else -> chats.keys.firstOrNull { c ->
            messagesByChat[c]?.any { it.id == localId || it.id == remoteId } == true
        } ?: ""
    }

    /** Maps an edit/revoke/reaction target (server id or local id) to the local bubble id. */
    private fun resolveTargetLocalIdLocked(chatId: String, remoteId: String): String {
        val list = messagesByChat[chatId] ?: return ""
        if (list.any { it.id == remoteId }) return remoteId
        val mapped = resolveReceiptLocalId(remoteId, pendingServerToLocal)
        return if (list.any { it.id == mapped }) mapped else ""
    }

    private fun onMessageEdit(json: JSONObject) {
        val remoteId = json.optString("targetMessageId")
        val newBody = json.optString("newBody")
        if (remoteId.isBlank() || newBody.isBlank()) return
        val rawChat = json.optString("chatJid")
        val altChat = json.optString("altChatJid")
        var changedChat = ""
        var changedId = ""
        synchronized(lock) {
            val mapped = resolveReceiptLocalId(remoteId, pendingServerToLocal)
            val chatId = findEventChatLocked(rawChat, altChat, mapped, remoteId)
            if (chatId.isBlank()) return
            val localId = resolveTargetLocalIdLocked(chatId, remoteId)
            if (localId.isBlank()) {
                appendBridgeRing("EDIT_MISS target=$remoteId chat=$chatId")
                return
            }
            val list = messagesByChat[chatId] ?: return
            val index = list.indexOfFirst { it.id == localId }
            if (index < 0) return
            val previous = list[index]
            if (previous.isRevoked) return
            if (previous.text != newBody || !previous.edited) {
                list[index] = previous.copy(text = newBody, edited = true)
                refreshChatSummaryLocked(chatId)
                persistLocked()
                changedChat = chatId
                changedId = localId
            }
        }
        if (changedChat.isNotBlank()) {
            emit(BridgeEvent.MessageChanged(changedChat, changedId, text = newBody, edited = true))
        }
    }

    private fun onMessageRevoke(json: JSONObject) {
        val remoteId = json.optString("targetMessageId")
        if (remoteId.isBlank()) return
        val isDeleteForMe = json.optBoolean("isDeleteForMe", false)
        val rawChat = json.optString("chatJid")
        val altChat = json.optString("altChatJid")
        var changedChat = ""
        var changedId = ""
        var removed = false
        synchronized(lock) {
            val mapped = resolveReceiptLocalId(remoteId, pendingServerToLocal)
            val chatId = findEventChatLocked(rawChat, altChat, mapped, remoteId)
            if (chatId.isBlank()) return
            val localId = resolveTargetLocalIdLocked(chatId, remoteId)
            if (localId.isBlank()) {
                appendBridgeRing("REVOKE_MISS target=$remoteId chat=$chatId")
                return
            }
            val list = messagesByChat[chatId] ?: return
            val index = list.indexOfFirst { it.id == localId }
            if (index < 0) return
            val previous = list[index]
            if (isDeleteForMe) {
                messagesByChat[chatId] = list.filterNot { it.id == localId }.toMutableList()
                seenIds.remove(localId)
                refreshChatSummaryLocked(chatId)
                persistLocked()
                changedChat = chatId
                changedId = localId
                removed = true
            } else if (!previous.isRevoked) {
                list[index] = previous.copy(isRevoked = true, text = "此消息已撤回", edited = false)
                refreshChatSummaryLocked(chatId)
                persistLocked()
                changedChat = chatId
                changedId = localId
            }
        }
        if (changedChat.isNotBlank()) {
            if (removed) emit(BridgeEvent.MessageRemoved(changedChat, changedId))
            else emit(
                BridgeEvent.MessageChanged(
                    changedChat,
                    changedId,
                    text = "此消息已撤回",
                    revoked = true,
                ),
            )
        }
    }

    private fun onMessageReaction(json: JSONObject) {
        val remoteId = json.optString("targetMessageId")
        if (remoteId.isBlank()) return
        val emoji = json.optString("emoji")
        val fromMe = json.optBoolean("isFromMe", false)
        val senderJid = json.optString("senderJid").ifBlank { json.optString("altSenderJid") }
        val senderKey = senderJid.ifBlank { if (fromMe) "me" else "unknown" }
        val senderName = json.optString("senderName").takeIf { it.isNotBlank() }
        val rawChat = json.optString("chatJid")
        val altChat = json.optString("altChatJid")
        var updated: List<MessageReaction>? = null
        var changedChat = ""
        var changedId = ""
        synchronized(lock) {
            val mapped = resolveReceiptLocalId(remoteId, pendingServerToLocal)
            val chatId = findEventChatLocked(rawChat, altChat, mapped, remoteId)
            if (chatId.isBlank()) return
            val localId = resolveTargetLocalIdLocked(chatId, remoteId)
            if (localId.isBlank()) {
                appendBridgeRing("REACTION_MISS target=$remoteId chat=$chatId")
                return
            }
            val list = messagesByChat[chatId] ?: return
            val index = list.indexOfFirst { it.id == localId }
            if (index < 0) return
            val previous = list[index]
            val next = previous.reactions.filterNot { r ->
                if (fromMe) r.fromMe else (!r.fromMe && r.senderKey == senderKey)
            }.toMutableList()
            if (emoji.isNotBlank()) {
                next.add(MessageReaction(emoji, senderKey, senderName, fromMe))
            }
            if (next != previous.reactions) {
                list[index] = previous.copy(reactions = next)
                persistLocked()
                updated = next
                changedChat = chatId
                changedId = localId
            }
        }
        val reactions = updated
        if (reactions != null && changedChat.isNotBlank()) {
            emit(BridgeEvent.MessageChanged(changedChat, changedId, reactions = reactions))
        }
    }

    private fun onMediaDownloadStatus(json: JSONObject) {
        val remoteId = json.optString("messageId")
        val status = json.optString("status")
        if (remoteId.isBlank() || status.isBlank()) return
        val rawChat = json.optString("chatJid")
        val reason = json.optString("reason").takeIf { it.isNotBlank() }
        var changedChat = ""
        var changedId = ""
        synchronized(lock) {
            val mapped = resolveReceiptLocalId(remoteId, pendingServerToLocal)
            val chatId = findEventChatLocked(rawChat, "", mapped, remoteId)
            if (chatId.isBlank()) return
            val localId = resolveTargetLocalIdLocked(chatId, remoteId)
            if (localId.isBlank()) {
                appendBridgeRing("MEDIA_STATUS_MISS target=$remoteId status=$status")
                return
            }
            val list = messagesByChat[chatId] ?: return
            val index = list.indexOfFirst { it.id == localId }
            if (index < 0) return
            val previous = list[index]
            val next = previous.copy(
                mediaState = status,
                mediaError = if (status == "FAILED") reason else null,
            )
            if (next != previous) {
                list[index] = next
                persistLocked()
                changedChat = chatId
                changedId = localId
            }
        }
        if (changedChat.isNotBlank()) {
            emit(
                BridgeEvent.MessageChanged(
                    changedChat,
                    changedId,
                    mediaState = status,
                    mediaError = if (status == "FAILED") reason else null,
                ),
            )
        }
    }

    private fun onMediaDownloaded(json: JSONObject) {
        val remoteId = json.optString("messageId")
        val localPath = json.optString("localPath")
        if (remoteId.isBlank() || localPath.isBlank()) return
        val rawChat = json.optString("chatJid")
        val mime = json.optString("mimeType").takeIf { it.isNotBlank() && it != "null" }
        var changedChat = ""
        var changedId = ""
        synchronized(lock) {
            val mapped = resolveReceiptLocalId(remoteId, pendingServerToLocal)
            val chatId = findEventChatLocked(rawChat, "", mapped, remoteId)
            if (chatId.isBlank()) return
            val localId = resolveTargetLocalIdLocked(chatId, remoteId)
            if (localId.isBlank()) {
                appendBridgeRing("MEDIA_DONE_MISS target=$remoteId")
                return
            }
            val list = messagesByChat[chatId] ?: return
            val index = list.indexOfFirst { it.id == localId }
            if (index < 0) return
            val previous = list[index]
            val next = previous.copy(
                localPath = localPath,
                mimeType = mime ?: previous.mimeType,
                mediaState = "DOWNLOADED",
                mediaError = null,
            )
            if (next != previous) {
                list[index] = next
                persistLocked()
                changedChat = chatId
                changedId = localId
            }
        }
        if (changedChat.isNotBlank()) {
            emit(
                BridgeEvent.MessageChanged(
                    changedChat,
                    changedId,
                    mediaState = "DOWNLOADED",
                    mediaLocalPath = localPath,
                    mediaError = null,
                ),
            )
        }
    }

    private fun onChatMeta(json: JSONObject) {
        val kind = json.optString("kind")
        val jid = json.optString("jid").ifBlank { json.optString("altJid") }
        val alt = json.optString("altJid")
        if (jid.isBlank()) return
        val name = json.optString("name").trim()
        var changed = false
        synchronized(lock) {
            when (kind) {
                "CONTACT" -> {
                    if (name.isNotBlank()) {
                        contacts[jid] = name
                        if (alt.isNotBlank()) contacts[alt] = name
                        val target = chats[jid] ?: chatForAlt[alt]?.let { chats[it] }
                        if (target != null && target.name != name) {
                            chats[target.id] = target.copy(name = name)
                            changed = true
                        }
                    }
                }
                "MUTE" -> {
                    val muted = json.optBoolean("muted")
                    val target = findChatLocked(jid, alt)
                    if (target != null && target.isMuted != muted) {
                        chats[target.id] = target.copy(isMuted = muted)
                        changed = true
                    }
                }
                "PIN" -> {
                    val pinned = json.optBoolean("pinned", json.optBoolean("pin"))
                    val target = findChatLocked(jid, alt)
                    if (target != null && target.isPinned != pinned) {
                        chats[target.id] = target.copy(isPinned = pinned)
                        changed = true
                    }
                }
                "ARCHIVE" -> {
                    val archived = json.optBoolean("archived")
                    val target = findChatLocked(jid, alt)
                    if (target != null && target.isArchived != archived) {
                        chats[target.id] = target.copy(isArchived = archived)
                        changed = true
                    }
                }
                "MARK_READ" -> {
                    if (json.optBoolean("read")) {
                        val target = findChatLocked(jid, alt)
                        if (target != null && target.unreadCount != 0) {
                            chats[target.id] = target.copy(unreadCount = 0)
                            changed = true
                        }
                    }
                }
            }
            if (changed) {
                persistLocked()
                emit(BridgeEvent.ChatsReplaced(chats.values.toList()))
            }
        }
    }

    private fun findChatLocked(jid: String, alt: String): WebChat? =
        chats[jid] ?: chatForAlt[alt]?.let { chats[it] }

    private fun onHistoryBatch(json: JSONObject) {
        val messages = json.optJSONArray("messages") ?: JSONArray()
        Log.d(TAG, "history batch messages=${messages.length()} chats=${json.optJSONArray("chats")?.length() ?: 0}")
        for (i in 0 until messages.length()) {
            messages.optJSONObject(i)?.let { onMessage(it, allowNotify = false) }
        }
    }

    private fun onMessage(json: JSONObject, allowNotify: Boolean = true) {
        val id = json.optString("id").ifBlank { json.optString("messageId") }
        if (id.isBlank()) {
            Log.w(TAG, "skip message: no id keys=${json.keys().asSequence().toList()}")
            appendBridgeRing("SKIP_MESSAGE no_id keys=${json.keys().asSequence().toList()}")
            return
        }
        val chatId = json.optString("chatJid").ifBlank { json.optString("altChatJid") }
        if (chatId.isBlank()) {
            Log.w(TAG, "skip message: no chat id=$id keys=${json.keys().asSequence().toList()}")
            appendBridgeRing("SKIP_MESSAGE no_chat id=$id keys=${json.keys().asSequence().toList()}")
            return
        }
        val altChat = json.optString("altChatJid")
        val fromMe = json.optBoolean("isFromMe")
        val ts = json.optLong("timestamp", System.currentTimeMillis())
        val msgType = json.optString("msgType")
        val mimeType = json.optString("mimeType").takeIf { it.isNotBlank() && it != "null" }
        val fileName = json.optString("fileName").takeIf { it.isNotBlank() && it != "null" }
        val durationSec = json.optInt("durationSec", 0)
        val mediaPath = json.optString("mediaPath").takeIf { it.isNotBlank() && it != "null" }
        val body = json.optString("body").ifBlank { json.optString("caption") }
        // v1.2.2 media MVP: empty-body images/voice/stickers/files become placeholders;
        // empty UNKNOWN protocol stubs and empty TEXT still skip.
        val text = body.ifBlank {
            mediaPlaceholderFor(msgType, json.optString("fileName"), json.optInt("durationSec")) ?: ""
        }
        if (text.isBlank()) {
            Log.d(TAG, "skip message: empty body id=$id chat=$chatId type=${json.optString("msgType")} fromMe=$fromMe keys=${json.keys().asSequence().toList()}")
            appendBridgeRing("SKIP_MESSAGE empty_body id=$id chat=$chatId msgType=${json.optString("msgType")} fromMe=$fromMe")
            return
        }
        val senderJid = json.optString("senderJid")
        val senderAlt = json.optString("altSenderJid")
        val rawSenderName = json.optString("senderName").trim()
        val senderName = rawSenderName.ifBlank {
            contacts[senderJid] ?: contacts[senderAlt] ?: if (!fromMe) prettyJid(senderJid) else null
        }
        val status = if (fromMe) {
            when (json.optString("deliveryStatus").uppercase(Locale.ROOT)) {
                "READ" -> MessageStatus.Read
                "DELIVERED" -> MessageStatus.Delivered
                "FAILED", "ERROR" -> MessageStatus.Failed
                else -> MessageStatus.Sent
            }
        } else {
            MessageStatus.Sent
        }
        val reply = json.optString("quotedId").takeIf { it.isNotBlank() }?.let { quotedId ->
            MessageReply(
                messageId = quotedId,
                senderName = json.optString("quotedSender").ifBlank { null },
                preview = json.optString("quotedBody").take(160),
            )
        }
        var chatAdded = false
        var inserted = false
        var notifyChatName = ""
        val message: WebMessage
        synchronized(lock) {
            // Echo of a message we sent locally (text/image/document): the optimistic bubble
            // already exists under localId, so do not add a second bubble with the server id.
            val ownEchoLocal = pendingServerToLocal[id]
            if (ownEchoLocal != null && messagesByChat[chatId]?.any { it.id == ownEchoLocal } == true) {
                seenIds.add(id)
                if (senderJid.isNotBlank()) senderByMessage[id] = senderJid
                appendBridgeRing("SKIP_MESSAGE own_echo server=$id local=$ownEchoLocal")
                return
            }
            if (!seenIds.add(id)) {
                Log.d(TAG, "skip message: already seen id=$id chat=$chatId")
                appendBridgeRing("SKIP_MESSAGE already_seen id=$id chat=$chatId")
                return
            }
            var chat = chats[chatId]
            if (chat == null) {
                val isGroup = json.optBoolean("isGroup") || chatId.endsWith("@g.us")
                val name = contacts[chatId] ?: contacts[altChat] ?: if (!fromMe && !isGroup) {
                    senderName?.takeIf { it.isNotBlank() } ?: prettyJid(chatId)
                } else {
                    prettyJid(chatId)
                }
                chat = WebChat(
                    id = chatId,
                    name = name,
                    isGroup = isGroup,
                    avatarTone = AvatarTone.entries[(chatId.hashCode() and Int.MAX_VALUE) % AvatarTone.entries.size],
                )
                chats[chatId] = chat
                chatForAlt[altChat] = chatId
                chatAdded = true
                Log.d(TAG, "new chat $chatId name=${chat.name} group=${chat.isGroup}")
            } else if (chatForAlt[altChat] == null && altChat.isNotBlank()) {
                chatForAlt[altChat] = chatId
            }
            message = WebMessage(
                id = id,
                chatId = chatId,
                fromMe = fromMe,
                text = text,
                timestamp = ts,
                senderName = if (fromMe) null else senderName,
                status = status,
                replyTo = reply,
                msgType = msgType.ifBlank { "TEXT" },
                mimeType = mimeType,
                fileName = fileName,
                durationSec = durationSec,
                localPath = mediaPath,
                mediaState = if (mediaPath != null) "DOWNLOADED" else null,
            )
            val list = messagesByChat.getOrPut(chatId) { mutableListOf() }
            val existingIndex = list.indexOfFirst { it.id == id }
            if (existingIndex < 0) {
                list.add(message)
                list.sortBy { it.timestamp }
                inserted = true
                notifyChatName = chat.name
                Log.d(TAG, "new message chat=$chatId id=$id fromMe=$fromMe body=${text.take(50)}")
            } else {
                return
            }
            senderByMessage[id] = senderJid
            refreshChatSummaryLocked(chatId)
            persistLocked()
        }
        if (chatAdded) emit(BridgeEvent.ChatsReplaced(chatsSnapshot()))
        if (inserted) emit(BridgeEvent.MessageAdded(message))
        if (inserted && allowNotify && !fromMe) {
            runCatching {
                BridgeNotifier.notifyIncoming(
                    context,
                    chatId = chatId,
                    chatName = notifyChatName,
                    messageId = message.id,
                    senderName = message.senderName,
                    text = message.text,
                )
            }
        }
    }

    private fun chatsSnapshot(): List<WebChat> = synchronized(lock) { chats.values.toList() }

    private fun onReceipt(json: JSONObject) {
        // READ_SELF / PLAYED_SELF are isPrimaryActive own-device read-sync receipts,
        // NOT the recipient reading our outgoing messages. Only READ means peer read.
        val status = receiptStatusFor(json.optString("receiptType")) ?: return
        val receiptChat = json.optString("chatJid")
        val receiptAltChat = json.optString("altChatJid")
        val ids = json.optJSONArray("messageIds") ?: return
        val updates = mutableListOf<Pair<String, String>>()
        var changed = false
        val readChats = mutableSetOf<String>()
        synchronized(lock) {
            for (i in 0 until ids.length()) {
                val serverOrRemoteId = ids.optString(i)
                if (serverOrRemoteId.isBlank()) continue
                val localId = resolveReceiptLocalId(serverOrRemoteId, pendingServerToLocal)
                val chatId = when {
                    receiptChat.isNotBlank() && (
                        chats.containsKey(receiptChat) ||
                            messagesByChat[receiptChat]?.any { it.id == localId || it.id == serverOrRemoteId } == true
                        ) -> receiptChat
                    chatForAlt[receiptChat] != null -> chatForAlt[receiptChat]!!
                    receiptAltChat.isNotBlank() && chats.containsKey(receiptAltChat) -> receiptAltChat
                    chatForAlt[receiptAltChat] != null -> chatForAlt[receiptAltChat]!!
                    pendingChatForServer[serverOrRemoteId] != null -> pendingChatForServer[serverOrRemoteId]!!
                    else -> chats.keys.firstOrNull { c ->
                        messagesByChat[c]?.any { it.id == localId || it.id == serverOrRemoteId } == true
                    } ?: ""
                }
                if (chatId.isBlank()) continue
                val list = messagesByChat[chatId]
                val index = list?.indexOfFirst { it.id == localId } ?: -1
                if (list != null && index >= 0) {
                    val previous = list[index]
                    val next = nextStatus(previous.status, status)
                    if (next != previous.status) {
                        list[index] = previous.copy(status = next)
                        refreshChatSummaryLocked(chatId)
                        changed = true
                        if (next == MessageStatus.Read) readChats.add(chatId)
                    }
                }
                updates.add(chatId to localId)
            }
            if (changed) persistLocked()
        }
        updates.forEach { (chatId, localId) ->
            emit(BridgeEvent.MessageChanged(chatId, localId, status = status))
        }
        if (readChats.isNotEmpty()) {
            val names = synchronized(lock) { readChats.associateWith { chats[it]?.name ?: it } }
            names.forEach { (chatId, chatName) ->
                runCatching { BridgeNotifier.notifyRead(context, chatId, chatName) }
            }
        }
    }

    private fun prettyJid(jid: String): String {
        if (jid.isBlank()) return "未知会话"
        val user = jid.substringBefore('@').substringBefore(':')
        return if (user.length > 6) "…${user.takeLast(6)}" else user
    }

    private companion object {
        const val TAG = "WuppBridge"
    }
}
