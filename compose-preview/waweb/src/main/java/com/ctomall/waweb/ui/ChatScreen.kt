package com.ctomall.waweb.ui

import android.graphics.BitmapFactory
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.media.MediaPlayer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Reply
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ctomall.waweb.R
import com.ctomall.waweb.data.MessageStatus
import com.ctomall.waweb.data.GroupSummary
import com.ctomall.waweb.data.MessageReaction
import com.ctomall.waweb.data.WebChat
import com.ctomall.waweb.data.WebMessage
import com.ctomall.waweb.data.isImageMediaType
import com.ctomall.waweb.data.isAudioMediaType
import com.ctomall.waweb.data.isMediaMessageType
import java.time.Instant
import java.time.ZoneId
import java.io.File
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(
    chat: WebChat,
    messages: List<WebMessage>,
    typingName: String?,
    compact: Boolean,
    onBack: () -> Unit,
    onSend: (String, String?) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onRevokeMessage: (String) -> Unit = {},
    onEditMessage: (String, String) -> Unit = { _, _ -> },
    onReactMessage: (String, String) -> Unit = { _, _ -> },
    onDownloadMedia: (String) -> Unit = {},
    onSendImage: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    groupSummary: GroupSummary? = null,
    groupSummaryLoading: Boolean = false,
    groupSummaryError: String? = null,
    onLoadGroupInfo: () -> Unit = {},
    onCloseGroupInfo: () -> Unit = {},
    onTogglePinned: (Boolean) -> Unit = {},
    onToggleMuted: (Boolean) -> Unit = {},
    onToggleArchived: (Boolean) -> Unit = {},
    onOpenDemoControls: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var draft by remember(chat.id) { mutableStateOf("") }
    var replyToId by remember(chat.id) { mutableStateOf<String?>(null) }
    var actionMessageId by remember(chat.id) { mutableStateOf<String?>(null) }
    var editMessageId by remember(chat.id) { mutableStateOf<String?>(null) }
    var editDraft by remember(chat.id) { mutableStateOf("") }
    var showAttachments by remember(chat.id) { mutableStateOf(false) }
    var showGroupInfo by remember(chat.id) { mutableStateOf(false) }
    var playingVoiceId by remember(chat.id) { mutableStateOf<String?>(null) }
    var voicePlayer by remember(chat.id) { mutableStateOf<MediaPlayer?>(null) }
    val listState = rememberLazyListState()
    val context = LocalContext.current
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val picked = copyPickedFileToCache(context, uri, isImage = true)
            if (picked != null) {
                val caption = draft.trim()
                onSendImage(picked.first, picked.second, caption, picked.third)
                if (caption.isNotEmpty()) draft = ""
            } else onNotify("读取所选图片失败")
        }
    }
    val documentPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val picked = copyPickedFileToCache(context, uri, isImage = false)
            if (picked != null) {
                val caption = draft.trim()
                onSendImage(picked.first, picked.second, caption, picked.third)
                if (caption.isNotEmpty()) draft = ""
            } else onNotify("读取所选文件失败")
        }
    }
    fun stopVoice() {
        runCatching { voicePlayer?.stop() }
        runCatching { voicePlayer?.release() }
        voicePlayer = null
        playingVoiceId = null
    }
    fun toggleVoice(message: WebMessage) {
        if (playingVoiceId == message.id) {
            stopVoice()
            return
        }
        stopVoice()
        val path = message.localPath ?: return
        runCatching {
            val mp = MediaPlayer()
            mp.setDataSource(path)
            mp.prepare()
            mp.setOnCompletionListener { finished ->
                runCatching { finished.release() }
                if (voicePlayer === finished) {
                    voicePlayer = null
                    playingVoiceId = null
                }
            }
            mp.start()
            voicePlayer = mp
            playingVoiceId = message.id
        }.onFailure { error ->
            stopVoice()
            onNotify("无法播放语音：${error.message ?: "文件不可用"}")
        }
    }
    DisposableEffect(chat.id) {
        onDispose {
            runCatching { voicePlayer?.release() }
            voicePlayer = null
        }
    }
    val rows = remember(messages, chat.isGroup) { buildThreadRows(messages, chat.isGroup) }
    val messagesById = remember(messages) { messages.associateBy { it.id } }
    val replyMessage = replyToId?.let { messagesById[it] }

    LaunchedEffect(replyToId, replyMessage) {
        if (replyToId != null && replyMessage == null) replyToId = null
    }
    LaunchedEffect(rows.lastOrNull()?.key, typingName) {
        val target = when {
            typingName != null -> rows.size
            rows.isNotEmpty() -> rows.lastIndex
            else -> -1
        }
        if (target >= 0) listState.animateScrollToItem(target)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LocalWaPalette.current.wallpaper),
    ) {
        ChatHeader(
            chat = chat,
            typingName = typingName,
            compact = compact,
            onBack = onBack,
            onOpenDemoControls = onOpenDemoControls,
            onNotify = onNotify,
        )
        ChatActionStrip(
            chat = chat,
            onTogglePinned = onTogglePinned,
            onToggleMuted = onToggleMuted,
            onToggleArchived = onToggleArchived,
            groupInfoOpen = showGroupInfo,
            onOpenGroupInfo = {
                showGroupInfo = true
                onLoadGroupInfo()
            },
        )
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            val maxBubbleWidth = maxWidth * if (compact) 0.82f else 0.60f
            ChatWallpaper(Modifier.fillMaxSize())
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.Bottom,
            ) {
                items(
                    items = rows,
                    key = { it.key },
                ) { row ->
                    when (row) {
                        is ThreadRow.Day -> DayDivider(row.timestamp)
                        is ThreadRow.MessageRow -> ThreadMessageRow(
                            message = row.message,
                            chat = chat,
                            showSender = row.showSender,
                            maxBubbleWidth = maxBubbleWidth,
                            actionsOpen = actionMessageId == row.message.id,
                            onOpenActions = { actionMessageId = row.message.id },
                            onCloseActions = { actionMessageId = null },
                            onReply = {
                                replyToId = row.message.id
                                actionMessageId = null
                            },
                            onDelete = {
                                actionMessageId = null
                                onDeleteMessage(row.message.id)
                            },
                            onRevoke = {
                                actionMessageId = null
                                onRevokeMessage(row.message.id)
                            },
                            onEdit = {
                                actionMessageId = null
                                editDraft = row.message.text
                                editMessageId = row.message.id
                            },
                            onReact = { emoji ->
                                actionMessageId = null
                                onReactMessage(row.message.id, emoji)
                            },
                            onDownloadMedia = { onDownloadMedia(row.message.id) },
                            isVoicePlaying = playingVoiceId == row.message.id,
                            onToggleVoice = { toggleVoice(row.message) },
                            onNotify = onNotify,
                        )
                    }
                }
                if (typingName != null) {
                    item(key = "typing-indicator") {
                        TypingIndicator(
                            name = if (chat.isGroup) typingName else null,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
        Composer(
            draft = draft,
            onDraftChange = { draft = it },
            replyMessage = replyMessage,
            onCancelReply = { replyToId = null },
            onSend = {
                val text = draft.trim()
                if (text.isNotEmpty()) {
                    onSend(text, replyToId)
                    draft = ""
                    replyToId = null
                }
            },
            onOpenAttachments = { showAttachments = true },
            onNotify = onNotify,
        )
    }

    if (showAttachments) {
        AttachmentSheet(
            onDismiss = { showAttachments = false },
            onPick = { kind ->
                showAttachments = false
                when (kind) {
                    "photos" -> imagePicker.launch("image/*")
                    "document" -> documentPicker.launch("*/*")
                }
            },
            onNotify = onNotify,
        )
    }
    if (showGroupInfo) {
        GroupInfoSheet(
            chat = chat,
            summary = groupSummary,
            loading = groupSummaryLoading,
            error = groupSummaryError,
            onRetry = onLoadGroupInfo,
            onDismiss = {
                showGroupInfo = false
                onCloseGroupInfo()
            },
        )
    }

    val editingMessage = editMessageId?.let { id -> messagesById[id] }
    if (editingMessage != null) {
        AlertDialog(
            onDismissRequest = { editMessageId = null },
            title = { Text("编辑消息") },
            text = {
                OutlinedTextField(
                    value = editDraft,
                    onValueChange = { editDraft = it },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 5,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val text = editDraft.trim()
                    if (text.isNotEmpty()) {
                        val id = editingMessage.id
                        editMessageId = null
                        onEditMessage(id, text)
                    }
                }) { Text("保存") }
            },
            dismissButton = {
                TextButton(onClick = { editMessageId = null }) { Text("取消") }
            },
        )
    }
}

@Composable
private fun ChatActionStrip(
    chat: WebChat,
    onTogglePinned: (Boolean) -> Unit,
    onToggleMuted: (Boolean) -> Unit,
    onToggleArchived: (Boolean) -> Unit,
    groupInfoOpen: Boolean = false,
    onOpenGroupInfo: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LocalWaPalette.current.header)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WaFilterChip(
            label = if (chat.isPinned) "取消置顶" else "置顶",
            selected = chat.isPinned,
            onClick = { onTogglePinned(!chat.isPinned) },
        )
        WaFilterChip(
            label = if (chat.isMuted) "取消免打扰" else "免打扰",
            selected = chat.isMuted,
            onClick = { onToggleMuted(!chat.isMuted) },
        )
        WaFilterChip(
            label = if (chat.isArchived) "取消归档" else "归档",
            selected = chat.isArchived,
            onClick = { onToggleArchived(!chat.isArchived) },
        )
        if (chat.isGroup && onOpenGroupInfo != null) {
            WaFilterChip(
                label = "群资料",
                selected = groupInfoOpen,
                onClick = onOpenGroupInfo,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GroupInfoSheet(
    chat: WebChat,
    summary: GroupSummary?,
    loading: Boolean,
    error: String?,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalWaPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.dialogSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = "群资料",
                style = WaType.section.copy(fontSize = 18.sp),
                color = palette.textPrimary,
            )
            Spacer(Modifier.height(6.dp))
            when {
                loading && summary == null -> Text(
                    text = "正在通过协议桥加载群资料…",
                    style = WaType.bodySmall,
                    color = palette.textSecondary,
                )
                summary != null -> {
                    Text(
                        text = summary.subject.ifBlank { chat.name },
                        style = WaType.section.copy(fontSize = 17.sp),
                        color = palette.textPrimary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${summary.participantCount} 位成员 · ${summary.participants.count { it.isAdmin }} 位管理员",
                        style = WaType.bodySmall,
                        color = palette.textSecondary,
                    )
                    if (summary.description.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = summary.description.take(600),
                            style = WaType.bodySmall,
                            color = palette.textSecondary,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = palette.divider, thickness = 1.dp)
                    Spacer(Modifier.height(6.dp))
                    summary.participants.take(60).forEach { participant ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val displayName = participant.name?.takeIf { it.isNotBlank() } ?: participant.jid
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayName,
                                    style = WaType.bodySmall,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (displayName != participant.jid) {
                                    Text(
                                        text = participant.jid,
                                        style = WaType.bodySmall.copy(fontSize = 10.sp),
                                        color = palette.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            if (participant.isAdmin) PillBadge("管理员")
                        }
                    }
                    if (summary.participants.size > 60) {
                        Text(
                            text = "仅显示前 60 位成员（共 ${summary.participants.size} 位）",
                            style = WaType.bodySmall,
                            color = palette.textSecondary,
                        )
                    }
                }
                error != null -> {
                    Text(text = error, style = WaType.bodySmall, color = palette.danger)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "重试",
                        style = WaType.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.accent,
                        modifier = Modifier.clickable(role = Role.Button, onClick = onRetry).padding(vertical = 4.dp),
                    )
                }
                else -> Text(
                    text = "暂无群资料，点按重试加载。",
                    style = WaType.bodySmall,
                    color = palette.textSecondary,
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "关闭",
                style = WaType.body.copy(fontWeight = FontWeight.Medium),
                color = palette.accent,
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable(role = Role.Button, onClick = onDismiss)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun ChatHeader(
    chat: WebChat,
    typingName: String?,
    compact: Boolean,
    onBack: () -> Unit,
    onOpenDemoControls: () -> Unit,
    onNotify: (String) -> Unit,
) {
    val palette = LocalWaPalette.current
    val callUnavailable = stringResource(R.string.call_unavailable)
    val searchUnavailable = stringResource(R.string.in_thread_search_unavailable)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(palette.header)
            .padding(start = if (compact) 2.dp else 14.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (compact) {
            WaIconButton(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = stringResource(R.string.back),
                onClick = onBack,
                tint = palette.textSecondary,
            )
        }
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AvatarPreviewForChat(chat, size = 40.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chat.name,
                    style = WaType.section.copy(fontSize = 16.sp),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val subtitle = when {
                    typingName != null && chat.isGroup -> stringResource(
                        R.string.typing_named,
                        typingName,
                    )

                    typingName != null -> stringResource(R.string.typing)
                    chat.isGroup -> stringResource(R.string.group_members)
                    else -> stringResource(R.string.online)
                }
                Text(
                    text = subtitle,
                    style = WaType.meta.copy(fontSize = 11.5.sp),
                    color = if (typingName != null) palette.accent else palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (!compact) {
            WaIconButton(
                icon = Icons.Outlined.Search,
                contentDescription = stringResource(R.string.search),
                onClick = { onNotify(searchUnavailable) },
                tint = palette.textSecondary,
            )
        }
        WaIconButton(
            icon = Icons.Outlined.Videocam,
            contentDescription = stringResource(R.string.video_call),
            onClick = { onNotify(callUnavailable) },
            tint = palette.textSecondary,
        )
        WaIconButton(
            icon = Icons.Outlined.Call,
            contentDescription = stringResource(R.string.audio_call),
            onClick = { onNotify(callUnavailable) },
            tint = palette.textSecondary,
        )
        WaIconButton(
            icon = Icons.Outlined.MoreVert,
            contentDescription = stringResource(R.string.more_options),
            onClick = onOpenDemoControls,
            tint = palette.textSecondary,
        )
    }
}

private sealed interface ThreadRow {
    val key: String

    data class Day(val timestamp: Long, override val key: String) : ThreadRow

    data class MessageRow(
        val message: WebMessage,
        val showSender: Boolean,
    ) : ThreadRow {
        override val key: String = "message-${message.id}"
    }
}

private fun buildThreadRows(
    messages: List<WebMessage>,
    isGroup: Boolean,
): List<ThreadRow> {
    val rows = ArrayList<ThreadRow>(messages.size + 3)
    var previous: WebMessage? = null
    for (message in messages) {
        val day = dayEpoch(message.timestamp)
        if (previous == null || day != dayEpoch(previous.timestamp)) {
            rows += ThreadRow.Day(
                timestamp = message.timestamp,
                key = "day-$day",
            )
        }
        val sameSender = previous != null &&
            previous.senderName == message.senderName &&
            message.timestamp - previous.timestamp <= 5 * 60_000L
        val showSender = isGroup && !message.fromMe && !sameSender
        rows += ThreadRow.MessageRow(message = message, showSender = showSender)
        previous = message
    }
    return rows
}

private fun dayEpoch(timestamp: Long): Long =
    Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()

@Composable
private fun DayDivider(timestamp: Long) {
    val palette = LocalWaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(palette.incomingBubble.copy(alpha = 0.96f))
                .padding(horizontal = 11.dp, vertical = 5.dp),
        ) {
            Text(
                text = dayHeaderLabel(timestamp),
                style = WaType.meta.copy(fontSize = 11.5.sp),
                color = palette.bubbleMeta,
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ThreadMessageRow(
    message: WebMessage,
    chat: WebChat,
    showSender: Boolean,
    maxBubbleWidth: Dp,
    actionsOpen: Boolean,
    onOpenActions: () -> Unit,
    onCloseActions: () -> Unit,
    onReply: () -> Unit,
    onDelete: () -> Unit,
    onRevoke: () -> Unit,
    onEdit: () -> Unit,
    onReact: (String) -> Unit,
    onDownloadMedia: () -> Unit,
    isVoicePlaying: Boolean = false,
    onToggleVoice: () -> Unit = {},
    onNotify: (String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    val copiedLabel = stringResource(R.string.copied)
    val canDownload = isMediaMessageType(message.msgType) &&
        message.localPath == null && message.mediaState != "DOWNLOADING"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 9.dp, vertical = 1.dp),
        horizontalArrangement = if (message.fromMe) Arrangement.End else Arrangement.Start,
    ) {
        Box {
            MessageBubble(
                message = message,
                chat = chat,
                showSender = showSender,
                isVoicePlaying = isVoicePlaying,
                onToggleVoice = onToggleVoice,
                modifier = Modifier
                    .widthIn(max = maxBubbleWidth)
                    .clip(
                        RoundedCornerShape(
                            topStart = if (message.fromMe) 12.dp else 4.dp,
                            topEnd = if (message.fromMe) 4.dp else 12.dp,
                            bottomStart = 12.dp,
                            bottomEnd = 12.dp,
                        ),
                    )
                    .combinedClickable(
                        role = Role.Button,
                        onClick = { if (canDownload) onDownloadMedia() },
                        onLongClick = onOpenActions,
                    ),
            )
            DropdownMenu(
                expanded = actionsOpen,
                onDismissRequest = onCloseActions,
                containerColor = LocalWaPalette.current.dialogSurface,
                tonalElevation = 0.dp,
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.reply)) },
                    leadingIcon = {
                        Icon(Icons.Outlined.Reply, contentDescription = null)
                    },
                    onClick = onReply,
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.copy)) },
                    leadingIcon = {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = null)
                    },
                    onClick = {
                        clipboard.setText(AnnotatedString(message.text))
                        onCloseActions()
                        onNotify(copiedLabel)
                    },
                )
                if (!message.isRevoked) {
                    val mineThumb = message.reactions.any { it.fromMe && it.emoji == "👍" }
                    DropdownMenuItem(
                        text = { Text(if (mineThumb) "取消 👍" else "👍 表情反应") },
                        onClick = { onReact(if (mineThumb) "" else "👍") },
                    )
                }
                if (message.fromMe && !message.isRevoked) {
                    DropdownMenuItem(
                        text = { Text("撤回") },
                        onClick = onRevoke,
                    )
                    DropdownMenuItem(
                        text = { Text("编辑") },
                        onClick = onEdit,
                    )
                }
                if (canDownload) {
                    DropdownMenuItem(
                        text = { Text(if (message.mediaState == "FAILED") "重试下载媒体" else "下载媒体") },
                        onClick = onDownloadMedia,
                    )
                }
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "删除（仅本地）",
                            color = LocalWaPalette.current.danger,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            tint = LocalWaPalette.current.danger,
                        )
                    },
                    onClick = onDelete,
                )
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: WebMessage,
    chat: WebChat,
    showSender: Boolean,
    isVoicePlaying: Boolean = false,
    onToggleVoice: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val palette = LocalWaPalette.current
    val bubbleColor = if (message.fromMe) palette.outgoingBubble else palette.incomingBubble
    val isImageMedia = isImageMediaType(message.msgType)
    val imageBitmap = remember(message.localPath) {
        message.localPath?.takeIf { isImageMedia }?.let { decodeMediaThumbnail(it) }
    }
    val mediaStatus = when {
        !isMediaMessageType(message.msgType) -> ""
        message.mediaState == "DOWNLOADING" -> "正在下载…"
        message.mediaState == "FAILED" -> "下载失败" +
            (message.mediaError?.let { "：$it" } ?: "") + " · 点按重试"
        message.localPath != null -> if (isImageMedia) "" else "媒体已下载"
        else -> "点按下载媒体"
    }
    Column(
        modifier = modifier
            .background(bubbleColor)
            .padding(start = 8.dp, end = 9.dp, top = 6.dp, bottom = 4.dp),
    ) {
        if (showSender) {
            Text(
                text = message.senderName ?: stringResource(R.string.unknown_contact),
                color = senderNameColor(message.senderName.orEmpty()),
                fontSize = 13.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
        }
        message.replyTo?.let { reply ->
            ReplyQuote(
                sender = reply.senderName ?: stringResource(R.string.you),
                preview = reply.preview,
                modifier = Modifier.padding(bottom = 5.dp),
            )
        }
        if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap.asImageBitmap(),
                contentDescription = "图片消息",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .widthIn(max = 220.dp)
                    .heightIn(max = 240.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )
            Spacer(Modifier.height(4.dp))
        }
        if (mediaStatus.isNotBlank()) {
            Text(
                text = mediaStatus,
                style = WaType.bubbleMeta,
                color = if (message.mediaState == "FAILED") palette.danger else palette.bubbleMeta,
            )
            Spacer(Modifier.height(2.dp))
        }
        if (message.msgType == "DOCUMENT" && !message.fileName.isNullOrBlank()) {
            Text(
                text = "📎 ${message.fileName}",
                style = WaType.bubbleMeta,
                color = palette.bubbleText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(bottom = 2.dp),
            )
        }
        if (isAudioMediaType(message.msgType) && message.localPath != null) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.bubbleText.copy(alpha = 0.08f))
                    .clickable(role = Role.Button, onClick = onToggleVoice)
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = if (isVoicePlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                    contentDescription = if (isVoicePlaying) "暂停语音" else "播放语音",
                    tint = palette.bubbleText,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = if (isVoicePlaying) "正在播放…" else
                        "播放语音" + if (message.durationSec > 0) " · ${message.durationSec}s" else "",
                    style = WaType.bubbleMeta,
                    color = palette.bubbleText,
                )
            }
            Spacer(Modifier.height(3.dp))
        }
        val hideImagePlaceholder = imageBitmap != null && message.text.startsWith("📷")
        if (message.isRevoked) {
            Text(
                text = "此消息已撤回",
                style = WaType.bubble.copy(fontStyle = FontStyle.Italic),
                color = palette.bubbleMeta,
            )
        } else if (!hideImagePlaceholder) {
            Text(
                text = message.text,
                style = WaType.bubble,
                color = palette.bubbleText,
            )
        }
        if (message.reactions.isNotEmpty()) {
            Spacer(Modifier.height(3.dp))
            ReactionSummary(
                reactions = message.reactions,
                color = palette.bubbleText,
            )
        }
        Row(
            modifier = Modifier
                .align(Alignment.End)
                .padding(top = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (message.edited) {
                Text(
                    text = stringResource(R.string.edited),
                    style = WaType.bubbleMeta,
                    color = palette.bubbleMeta,
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = messageTime(message.timestamp),
                style = WaType.bubbleMeta,
                color = palette.bubbleMeta,
                maxLines = 1,
            )
            if (message.fromMe) {
                Spacer(Modifier.width(4.dp))
                StatusTicks(message.status)
            }
        }
        if (message.status == MessageStatus.Failed) {
            Text(
                text = stringResource(R.string.message_failed),
                style = WaType.bubbleMeta,
                color = palette.danger,
                modifier = Modifier.align(Alignment.End),
            )
        }
    }
}

@Composable
private fun ReactionSummary(
    reactions: List<MessageReaction>,
    color: Color,
) {
    val reduceMotion = LocalReduceMotion.current
    val key = remember(reactions) {
        reactions.joinToString("|") { "${it.senderKey}:${it.emoji}" }
    }
    val summary = remember(reactions) { reactionSummaryLabel(reactions) }
    val scale = remember { Animatable(1f) }
    val alpha = remember { Animatable(1f) }
    LaunchedEffect(key, reduceMotion) {
        if (reduceMotion) {
            scale.snapTo(1f)
            alpha.snapTo(1f)
            return@LaunchedEffect
        }
        scale.snapTo(MotionTokens.REACTION_SCALE_FROM)
        alpha.snapTo(0f)
        coroutineScope {
            launch {
                alpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = MotionTokens.REACTION_FADE_MS,
                        easing = CubicBezierEasing(
                            MotionTokens.EASE_OUT_X1,
                            MotionTokens.EASE_OUT_Y1,
                            MotionTokens.EASE_OUT_X2,
                            MotionTokens.EASE_OUT_Y2,
                        ),
                    ),
                )
            }
            launch {
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = MotionTokens.REACTION_DAMPING,
                        stiffness = MotionTokens.REACTION_STIFFNESS,
                    ),
                )
            }
        }
    }
    Text(
        text = summary,
        color = color,
        fontSize = 15.sp,
        lineHeight = 19.sp,
        modifier = Modifier.graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
            this.alpha = alpha.value
        },
    )
}

/** Copies a picked content URI into app cache; returns (absolutePath, mimeType) or null on failure. */
private fun copyPickedFileToCache(context: Context, uri: Uri, isImage: Boolean): Triple<String, String, String>? {
    val mime = context.contentResolver.getType(uri)
        ?: if (isImage) "image/jpeg" else "application/octet-stream"
    val ext = when {
        mime.contains("png") -> "png"
        mime.contains("webp") -> "webp"
        mime.contains("gif") -> "gif"
        mime.contains("jpeg") || mime.contains("jpg") -> "jpg"
        mime.contains("pdf") -> "pdf"
        mime.contains("word") -> "docx"
        mime.contains("sheet") || mime.contains("excel") -> "xlsx"
        mime.contains("zip") -> "zip"
        mime.contains("text") -> "txt"
        mime.startsWith("video/") -> "mp4"
        mime.startsWith("audio/") -> "m4a"
        else -> if (isImage) "jpg" else "bin"
    }
    val file = File(context.cacheDir, "outgoing_${System.currentTimeMillis()}.$ext")
    val copied = runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        } != null
    }.getOrDefault(false)
    val displayName = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()?.takeIf { it.isNotBlank() } ?: file.name
    return if (copied) Triple(file.absolutePath, mime, displayName) else null
}

private fun decodeMediaThumbnail(path: String): android.graphics.Bitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
    var sample = 1
    val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
    while (maxDim / sample > 720) sample *= 2
    BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
}.getOrNull()

@Composable
private fun ReplyQuote(
    sender: String,
    preview: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWaPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(6.dp))
            .background(palette.bubbleText.copy(alpha = 0.07f))
            .padding(start = 0.dp, end = 8.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(senderNameColor(sender)),
        )
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = sender,
                color = senderNameColor(sender),
                fontSize = 12.5.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = preview,
                color = palette.bubbleMeta,
                fontSize = 12.5.sp,
                lineHeight = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TypingIndicator(
    name: String?,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWaPalette.current
    val label = if (name != null) {
        stringResource(R.string.typing_named, name)
    } else {
        stringResource(R.string.typing)
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.incomingBubble)
            .semantics { contentDescription = label }
            .padding(horizontal = 13.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(3) { index ->
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(palette.textMuted.copy(alpha = 0.42f + index * 0.22f)),
            )
        }
    }
}

@Composable
private fun Composer(
    draft: String,
    onDraftChange: (String) -> Unit,
    replyMessage: WebMessage?,
    onCancelReply: () -> Unit,
    onSend: () -> Unit,
    onOpenAttachments: () -> Unit,
    onNotify: (String) -> Unit,
) {
    val palette = LocalWaPalette.current
    val emojiUnavailable = stringResource(R.string.emoji_unavailable)
    val voiceUnavailable = stringResource(R.string.voice_unavailable)
    Column(Modifier.fillMaxWidth().background(palette.composerArea)) {
        if (replyMessage != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 4.dp, top = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ReplyQuote(
                    sender = if (replyMessage.fromMe) {
                        stringResource(R.string.you)
                    } else {
                        replyMessage.senderName ?: stringResource(R.string.unknown_contact)
                    },
                    preview = replyMessage.text.replace('\n', ' '),
                    modifier = Modifier.weight(1f),
                )
                WaIconButton(
                    icon = Icons.Outlined.Close,
                    contentDescription = stringResource(R.string.stop_reply),
                    onClick = onCancelReply,
                    tint = palette.textSecondary,
                    iconSize = 19.dp,
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp, vertical = 6.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            WaIconButton(
                icon = Icons.Outlined.EmojiEmotions,
                contentDescription = stringResource(R.string.emoji),
                onClick = { onNotify(emojiUnavailable) },
                tint = palette.textSecondary,
                iconSize = 24.dp,
            )
            WaIconButton(
                icon = Icons.Outlined.AttachFile,
                contentDescription = stringResource(R.string.attach),
                onClick = onOpenAttachments,
                tint = palette.textSecondary,
                iconSize = 24.dp,
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.composerField)
                    .heightIn(min = 44.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (draft.isEmpty()) {
                    Text(
                        text = stringResource(R.string.type_message),
                        style = WaType.body,
                        color = palette.placeholder,
                        modifier = Modifier.padding(horizontal = 14.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = draft,
                    onValueChange = onDraftChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    textStyle = WaType.body.copy(color = palette.textPrimary),
                    cursorBrush = SolidColor(palette.accent),
                    maxLines = 5,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() }),
                )
            }
            if (draft.isBlank()) {
                WaIconButton(
                    icon = Icons.Outlined.Mic,
                    contentDescription = stringResource(R.string.microphone),
                    onClick = { onNotify(voiceUnavailable) },
                    tint = palette.textSecondary,
                    iconSize = 24.dp,
                )
            } else {
                WaIconButton(
                    icon = Icons.AutoMirrored.Filled.Send,
                    contentDescription = stringResource(R.string.send),
                    onClick = onSend,
                    tint = palette.accent,
                    iconSize = 25.dp,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AttachmentSheet(
    onDismiss: () -> Unit,
    onPick: (String) -> Unit,
    onNotify: (String) -> Unit,
) {
    val palette = LocalWaPalette.current
    val unavailable = stringResource(R.string.attachment_unavailable)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.dialogSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(
                text = stringResource(R.string.attach),
                style = WaType.section.copy(fontSize = 17.sp),
                color = palette.textPrimary,
                modifier = Modifier.padding(bottom = 10.dp),
            )
            AttachmentOption(
                icon = Icons.Outlined.Photo,
                label = stringResource(R.string.attachment_photos),
            ) {
                onPick("photos")
            }
            AttachmentOption(
                icon = Icons.Outlined.CameraAlt,
                label = stringResource(R.string.attachment_camera),
            ) {
                onPick("camera")
                onNotify(unavailable)
            }
            AttachmentOption(
                icon = Icons.Outlined.Description,
                label = stringResource(R.string.attachment_document),
            ) {
                onPick("document")
            }
            AttachmentOption(
                icon = Icons.Outlined.LocationOn,
                label = stringResource(R.string.attachment_location),
            ) {
                onPick("location")
                onNotify(unavailable)
            }
            AttachmentOption(
                icon = Icons.Outlined.Person,
                label = stringResource(R.string.attachment_contact),
            ) {
                onPick("contact")
                onNotify(unavailable)
            }
        }
    }
}

@Composable
private fun AttachmentOption(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val palette = LocalWaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(palette.railSelected),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            style = WaType.body.copy(fontWeight = FontWeight.Medium),
            color = palette.textPrimary,
        )
    }
}

/**
 * Low-contrast original line-art so the chat background has the familiar
 * WhatsApp Web warmth without copying its proprietary doodle artwork.
 */
@Composable
private fun ChatWallpaper(modifier: Modifier = Modifier) {
    val palette = LocalWaPalette.current
    androidx.compose.foundation.Canvas(modifier = modifier) {
        drawRect(palette.wallpaper)
        val cell = 94.dp.toPx()
        val stroke = 1.25.dp.toPx()
        val ink = palette.wallpaperInk.copy(alpha = if (palette.isDark) 0.50f else 0.55f)
        var row = 0
        var y = -cell / 2
        while (y < size.height + cell) {
            var column = 0
            var x = -cell / 2
            while (x < size.width + cell) {
                val seed = (row * 7 + column * 13) and 0x7FFFFFFF
                val cx = x + cell * 0.5f
                val cy = y + cell * 0.5f
                when (seed % 6) {
                    0 -> {
                        drawCircle(ink, cell * 0.15f, center = androidx.compose.ui.geometry.Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(stroke))
                        drawArc(
                            color = ink,
                            startAngle = 30f,
                            sweepAngle = 220f,
                            useCenter = false,
                            topLeft = androidx.compose.ui.geometry.Offset(cx - cell * 0.22f, cy - cell * 0.22f),
                            size = androidx.compose.ui.geometry.Size(cell * 0.44f, cell * 0.44f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(stroke),
                        )
                    }

                    1 -> {
                        val r = cell * 0.17f
                        val heart = androidx.compose.ui.graphics.Path().apply {
                            moveTo(cx, cy + r)
                            cubicTo(cx - r * 1.5f, cy - r * 0.1f, cx - r * 0.8f, cy - r * 0.9f, cx, cy - r * 0.3f)
                            cubicTo(cx + r * 0.8f, cy - r * 0.9f, cx + r * 1.5f, cy - r * 0.1f, cx, cy + r)
                            close()
                        }
                        drawPath(heart, ink, style = androidx.compose.ui.graphics.drawscope.Stroke(stroke))
                    }

                    2 -> {
                        drawRoundRect(
                            color = ink,
                            topLeft = androidx.compose.ui.geometry.Offset(cx - cell * 0.2f, cy - cell * 0.14f),
                            size = androidx.compose.ui.geometry.Size(cell * 0.4f, cell * 0.28f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cell * 0.08f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(stroke),
                        )
                        drawLine(
                            color = ink,
                            start = androidx.compose.ui.geometry.Offset(cx - cell * 0.1f, cy + cell * 0.14f),
                            end = androidx.compose.ui.geometry.Offset(cx - cell * 0.17f, cy + cell * 0.23f),
                            strokeWidth = stroke,
                        )
                    }

                    3 -> {
                        drawLine(
                            color = ink,
                            start = androidx.compose.ui.geometry.Offset(cx - cell * 0.22f, cy),
                            end = androidx.compose.ui.geometry.Offset(cx + cell * 0.22f, cy),
                            strokeWidth = stroke,
                        )
                        drawLine(
                            color = ink,
                            start = androidx.compose.ui.geometry.Offset(cx, cy - cell * 0.22f),
                            end = androidx.compose.ui.geometry.Offset(cx, cy + cell * 0.22f),
                            strokeWidth = stroke,
                        )
                        drawCircle(ink, cell * 0.07f, center = androidx.compose.ui.geometry.Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(stroke))
                    }

                    4 -> {
                        drawCircle(ink, cell * 0.19f, center = androidx.compose.ui.geometry.Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(stroke))
                        drawCircle(ink, cell * 0.07f, center = androidx.compose.ui.geometry.Offset(cx, cy))
                    }

                    else -> {
                        drawArc(
                            color = ink,
                            startAngle = 190f,
                            sweepAngle = 160f,
                            useCenter = false,
                            topLeft = androidx.compose.ui.geometry.Offset(cx - cell * 0.22f, cy - cell * 0.12f),
                            size = androidx.compose.ui.geometry.Size(cell * 0.44f, cell * 0.44f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(stroke),
                        )
                    }
                }
                x += cell
                column += 1
            }
            y += cell
            row += 1
        }
    }
}
