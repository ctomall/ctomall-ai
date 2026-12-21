package com.ctomall.waweb.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SystemUpdateAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ctomall.waweb.AppIntents
import com.ctomall.waweb.AutoUpdateScheduler
import com.ctomall.waweb.R
import com.ctomall.waweb.BuildConfig
import com.ctomall.ai.compose.PreviewOtaConfig
import com.ctomall.ai.compose.PreviewUpdater
import com.ctomall.ai.compose.PreviewUpdateCheck
import com.ctomall.waweb.data.ChatFilter
import com.ctomall.waweb.data.WebChat
import com.ctomall.waweb.data.WebClientStore
import com.ctomall.waweb.data.WebUiState
import com.ctomall.waweb.data.inboxOrder
import kotlinx.coroutines.launch

@Composable
fun WaWebApp(store: WebClientStore) {
    val state by store.state.collectAsStateWithLifecycle()
    val availableUpdateVersion by AutoUpdateScheduler.availableVersion.collectAsStateWithLifecycle()
    val pendingChatId by AppIntents.openChat.collectAsStateWithLifecycle()
    val openUpdatesRequested by AppIntents.openUpdates.collectAsStateWithLifecycle()
    val palette = LocalWaPalette.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val notify: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = state.activeChatId != null) {
        store.closeChat()
    }

    // Notification deep link: open the specific chat once chats are loaded/linked.
    LaunchedEffect(pendingChatId, state.isLinked, state.chats, state.archivedChats) {
        val target = pendingChatId ?: return@LaunchedEffect
        if (!state.isLinked) return@LaunchedEffect
        val known = state.chats.any { it.id == target } || state.archivedChats.any { it.id == target }
        if (known) {
            store.openChat(target)
            AppIntents.consumeChat(target)
        } else if (state.chats.isNotEmpty()) {
            // Unknown/removed chat: drop the stale deep link rather than leaving it pending forever.
            AppIntents.consumeChat(target)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.appBackground),
    ) {
        val pageModifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
        if (!state.isLinked) {
            LinkDeviceScreen(
                state = state,
                onRefreshQr = store::requestQr,
                onEnterDemo = store::enterDemo,
                onNotify = notify,
                modifier = pageModifier,
            )
        } else {
            HomeSurface(
                state = state,
                store = store,
                onNotify = notify,
                availableUpdateVersion = availableUpdateVersion,
                openUpdatesRequested = openUpdatesRequested,
                onOpenUpdatesHandled = AppIntents::consumeUpdates,
                modifier = pageModifier,
            )
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .imePadding()
                .padding(12.dp),
        ) { data ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.textPrimary)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    text = data.visuals.message,
                    style = WaType.bodySmall,
                    color = palette.panel,
                )
            }
        }
    }
}

@Composable
private fun HomeSurface(
    state: WebUiState,
    store: WebClientStore,
    onNotify: (String) -> Unit,
    availableUpdateVersion: String?,
    openUpdatesRequested: Boolean,
    onOpenUpdatesHandled: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWaPalette.current
    val reduceMotion = LocalReduceMotion.current
    var filterName by rememberSaveable { mutableStateOf(ChatFilter.All.name) }
    var query by rememberSaveable { mutableStateOf("") }
    var showArchived by rememberSaveable { mutableStateOf(false) }
    var showDemoControls by rememberSaveable { mutableStateOf(false) }
    var showNewChat by rememberSaveable { mutableStateOf(false) }
    var updateCheckToken by remember { mutableStateOf(0) }
    var homeTabName by rememberSaveable { mutableStateOf(HomeTab.Chats.name) }
    val homeTab = runCatching { HomeTab.valueOf(homeTabName) }.getOrDefault(HomeTab.Chats)
    val filter = remember(filterName) {
        runCatching { ChatFilter.valueOf(filterName) }.getOrDefault(ChatFilter.All)
    }
    val railUnavailable = stringResource(R.string.rail_unavailable)
    val deletionNotice = stringResource(R.string.message_deleted_notice)
    val demoNoActiveChat = stringResource(R.string.demo_no_active_chat)
    val demoModeChip = stringResource(R.string.demo_mode_chip)

    fun selectFilter(next: ChatFilter) {
        filterName = next.name
    }

    LaunchedEffect(openUpdatesRequested) {
        if (openUpdatesRequested) {
            showNewChat = false
            showDemoControls = true
            updateCheckToken += 1
            onOpenUpdatesHandled()
        }
    }

    BoxWithConstraints(modifier = modifier) {
        val expanded = maxWidth >= 800.dp
        val listModifier = if (expanded) {
            Modifier
                .width(if (maxWidth >= 1080.dp) 388.dp else 338.dp)
                .fillMaxHeight()
        } else {
            Modifier.fillMaxSize()
        }
        val chatList: @Composable () -> Unit = {
            ChatListPane(
                state = state,
                query = query,
                onQueryChange = { query = it },
                filter = filter,
                onFilterChange = ::selectFilter,
                showArchived = showArchived,
                onShowArchived = { archived ->
                    showArchived = archived
                    filterName = ChatFilter.All.name
                    query = ""
                },
                onOpenChat = store::openChat,
                onNewChat = { showNewChat = true },
                onOpenDemoControls = { showDemoControls = true },
                updateAvailableVersion = if (state.isDemoTransport) null else availableUpdateVersion,
                onOpenUpdates = {
                    showNewChat = false
                    showDemoControls = true
                    updateCheckToken += 1
                },
                modifier = listModifier,
            )
        }
        if (expanded) {
            Row(Modifier.fillMaxSize().background(palette.appBackground)) {
                WaRail(
                    selected = RailDestination.Chats,
                    onSelect = { destination ->
                        if (destination != RailDestination.Chats) onNotify(railUnavailable)
                    },
                    onOpenAccount = { showDemoControls = true },
                )
                chatList()
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(palette.divider),
                )
                val activeChat = state.activeChat
                if (activeChat == null) {
                    ConversationPlaceholder(modifier = Modifier.weight(1f))
                } else {
                    ChatScreen(
                        chat = activeChat,
                        messages = state.messagesByChat[activeChat.id].orEmpty(),
                        typingName = state.typingByChat[activeChat.id],
                        compact = false,
                        onBack = store::closeChat,
                        onSend = { text, replyToId ->
                            store.sendMessage(activeChat.id, text, replyToId)
                        },
                        onDeleteMessage = { messageId ->
                            store.deleteMessage(activeChat.id, messageId)
                            onNotify(deletionNotice)
                        },
                        onRevokeMessage = { messageId ->
                            store.revokeMessage(activeChat.id, messageId) { ok ->
                                onNotify(if (ok) "已请求撤回消息" else "撤回失败：未连接到协议桥")
                            }
                        },
                        onEditMessage = { messageId, newText ->
                            store.editMessage(activeChat.id, messageId, newText) { ok ->
                                onNotify(if (ok) "已保存消息编辑" else "编辑失败：未连接到协议桥")
                            }
                        },
                        onReactMessage = { messageId, emoji ->
                            store.reactToMessage(activeChat.id, messageId, emoji) { ok ->
                                onNotify(
                                    when {
                                        !ok -> "表情发送失败：未连接到协议桥"
                                        emoji.isBlank() -> "已取消 👍"
                                        else -> "已添加 👍"
                                    },
                                )
                            }
                        },
                        onDownloadMedia = { messageId ->
                            store.requestMediaDownload(activeChat.id, messageId) { ok ->
                                onNotify(if (ok) "已请求下载媒体" else "下载失败：未连接到协议桥")
                            }
                        },
                        onSendImage = { path, mime, caption, fileName ->
                            store.sendMedia(activeChat.id, path, mime, caption, fileName)
                        },
                        groupSummary = state.groupSummary,
                        groupSummaryLoading = state.groupSummaryLoading,
                        groupSummaryError = state.groupSummaryError,
                        onLoadGroupInfo = { store.loadGroupSummary(activeChat.id) },
                        onCloseGroupInfo = store::clearGroupSummary,
                        onTogglePinned = { next ->
                            store.setPinned(activeChat.id, next) { ok ->
                                onNotify(
                                    when {
                                        !ok -> "操作失败：未连接到协议桥，请稍后重试"
                                        next -> "已置顶会话"
                                        else -> "已取消置顶"
                                    },
                                )
                            }
                        },
                        onToggleMuted = { next ->
                            store.setMuted(activeChat.id, next) { ok ->
                                onNotify(
                                    when {
                                        !ok -> "操作失败：未连接到协议桥，请稍后重试"
                                        next -> "已免打扰该会话"
                                        else -> "已取消免打扰"
                                    },
                                )
                            }
                        },
                        onToggleArchived = { next ->
                            store.setArchived(activeChat.id, next) { ok ->
                                onNotify(
                                    when {
                                        !ok -> "操作失败：未连接到协议桥，请稍后重试"
                                        next -> "已归档会话（在会话列表顶部查看归档）"
                                        else -> "已取消归档"
                                    },
                                )
                            }
                        },
                        onOpenDemoControls = { showDemoControls = true },
                        onNotify = onNotify,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }
        } else {
            val activeChat = state.activeChat
            Column(Modifier.fillMaxSize().background(palette.appBackground)) {
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    AnimatedContent(
                        targetState = homeTab,
                        transitionSpec = {
                            if (reduceMotion) {
                                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                            } else {
                                (
                                    fadeIn(tween(MotionTokens.PAGE_FADE_MS)) +
                                        scaleIn(
                                            initialScale = MotionTokens.PAGE_SCALE_FROM,
                                            animationSpec = tween(MotionTokens.PAGE_FADE_MS),
                                        )
                                    ) togetherWith fadeOut(tween(MotionTokens.PAGE_FADE_OUT_MS))
                            }
                        },
                        label = "homeTabContent",
                    ) { tab ->
                        when {
                        tab == HomeTab.Updates -> UpdatesPane(
                            onNotify = onNotify,
                            modifier = Modifier.fillMaxSize(),
                        )
                        tab == HomeTab.Settings -> SettingsPane(
                            state = state,
                            store = store,
                            onNotify = onNotify,
                            modifier = Modifier.fillMaxSize(),
                        )
                        activeChat == null -> chatList()
                        else -> {
                            ChatScreen(
                    chat = activeChat,
                    messages = state.messagesByChat[activeChat.id].orEmpty(),
                    typingName = state.typingByChat[activeChat.id],
                    compact = true,
                    onBack = store::closeChat,
                    onSend = { text, replyToId ->
                        store.sendMessage(activeChat.id, text, replyToId)
                    },
                    onDeleteMessage = { messageId ->
                        store.deleteMessage(activeChat.id, messageId)
                        onNotify(deletionNotice)
                    },
                    onRevokeMessage = { messageId ->
                        store.revokeMessage(activeChat.id, messageId) { ok ->
                            onNotify(if (ok) "已请求撤回消息" else "撤回失败：未连接到协议桥")
                        }
                    },
                    onEditMessage = { messageId, newText ->
                        store.editMessage(activeChat.id, messageId, newText) { ok ->
                            onNotify(if (ok) "已保存消息编辑" else "编辑失败：未连接到协议桥")
                        }
                    },
                    onReactMessage = { messageId, emoji ->
                        store.reactToMessage(activeChat.id, messageId, emoji) { ok ->
                            onNotify(
                                when {
                                    !ok -> "表情发送失败：未连接到协议桥"
                                    emoji.isBlank() -> "已取消 👍"
                                    else -> "已添加 👍"
                                },
                            )
                        }
                    },
                    onDownloadMedia = { messageId ->
                        store.requestMediaDownload(activeChat.id, messageId) { ok ->
                            onNotify(if (ok) "已请求下载媒体" else "下载失败：未连接到协议桥")
                        }
                    },
                    onSendImage = { path, mime, caption, fileName ->
                        store.sendMedia(activeChat.id, path, mime, caption, fileName)
                    },
                    groupSummary = state.groupSummary,
                    groupSummaryLoading = state.groupSummaryLoading,
                    groupSummaryError = state.groupSummaryError,
                    onLoadGroupInfo = { store.loadGroupSummary(activeChat.id) },
                    onCloseGroupInfo = store::clearGroupSummary,
                    onTogglePinned = { next ->
                        store.setPinned(activeChat.id, next) { ok ->
                            onNotify(
                                when {
                                    !ok -> "操作失败：未连接到协议桥，请稍后重试"
                                    next -> "已置顶会话"
                                    else -> "已取消置顶"
                                },
                            )
                        }
                    },
                    onToggleMuted = { next ->
                        store.setMuted(activeChat.id, next) { ok ->
                            onNotify(
                                when {
                                    !ok -> "操作失败：未连接到协议桥，请稍后重试"
                                    next -> "已免打扰该会话"
                                    else -> "已取消免打扰"
                                },
                            )
                        }
                    },
                    onToggleArchived = { next ->
                        store.setArchived(activeChat.id, next) { ok ->
                            onNotify(
                                when {
                                    !ok -> "操作失败：未连接到协议桥，请稍后重试"
                                    next -> "已归档会话（在会话列表顶部查看归档）"
                                    else -> "已取消归档"
                                },
                            )
                        }
                    },
                    onOpenDemoControls = { showDemoControls = true },
                    onNotify = onNotify,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        }
                    }
                }
                if (homeTab != HomeTab.Chats || activeChat == null) {
                    WaBottomNav(
                        selected = homeTab,
                        onSelect = { tab ->
                            homeTabName = tab.name
                            if (tab != HomeTab.Chats) store.closeChat()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }

    if (showDemoControls) {
        if (state.isDemoTransport) {
            DemoControlsSheet(
            demoModeChip = demoModeChip,
            onDismiss = { showDemoControls = false },
            onSimulate = {
                val target = state.activeChatId
                    ?: state.chats
                        .filterNot { it.isArchived }
                        .maxByOrNull { it.lastTimestamp }
                        ?.id
                if (target == null) {
                    onNotify(demoNoActiveChat)
                } else {
                    showDemoControls = false
                    store.simulateIncoming(target)
                }
            },
                onLeave = {
                    showDemoControls = false
                    showArchived = false
                    query = ""
                    filterName = ChatFilter.All.name
                    store.leaveDemo()
                },
            )
        } else {
            RealAccountSheet(
                onDismiss = { showDemoControls = false },
                onNotify = onNotify,
                autoCheckToken = updateCheckToken,
            )
        }
    }

    if (showNewChat) {
        StartChatSheet(
            state = state,
            onDismiss = { showNewChat = false },
            onLookup = { store.lookupPhoneNumbers(it) },
            onSyncContacts = {
                store.syncContacts { ok ->
                    onNotify(if (ok) "已请求同步联系人" else "同步失败：未连接到协议桥")
                }
            },
            onPick = { chatId ->
                showNewChat = false
                showArchived = false
                store.openChat(chatId)
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DemoControlsSheet(
    demoModeChip: String,
    onDismiss: () -> Unit,
    onSimulate: () -> Unit,
    onLeave: () -> Unit,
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.demo_controls_title),
                    style = WaType.section.copy(fontSize = 18.sp),
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                PillBadge(demoModeChip)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.device_linked_demo),
                style = WaType.bodySmall,
                color = palette.textSecondary,
            )
            Spacer(Modifier.height(16.dp))
            DemoControlRow(
                icon = Icons.Outlined.ChatBubbleOutline,
                label = stringResource(R.string.demo_incoming),
                onClick = onSimulate,
            )
            Spacer(Modifier.height(8.dp))
            DemoControlRow(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                label = stringResource(R.string.unlink),
                onClick = onLeave,
            )
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = palette.divider, thickness = 1.dp)
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.demo_auto),
                style = WaType.bodySmall.copy(fontSize = 12.sp),
                color = palette.textSecondary,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.wupp_notice),
                style = WaType.bodySmall.copy(fontSize = 12.sp),
                color = palette.textMuted,
            )
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun RealAccountSheet(
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit,
    autoCheckToken: Int = 0,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = LocalWaPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var checking by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<PreviewUpdateCheck?>(null) }
    var downloading by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(autoCheckToken) {
        if (autoCheckToken > 0 && !checking && !downloading) {
            checking = true
            result = null
            statusText = null
            result = PreviewUpdater.check(context, PreviewOtaConfig.manifestUrl(context))
            checking = false
        }
    }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Ctomall AI",
                    style = WaType.section.copy(fontSize = 18.sp),
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                PillBadge("v${BuildConfig.VERSION_NAME}")
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "真实协议桥：MIT whatsbridge_rs（whatsapp-rust）· x86_64 + arm64",
                style = WaType.bodySmall,
                color = palette.textSecondary,
            )
            Spacer(Modifier.height(16.dp))
            DemoControlRow(
                icon = Icons.Outlined.Refresh,
                label = when {
                    checking -> "正在检查更新…"
                    downloading -> "正在下载更新…"
                    else -> "检查更新"
                },
                onClick = {
                    if (!checking && !downloading) {
                        checking = true
                        result = null
                        statusText = null
                        scope.launch {
                            result = PreviewUpdater.check(context, PreviewOtaConfig.manifestUrl(context))
                            checking = false
                        }
                    }
                },
            )
            when (val r = result) {
                is PreviewUpdateCheck.Available -> {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "发现新版本 ${r.manifest.versionName}",
                        style = WaType.body.copy(fontWeight = FontWeight.Medium),
                        color = palette.textPrimary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = r.manifest.notes.take(700),
                        style = WaType.bodySmall,
                        color = palette.textSecondary,
                    )
                    Spacer(Modifier.height(8.dp))
                    DemoControlRow(
                        icon = Icons.Outlined.Download,
                        label = if (downloading) "正在下载并校验…" else "下载并安装 ${r.manifest.versionName}",
                        onClick = {
                            if (!downloading) {
                                downloading = true
                                statusText = null
                                scope.launch {
                                    val downloaded = PreviewUpdater.download(context, r.manifest)
                                    downloading = false
                                    if (!downloaded.ok) {
                                        statusText = "下载失败：${downloaded.error}"
                                    } else if (!PreviewUpdater.canInstall(context)) {
                                        PreviewUpdater.openInstallPermission(context)
                                        statusText = "请允许本应用安装未知应用；返回后再次检查更新并安装。"
                                    } else {
                                        PreviewUpdater.install(context, java.io.File(downloaded.path))
                                        statusText = "已打开系统安装器；请在安装器确认更新。"
                                    }
                                }
                            }
                        },
                    )
                }
                is PreviewUpdateCheck.Latest -> {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "已是最新版本（当前 ${BuildConfig.VERSION_NAME}）",
                        style = WaType.bodySmall,
                        color = palette.textSecondary,
                    )
                }
                is PreviewUpdateCheck.Failed -> {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "检查失败：${r.error}",
                        style = WaType.bodySmall,
                        color = palette.danger,
                    )
                }
                null -> {}
            }
            statusText?.let { message ->
                Spacer(Modifier.height(8.dp))
                Text(text = message, style = WaType.bodySmall, color = palette.textSecondary)
            }
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = palette.divider, thickness = 1.dp)
            Spacer(Modifier.height(10.dp))
            DemoControlRow(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                label = "关闭",
                onClick = onDismiss,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.wupp_notice),
                style = WaType.bodySmall.copy(fontSize = 12.sp),
                color = palette.textMuted,
            )
        }
    }
}

/** Bottom-nav "更新" page: real manual update check + download/install, plus auto-check hint. */
@Composable
private fun UpdatesPane(
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = LocalWaPalette.current
    val autoVersion by AutoUpdateScheduler.availableVersion.collectAsStateWithLifecycle()
    var checking by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<PreviewUpdateCheck?>(null) }
    var downloading by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }
    Column(
        modifier = modifier
            .background(palette.panel)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Text(
            text = "更新",
            style = WaType.pageTitle.copy(fontSize = 24.sp),
            color = palette.textPrimary,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Ctomall AI · v${BuildConfig.VERSION_NAME}（code ${BuildConfig.VERSION_CODE}）",
            style = WaType.body,
            color = palette.textPrimary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "每次启动/前台服务启动时自动检查 GitHub latest（6 小时节流），发现新版会发送通知；也可以在这里手动检查并下载安装。",
            style = WaType.bodySmall,
            color = palette.textSecondary,
        )
        if (!autoVersion.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "自动检查发现新版本 $autoVersion",
                style = WaType.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = palette.accent,
            )
        }
        Spacer(Modifier.height(14.dp))
        DemoControlRow(
            icon = Icons.Outlined.Refresh,
            label = when {
                checking -> "正在检查更新…"
                downloading -> "正在下载更新…"
                else -> "检查更新"
            },
            onClick = {
                if (!checking && !downloading) {
                    checking = true
                    result = null
                    statusText = null
                    scope.launch {
                        result = PreviewUpdater.check(context, PreviewOtaConfig.manifestUrl(context))
                        checking = false
                    }
                }
            },
        )
        when (val r = result) {
            is PreviewUpdateCheck.Available -> {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "发现新版本 ${r.manifest.versionName}",
                    style = WaType.body.copy(fontWeight = FontWeight.Medium),
                    color = palette.textPrimary,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = r.manifest.notes.take(1200),
                    style = WaType.bodySmall,
                    color = palette.textSecondary,
                )
                Spacer(Modifier.height(8.dp))
                DemoControlRow(
                    icon = Icons.Outlined.Download,
                    label = if (downloading) "正在下载并校验…" else "下载并安装 ${r.manifest.versionName}",
                    onClick = {
                        if (!downloading) {
                            downloading = true
                            statusText = null
                            scope.launch {
                                val downloaded = PreviewUpdater.download(context, r.manifest)
                                downloading = false
                                if (!downloaded.ok) {
                                    statusText = "下载失败：${downloaded.error}"
                                } else if (!PreviewUpdater.canInstall(context)) {
                                    PreviewUpdater.openInstallPermission(context)
                                    statusText = "请允许本应用安装未知应用；返回后再次检查更新并安装。"
                                } else {
                                    PreviewUpdater.install(context, java.io.File(downloaded.path))
                                    statusText = "已打开系统安装器；请在安装器确认更新。"
                                }
                            }
                        }
                    },
                )
            }
            is PreviewUpdateCheck.Latest -> {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "已是最新版本（当前 ${BuildConfig.VERSION_NAME}）",
                    style = WaType.bodySmall,
                    color = palette.textSecondary,
                )
            }
            is PreviewUpdateCheck.Failed -> {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "检查失败：${r.error}",
                    style = WaType.bodySmall,
                    color = palette.danger,
                )
            }
            null -> {}
        }
        statusText?.let { message ->
            Spacer(Modifier.height(8.dp))
            Text(text = message, style = WaType.bodySmall, color = palette.textSecondary)
        }
        Spacer(Modifier.height(18.dp))
        HorizontalDivider(color = palette.divider, thickness = 1.dp)
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.wupp_notice),
            style = WaType.bodySmall.copy(fontSize = 12.sp),
            color = palette.textMuted,
        )
    }
}

/** Bottom-nav "设置" page: bridge/version info, contact sync and privacy/update notes. */
@Composable
private fun SettingsPane(
    state: WebUiState,
    store: WebClientStore,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWaPalette.current
    Column(
        modifier = modifier
            .background(palette.panel)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Text(
            text = "设置",
            style = WaType.pageTitle.copy(fontSize = 24.sp),
            color = palette.textPrimary,
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Ctomall AI",
                style = WaType.section.copy(fontSize = 18.sp),
                color = palette.textPrimary,
                modifier = Modifier.weight(1f),
            )
            PillBadge("v${BuildConfig.VERSION_NAME}")
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "真实协议桥：MIT whatsbridge_rs（whatsapp-rust）· x86_64 + arm64",
            style = WaType.bodySmall,
            color = palette.textSecondary,
        )
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = palette.divider, thickness = 1.dp)
        Spacer(Modifier.height(14.dp))
        Text(
            text = "联系人",
            style = WaType.section.copy(fontSize = 16.sp),
            color = palette.textPrimary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "通过协议桥向手机请求同步联系人/头像；号码查询在“新建聊天”中输入。",
            style = WaType.bodySmall,
            color = palette.textSecondary,
        )
        Spacer(Modifier.height(8.dp))
        DemoControlRow(
            icon = Icons.Outlined.Refresh,
            label = if (state.contactSyncing) "正在同步联系人…" else "同步联系人",
            onClick = {
                store.syncContacts { ok ->
                    onNotify(if (ok) "已请求同步联系人" else "同步失败：未连接到协议桥")
                }
            },
        )
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = palette.divider, thickness = 1.dp)
        Spacer(Modifier.height(14.dp))
        Text(
            text = "自动更新",
            style = WaType.section.copy(fontSize = 16.sp),
            color = palette.textPrimary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "启动 / 前台服务启动时自动检查 GitHub latest，6 小时节流；发现新版本会发送通知，并在会话页顶部显示“发现新版本”横幅。手动检查与下载安装在“更新”页。",
            style = WaType.bodySmall,
            color = palette.textSecondary,
        )
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = palette.divider, thickness = 1.dp)
        Spacer(Modifier.height(14.dp))
        Text(
            text = "通知与隐私",
            style = WaType.section.copy(fontSize = 16.sp),
            color = palette.textPrimary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "后台新消息/已读通知使用锁屏脱敏文案；本地聊天缓存与服务端 ID 映射使用 Android Keystore 密钥 AES-256-GCM（CTENC1）加密。旧协议数据库/日志未加密（仅应用私有、无备份）。",
            style = WaType.bodySmall,
            color = palette.textSecondary,
        )
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = palette.divider, thickness = 1.dp)
        Spacer(Modifier.height(14.dp))
        Text(
            text = "关于",
            style = WaType.section.copy(fontSize = 16.sp),
            color = palette.textPrimary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "独立第三方客户端，非 WhatsApp 官方产品。使用非官方协议存在账号风控风险。",
            style = WaType.bodySmall,
            color = palette.textSecondary,
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun DemoControlRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val palette = LocalWaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.searchField)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(21.dp),
        )
        Spacer(Modifier.width(11.dp))
        Text(
            text = label,
            style = WaType.body.copy(fontWeight = FontWeight.Medium),
            color = palette.textPrimary,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = palette.textMuted,
            modifier = Modifier.size(20.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StartChatSheet(
    state: WebUiState,
    onDismiss: () -> Unit,
    onLookup: (String) -> Unit,
    onSyncContacts: () -> Unit,
    onPick: (String) -> Unit,
) {
    val palette = LocalWaPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var phoneInput by rememberSaveable { mutableStateOf("") }
    val contacts = remember(state.chats) {
        state.chats.filterNot { it.isArchived }.inboxOrder()
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.dialogSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.start_chat_title),
                style = WaType.section.copy(fontSize = 18.sp),
                color = palette.textPrimary,
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = stringResource(R.string.start_chat_body),
                style = WaType.bodySmall,
                color = palette.textSecondary,
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = phoneInput,
                onValueChange = { phoneInput = it },
                singleLine = true,
                label = { Text("手机号（逗号分隔，带国家码）") },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(6.dp))
            DemoControlRow(
                icon = Icons.Outlined.Search,
                label = "查询号码是否在 WhatsApp",
                onClick = { onLookup(phoneInput) },
            )
            DemoControlRow(
                icon = Icons.Outlined.Refresh,
                label = if (state.contactSyncing) "正在同步联系人…" else "同步联系人",
                onClick = onSyncContacts,
            )
            state.contactLookupError?.let { error ->
                Text(
                    text = error,
                    style = WaType.bodySmall,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
            if (state.contactLookup.isNotEmpty()) {
                Text(
                    text = "查询结果 · 点按已存在的会话可打开",
                    style = WaType.bodySmall,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
                )
                LazyColumn(modifier = Modifier.heightIn(max = 140.dp)) {
                    items(state.contactLookup, key = { it.jid }) { result ->
                        val existing = state.chats.any { it.id == result.jid }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Button) {
                                    if (existing) onPick(result.jid)
                                }
                                .padding(vertical = 5.dp, horizontal = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${result.query.ifBlank { result.jid }} · " +
                                    (if (result.isIn) "在 WhatsApp" else "未注册") +
                                    (result.businessName?.let { " · $it" } ?: "") +
                                    (if (existing) " · 点按打开" else ""),
                                style = WaType.bodySmall,
                                color = palette.textPrimary,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyColumn(modifier = Modifier.heightIn(max = 430.dp)) {
                items(contacts, key = { it.id }) { chat ->
                    StartChatRow(chat = chat, onClick = { onPick(chat.id) })
                }
            }
        }
    }
}

@Composable
private fun StartChatRow(chat: WebChat, onClick: () -> Unit) {
    val palette = LocalWaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AvatarPreviewForChat(chat, size = 43.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = chat.name,
                style = WaType.chatName,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = chat.lastText,
                style = WaType.preview,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
