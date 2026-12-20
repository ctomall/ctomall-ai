package com.ctomall.ai.compose

import android.content.Context
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// WhatsApp-like Android shell, rebuilt in Compose on top of the existing
// whatsapp-rust bridge. Palette follows the current Android WhatsApp light UI:
// green accents on tinted paper-white, mint selected pills, beige chat paper.
private val WaGreen = Color(0xFF1DAB61)
private val WaGreenDeep = Color(0xFF0B6B4F)
private val WaGreenDark = Color(0xFF075E54)
private val WaSelected = Color(0xFFD9FDD3)
private val WaSoft = Color(0xFFF0F3F1)
private val WaSurface = Color(0xFFFDFFFB)
private val WaPaper = Color(0xFFF2EFE9)
private val WaInk = Color(0xFF17231E)
private val WaMuted = Color(0xFF667781)
private val WaLine = Color(0xFFE8ECE9)
private val WaOutgoing = Color(0xFFD9FDD3)
private val WaAmber = Color(0xFFFFF3D6)
private val WaAmberInk = Color(0xFF7A5314)
private val WaBlueTick = Color(0xFF53BDEB)
private val WaDanger = Color(0xFFC0392B)

private val waAvatarPalette = listOf(
    listOf(Color(0xFF1E6B5C), Color(0xFF0E4D44)),
    listOf(Color(0xFFB77B4B), Color(0xFF8E5833)),
    listOf(Color(0xFF8B5FA2), Color(0xFF67417D)),
    listOf(Color(0xFF3F78A8), Color(0xFF2B587E)),
    listOf(Color(0xFFB85C63), Color(0xFF8F3E46)),
    listOf(Color(0xFF707F44), Color(0xFF4F5D2D))
)

private fun waAvatarBrush(jid: String): Brush {
    val colors = waAvatarPalette[Math.floorMod(jid.hashCode(), waAvatarPalette.size)]
    return Brush.linearGradient(colors)
}

private fun waInitials(name: String): String {
    val trimmed = name.trim().ifBlank { "?" }
    return if (trimmed.any { it.code > 0x2E80 }) trimmed.take(1) else {
        val words = trimmed.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.size >= 2) (words[0].take(1) + words[1].take(1)).uppercase(Locale.ROOT)
        else trimmed.take(2).uppercase(Locale.ROOT)
    }
}

/** Local "unseen since this client last opened it" ledger. No fake server unread state. */
internal object WaSeenStore {
    private const val PREFS = "wa_bridge_seen_counts"
    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun unreadCount(context: Context, chat: PreviewChat): Int {
        if (chat.count <= 0) return 0
        val p = prefs(context)
        val key = "seen:${chat.jid}"
        if (!p.contains(key)) return chat.count
        return (chat.count - p.getInt(key, 0)).coerceAtLeast(0)
    }

    fun markSeen(context: Context, jid: String, count: Int) {
        prefs(context).edit().putInt("seen:$jid", count.coerceAtLeast(0)).apply()
    }
}

private fun waListTime(ts: Long): String {
    if (ts <= 0L) return ""
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = ts }
    val sameDay = now.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
        now.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)
    val yesterday = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -1)
    }
    val isYesterday = yesterday.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
        yesterday.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)
    return when {
        sameDay -> SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ts))
        isYesterday -> "昨天"
        now.get(Calendar.YEAR) == then.get(Calendar.YEAR) ->
            SimpleDateFormat("M月d日", Locale.CHINA).format(Date(ts))
        else -> SimpleDateFormat("yyyy/M/d", Locale.CHINA).format(Date(ts))
    }
}

private fun waClock(ts: Long): String {
    if (ts <= 0L) return ""
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ts))
}

private fun waDayKey(ts: Long): String = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date(ts))

private fun waDayLabel(ts: Long): String {
    if (ts <= 0L) return ""
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = ts }
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    return when {
        now.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR) -> "今天"
        yesterday.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
            yesterday.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR) -> "昨天"
        now.get(Calendar.YEAR) == then.get(Calendar.YEAR) ->
            SimpleDateFormat("M月d日", Locale.CHINA).format(Date(ts))
        else -> SimpleDateFormat("yyyy年M月d日", Locale.CHINA).format(Date(ts))
    }
}

private sealed interface WaOverlay {
    data class Thread(val chat: PreviewChat) : WaOverlay
    data object Search : WaOverlay
    data object NewChat : WaOverlay
    data object Settings : WaOverlay
    data object BridgeSetup : WaOverlay
    data object AiReview : WaOverlay
    data object About : WaOverlay
}

@Composable
internal fun WhatsAppBridgeShell() {
    val context = LocalContext.current
    var snapshot by remember { mutableStateOf<BridgeSnapshot?>(null) }
    var loading by remember { mutableStateOf(true) }
    var refreshTick by remember { mutableStateOf(0) }
    var seenTick by remember { mutableStateOf(0) }
    var autoStartAttempted by remember { mutableStateOf(false) }
    var tab by rememberSaveable { mutableStateOf("chats") }
    var chatFilter by rememberSaveable { mutableStateOf("全部") }
    var stack by remember { mutableStateOf<List<WaOverlay>>(emptyList()) }
    val top = stack.lastOrNull()

    LaunchedEffect(refreshTick) {
        loading = true
        while (true) {
            val next = BridgeApi.loadSnapshot(context)
            snapshot = next
            loading = false
            delay(if (next.online) 2500 else 5000)
        }
    }

    // Bring the embedded bridge up on cold launch so the WhatsApp-style home
    // reaches the real local API without an extra trip through Settings.
    // If something else already serves 8788 (for example the QA Mock), leave
    // it alone; the visible state always reflects what the API actually says.
    LaunchedEffect(snapshot != null, loading, snapshot?.online) {
        if (autoStartAttempted || loading || snapshot == null) return@LaunchedEffect
        autoStartAttempted = true
        if (snapshot?.online == true) return@LaunchedEffect
        val nativeLoaded = withContext(Dispatchers.IO) {
            runCatching { com.glass.chat.WaNative.isLoaded() }.getOrDefault(false)
        }
        if (!nativeLoaded) return@LaunchedEffect
        runCatching {
            com.ctomall.ai.BridgeService.start(context)
            delay(4500)
            refreshTick += 1
        }
    }

    fun push(overlay: WaOverlay) {
        stack = stack + overlay
    }

    fun pop() {
        if (stack.isNotEmpty()) stack = stack.dropLast(1)
    }

    fun openChat(chat: PreviewChat) {
        WaSeenStore.markSeen(context, chat.jid, chat.count)
        seenTick += 1
        push(WaOverlay.Thread(chat))
    }

    BackHandler(enabled = stack.isNotEmpty() || tab != "chats") {
        if (stack.isNotEmpty()) pop()
        else tab = "chats"
    }

    when (val route = top) {
        null -> {
            Box(Modifier.fillMaxSize().background(WaSurface)) {
                when (tab) {
                    "chats" -> WaChatsHome(
                        snapshot = snapshot,
                        loading = loading,
                        filter = chatFilter,
                        onFilter = { chatFilter = it },
                        seenTick = seenTick,
                        onOpenChat = { openChat(it) },
                        onSearch = { push(WaOverlay.Search) },
                        onNewChat = { push(WaOverlay.NewChat) },
                        onSettings = { push(WaOverlay.Settings) },
                        onBridge = { push(WaOverlay.BridgeSetup) },
                        onAi = { push(WaOverlay.AiReview) },
                        onRefresh = { refreshTick += 1 }
                    )
                    "updates" -> WaUpdatesScreen(onRefresh = { refreshTick += 1 })
                    "communities" -> WaCommunitiesScreen(onOpenBridge = { push(WaOverlay.BridgeSetup) })
                    "calls" -> WaCallsScreen(onOpenBridge = { push(WaOverlay.BridgeSetup) })
                }
                WaBottomNav(
                    current = tab,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    onPick = { tab = it }
                )
            }
        }
        is WaOverlay.Thread -> {
            val live = snapshot?.chats?.firstOrNull { it.jid == route.chat.jid } ?: route.chat
            WaThreadScreen(
                chat = live,
                snapshot = snapshot,
                onBack = { pop() },
                onOpenBridge = { push(WaOverlay.BridgeSetup) },
                onSeen = {
                    WaSeenStore.markSeen(context, live.jid, live.count)
                    seenTick += 1
                }
            )
        }
        WaOverlay.Search -> WaSearchScreen(
            snapshot = snapshot,
            onBack = { pop() },
            onOpen = { openChat(it) }
        )
        WaOverlay.NewChat -> WaNewChatScreen(
            snapshot = snapshot,
            onBack = { pop() },
            onOpen = { openChat(it) },
            onBridge = { push(WaOverlay.BridgeSetup) }
        )
        WaOverlay.Settings -> WaSettingsScreen(
            snapshot = snapshot,
            loading = loading,
            onBack = { pop() },
            onBridge = { push(WaOverlay.BridgeSetup) },
            onAi = { push(WaOverlay.AiReview) },
            onAbout = { push(WaOverlay.About) },
            onRefresh = { refreshTick += 1 }
        )
        WaOverlay.BridgeSetup -> WaBridgeSetupScreen(
            snapshot = snapshot,
            onBack = { pop() },
            onRefresh = { refreshTick += 1 }
        )
        WaOverlay.AiReview -> Column(
            Modifier.fillMaxSize().background(WaSurface).statusBarsPadding().navigationBarsPadding()
        ) {
            WaSimpleTopBar(title = "AI 审阅", onBack = { pop() })
            Box(Modifier.weight(1f).fillMaxWidth()) {
                LegacyAiPreviewScreen(snapshot = snapshot, selectedChat = null, onRefresh = { refreshTick += 1 })
            }
        }
        WaOverlay.About -> Column(
            Modifier.fillMaxSize().background(WaSurface).statusBarsPadding().navigationBarsPadding()
        ) {
            WaSimpleTopBar(title = "更新与诊断", onBack = { pop() })
            Box(Modifier.weight(1f).fillMaxWidth()) {
                LegacyProfileScreen(snapshot = snapshot, loading = loading, onRefresh = { refreshTick += 1 })
            }
        }
    }
}

@Composable
private fun WaBottomNav(current: String, modifier: Modifier = Modifier, onPick: (String) -> Unit) {
    Surface(modifier = modifier.fillMaxWidth(), color = WaSurface, shadowElevation = 10.dp) {
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().height(64.dp).padding(horizontal = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WaNavItem(current, "chats", "聊天", Icons.Outlined.ChatBubbleOutline, onPick)
            WaNavItem(current, "updates", "更新", Icons.Outlined.Update, onPick)
            WaNavItem(current, "communities", "社群", Icons.Outlined.Groups, onPick)
            WaNavItem(current, "calls", "通话", Icons.Outlined.Call, onPick)
        }
    }
}

@Composable
private fun RowScope.WaNavItem(
    current: String,
    id: String,
    label: String,
    icon: ImageVector,
    onPick: (String) -> Unit
) {
    val selected = current == id
    Box(
        Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(16.dp))
            .clickable { onPick(id) },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = if (selected) WaSelected else Color.Transparent
        ) {
            Row(
                Modifier.padding(horizontal = if (selected) 12.dp else 7.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    icon,
                    contentDescription = label,
                    tint = if (selected) WaGreenDark else WaMuted,
                    modifier = Modifier.size(21.dp)
                )
                if (selected) {
                    Spacer(Modifier.width(5.dp))
                    Text(label, color = WaGreenDark, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun WaChatsHome(
    snapshot: BridgeSnapshot?,
    loading: Boolean,
    filter: String,
    onFilter: (String) -> Unit,
    seenTick: Int,
    onOpenChat: (PreviewChat) -> Unit,
    onSearch: () -> Unit,
    onNewChat: () -> Unit,
    onSettings: () -> Unit,
    onBridge: () -> Unit,
    onAi: () -> Unit,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current
    var menuOpen by remember { mutableStateOf(false) }
    val snap = snapshot
    val bridgeReachable = snap != null && (snap.online || snap.fromCache)
    val chats = if (bridgeReachable) snap!!.chats else emptyList()
    val withUnread = chats.map { it to WaSeenStore.unreadCount(context, it) }
    // seenTick is a recomposition token for the local seen ledger.
    @Suppress("UNUSED_EXPRESSION") seenTick
    val filtered = when (filter) {
        "未读" -> withUnread.filter { it.second > 0 }
        "群组" -> withUnread.filter { it.first.jid.endsWith("@g.us") }
        else -> withUnread
    }
    val showSeedHint = snap?.online == true && snap.mock != true && !snap.linked && chats.isNotEmpty()
    val showMockHint = snap?.online == true && snap.mock
    val showCacheHint = snap?.fromCache == true

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().height(58.dp).padding(start = 15.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "WhatsApp", color = WaInk, fontSize = 23.sp, fontWeight = FontWeight.Bold,
                letterSpacing = (-0.7).sp, modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onSearch, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Outlined.Search, contentDescription = "搜索", tint = WaInk, modifier = Modifier.size(23.dp))
            }
            Box {
                IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Outlined.MoreVert, contentDescription = "更多选项", tint = WaInk, modifier = Modifier.size(23.dp))
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("关联设备") },
                        leadingIcon = { Icon(Icons.Outlined.QrCode2, contentDescription = null) },
                        onClick = { menuOpen = false; onBridge() }
                    )
                    DropdownMenuItem(
                        text = { Text("AI 审阅") },
                        leadingIcon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null) },
                        onClick = { menuOpen = false; onAi() }
                    )
                    DropdownMenuItem(
                        text = { Text("设置") },
                        leadingIcon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
                        onClick = { menuOpen = false; onSettings() }
                    )
                    DropdownMenuItem(
                        text = { Text("刷新聊天") },
                        leadingIcon = { Icon(Icons.Outlined.Refresh, contentDescription = null) },
                        onClick = { menuOpen = false; onRefresh() }
                    )
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                .padding(start = 12.dp, end = 12.dp, top = 3.dp, bottom = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("全部", "未读", "群组").forEach { label ->
                val selected = label == filter
                Surface(
                    onClick = { onFilter(label) },
                    shape = RoundedCornerShape(50),
                    color = if (selected) WaSelected else WaSoft
                ) {
                    Text(
                        label,
                        color = if (selected) WaGreenDeep else WaMuted,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                    )
                }
            }
        }

        if (showCacheHint) {
            WaHintStrip(
                text = "桥暂不可用，显示本地缓存 · 同步于 ${waClock(snap?.cacheAt ?: 0L)}",
                background = WaAmber, foreground = WaAmberInk,
                actionLabel = "刷新", onAction = onRefresh
            )
        }
        if (showSeedHint || showMockHint) {
            WaHintStrip(
                text = if (showMockHint) "QA Mock · 非真实账号 · 仅测试数据" else "未关联设备 · 以下为桥内测试数据，不是真实 WhatsApp 消息",
                background = Color(0xFFE8F4EA), foreground = WaGreenDark,
                actionLabel = "关联", onAction = onBridge
            )
        }
        if (!bridgeReachable && !loading) {
            WaHintStrip(
                text = "本机桥未启动 · 启动后即可查看二维码并关联设备",
                background = WaAmber, foreground = WaAmberInk,
                actionLabel = "启动", onAction = onBridge
            )
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                loading && snap == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = WaGreen, strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
                }
                !bridgeReachable -> WaChatsEmptyState(
                    title = "还没有聊天",
                    body = if (loading) "正在检查本机桥…" else
                        "启动内嵌的 whatsapp-rust 桥并关联设备，聊天会出现在这里。不会用演示会话冒充真实消息。",
                    action = "关联设备", onAction = onBridge
                )
                filtered.isEmpty() -> WaChatsEmptyState(
                    title = if (chats.isEmpty()) "没有聊天" else "没有符合条件的聊天",
                    body = when {
                        chats.isEmpty() -> "已连接本机桥，但 /api/chats 没有返回会话。关联设备并完成同步后再看看。"
                        filter == "未读" -> "所有聊天都已查看。"
                        filter == "群组" -> "还没有群组聊天。"
                        else -> "换个筛选条件试试。"
                    },
                    action = if (chats.isEmpty()) "关联设备" else "查看全部",
                    onAction = if (chats.isEmpty()) onBridge else { { onFilter("全部") } }
                )
                else -> LazyColumn(Modifier.fillMaxSize()) {
                    items(filtered, key = { it.first.jid }) { pair ->
                        WaChatRow(chat = pair.first, unread = pair.second, onClick = { onOpenChat(pair.first) })
                    }
                    item { Spacer(Modifier.height(84.dp)) }
                }
            }
            Surface(
                onClick = onNewChat,
                shape = CircleShape,
                color = WaGreen,
                shadowElevation = 6.dp,
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 100.dp).size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.AddComment, contentDescription = "新聊天", tint = Color(0xFFF9FFFA), modifier = Modifier.size(25.dp))
                }
            }
        }
    }
}

@Composable
private fun WaChatsEmptyState(title: String, body: String, action: String, onAction: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(start = 34.dp, end = 34.dp, bottom = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(shape = CircleShape, color = WaSoft, modifier = Modifier.size(84.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = WaGreenDeep, modifier = Modifier.size(36.dp))
            }
        }
        Text(title, color = WaInk, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 18.dp))
        Text(
            body, color = WaMuted, fontSize = 14.sp, lineHeight = 21.sp,
            modifier = Modifier.padding(top = 8.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        TextButton(onClick = onAction, modifier = Modifier.padding(top = 8.dp)) {
            Text(action, color = WaGreenDeep, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun WaHintStrip(
    text: String,
    background: Color,
    foreground: Color,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Surface(color = background, modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp), shape = RoundedCornerShape(10.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text, color = foreground, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.weight(1f))
            if (actionLabel != null && onAction != null) {
                TextButton(onClick = onAction, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                    Text(actionLabel, color = foreground, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun WaChatRow(chat: PreviewChat, unread: Int, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            Modifier.fillMaxWidth().padding(start = 15.dp, end = 13.dp, top = 9.dp, bottom = 9.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                Modifier.size(52.dp).clip(CircleShape).background(waAvatarBrush(chat.jid)),
                contentAlignment = Alignment.Center
            ) {
                Text(waInitials(chat.name), color = Color(0xFFF5FBF7), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        chat.name, color = WaInk, fontSize = 16.5.sp, fontWeight = FontWeight.SemiBold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                    )
                    Text(waListTime(chat.lastAt), color = if (unread > 0) WaGreenDeep else WaMuted, fontSize = 12.sp)
                }
                Row(Modifier.padding(top = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        chat.lastText.ifBlank { "没有文本预览" },
                        color = if (unread > 0) WaInk else WaMuted,
                        fontWeight = if (unread > 0) FontWeight.Medium else FontWeight.Normal,
                        fontSize = 14.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (unread > 0) {
                        Spacer(Modifier.width(8.dp))
                        Surface(shape = CircleShape, color = WaGreen, modifier = Modifier.height(22.dp)) {
                            Box(
                                Modifier.height(22.dp).widthIn(min = 22.dp).padding(horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    if (unread > 99) "99+" else unread.toString(),
                                    color = Color(0xFFF8FFFA), fontSize = 11.5.sp, fontWeight = FontWeight.Bold,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().padding(start = 79.dp).height(1.dp).background(WaLine))
    }
}

@Composable
private fun WaUpdatesScreen(onRefresh: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        WaTopTitle("更新", actions = {
            IconButton(onClick = onRefresh, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Outlined.Refresh, contentDescription = "刷新", tint = WaInk, modifier = Modifier.size(22.dp))
            }
        })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 17.dp)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = WaSoft, modifier = Modifier.size(48.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Update, contentDescription = null, tint = WaMuted, modifier = Modifier.size(24.dp))
                    }
                }
                Column(Modifier.padding(start = 12.dp)) {
                    Text("我的状态", color = WaInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text("分享文字、照片或视频", color = WaMuted, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(WaLine))
            Text("状态", color = WaInk, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 18.dp))
            Column(
                Modifier.fillMaxWidth().padding(top = 26.dp, bottom = 100.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(shape = CircleShape, color = WaSoft, modifier = Modifier.size(74.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Update, contentDescription = null, tint = WaMuted, modifier = Modifier.size(32.dp))
                    }
                }
                Text("还没有状态更新", color = WaInk, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 14.dp))
                Text(
                    "状态、频道与媒体发布尚未由本机桥提供接口。这里不会用演示内容填充。",
                    color = WaMuted, fontSize = 13.sp, lineHeight = 20.sp,
                    modifier = Modifier.padding(top = 6.dp, start = 22.dp, end = 22.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun WaCommunitiesScreen(onOpenBridge: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        WaTopTitle("社群")
        Column(
            Modifier.fillMaxSize().padding(start = 34.dp, end = 34.dp, bottom = 90.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(shape = CircleShape, color = WaSoft, modifier = Modifier.size(84.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Groups, contentDescription = null, tint = WaGreenDeep, modifier = Modifier.size(36.dp))
                }
            }
            Text("还没有社群", color = WaInk, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp))
            Text(
                "社群会把相关群组集中在这里。当前桥接口没有暴露社群列表，先关联设备后从聊天页查看真实会话。",
                color = WaMuted, fontSize = 14.sp, lineHeight = 21.sp,
                modifier = Modifier.padding(top = 7.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            TextButton(onClick = onOpenBridge) {
                Text("查看本机桥", color = WaGreenDeep, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun WaCallsScreen(onOpenBridge: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        WaTopTitle("通话")
        Column(
            Modifier.fillMaxSize().padding(start = 34.dp, end = 34.dp, bottom = 90.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(shape = CircleShape, color = WaSoft, modifier = Modifier.size(84.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Call, contentDescription = null, tint = WaGreenDeep, modifier = Modifier.size(34.dp))
                }
            }
            Text("还没有通话记录", color = WaInk, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp))
            Text(
                "当前 whatsapp-rust 接入只返回聊天 / 消息；calls 能力没有接入，所以这里不伪造通话历史或摘要。",
                color = WaMuted, fontSize = 14.sp, lineHeight = 21.sp,
                modifier = Modifier.padding(top = 7.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            TextButton(onClick = onOpenBridge) {
                Text("查看本机桥", color = WaGreenDeep, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun WaTopTitle(title: String, actions: @Composable RowScope.() -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().height(58.dp).padding(start = 15.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = WaInk, fontSize = 23.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.7).sp, modifier = Modifier.weight(1f))
        actions()
    }
}

@Composable
private fun WaSimpleTopBar(title: String, onBack: () -> Unit, actions: @Composable RowScope.() -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().height(58.dp).padding(start = 2.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Outlined.ArrowBack, contentDescription = "返回", tint = WaInk, modifier = Modifier.size(24.dp))
        }
        Text(title, color = WaInk, fontSize = 19.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        actions()
    }
}

@Composable
private fun WaSearchScreen(snapshot: BridgeSnapshot?, onBack: () -> Unit, onOpen: (PreviewChat) -> Unit) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    val chats = if (snapshot?.online == true || snapshot?.fromCache == true) snapshot?.chats.orEmpty() else emptyList()
    val q = query.trim()
    val filtered = if (q.isEmpty()) chats else chats.filter {
        it.name.contains(q, ignoreCase = true) ||
            it.lastText.contains(q, ignoreCase = true) ||
            it.jid.contains(q, ignoreCase = true)
    }
    Column(Modifier.fillMaxSize().background(WaSurface).statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 2.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(46.dp)) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = "退出搜索", tint = WaInk, modifier = Modifier.size(24.dp))
            }
            Surface(shape = RoundedCornerShape(24.dp), color = WaSoft, modifier = Modifier.weight(1f).height(44.dp)) {
                Row(Modifier.fillMaxSize().padding(horizontal = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Search, contentDescription = null, tint = WaMuted, modifier = Modifier.size(21.dp))
                    Spacer(Modifier.width(9.dp))
                    Box(Modifier.weight(1f)) {
                        if (query.isEmpty()) Text("搜索", color = WaMuted, fontSize = 15.sp)
                        BasicTextField(
                            value = query, onValueChange = { query = it }, singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(color = WaInk, fontSize = 15.sp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(WaLine))
        if (q.isNotEmpty()) {
            Text(
                "聊天 · ${filtered.size} 个结果", color = WaMuted, fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
            )
        }
        if (q.isEmpty()) {
            Text("搜索联系人、会话摘要或 JID", color = WaMuted, fontSize = 14.sp, modifier = Modifier.padding(20.dp))
        } else if (filtered.isEmpty()) {
            Text("没有匹配的聊天", color = WaMuted, fontSize = 14.sp, modifier = Modifier.padding(20.dp))
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(filtered, key = { it.jid }) { chat ->
                    WaChatRow(
                        chat = chat,
                        unread = WaSeenStore.unreadCount(context, chat),
                        onClick = { onOpen(chat) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WaNewChatScreen(
    snapshot: BridgeSnapshot?,
    onBack: () -> Unit,
    onOpen: (PreviewChat) -> Unit,
    onBridge: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val chats = if (snapshot?.online == true || snapshot?.fromCache == true) snapshot?.chats.orEmpty() else emptyList()
    val filtered = chats.filter { it.name.contains(query.trim(), ignoreCase = true) }
    Column(Modifier.fillMaxSize().background(WaSurface).statusBarsPadding().navigationBarsPadding()) {
        WaSimpleTopBar("新聊天", onBack)
        Surface(
            shape = RoundedCornerShape(24.dp), color = WaSoft,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp).height(44.dp)
        ) {
            Row(Modifier.fillMaxSize().padding(horizontal = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Search, contentDescription = null, tint = WaMuted, modifier = Modifier.size(21.dp))
                Spacer(Modifier.width(9.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) Text("搜索姓名", color = WaMuted, fontSize = 15.sp)
                    BasicTextField(
                        value = query, onValueChange = { query = it }, singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(color = WaInk, fontSize = 15.sp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        if (chats.isEmpty()) {
            WaChatsEmptyState(
                title = "没有可选的聊天",
                body = "当前桥没有返回会话。关联设备并完成同步后，可从已有会话开始。",
                action = "关联设备", onAction = onBridge
            )
        } else {
            Text("最近聊天", color = WaGreenDeep, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 17.dp, top = 14.dp, bottom = 4.dp))
            LazyColumn(Modifier.weight(1f)) {
                items(filtered, key = { it.jid }) { chat ->
                    WaChatRow(chat = chat, unread = 0, onClick = { onOpen(chat) })
                }
                item {
                    Text(
                        "新建陌生对话需桥暴露联系人或建聊接口；当前先从已有会话选择。",
                        color = WaMuted, fontSize = 12.sp, lineHeight = 18.sp,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WaSettingsScreen(
    snapshot: BridgeSnapshot?,
    loading: Boolean,
    onBack: () -> Unit,
    onBridge: () -> Unit,
    onAi: () -> Unit,
    onAbout: () -> Unit,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current
    val linked = snapshot?.linked == true
    val online = snapshot?.online == true
    val cached = snapshot?.fromCache == true
    val statusText = when {
        linked && online -> (if (snapshot?.mock == true) "QA Mock · 已关联测试桥" else "已关联 WhatsApp")
        online && !linked -> "未关联设备 · 桥在线 (${snapshot?.status.orEmpty().ifBlank { "idle" }})"
        cached -> "桥暂不可用 · 显示本地缓存"
        loading -> "正在检查本机桥…"
        else -> "本机桥未启动"
    }
    Column(Modifier.fillMaxSize().background(WaSurface).statusBarsPadding().navigationBarsPadding()) {
        WaSimpleTopBar("设置", onBack, actions = {
            IconButton(onClick = onRefresh, modifier = Modifier.size(46.dp)) {
                Icon(Icons.Outlined.Refresh, contentDescription = "刷新桥状态", tint = WaInk, modifier = Modifier.size(22.dp))
            }
        })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            Row(Modifier.fillMaxWidth().clickable(onClick = onBridge).padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(58.dp).clip(CircleShape).background(
                        Brush.linearGradient(listOf(Color(0xFF1E6B5C), Color(0xFF0E4D44)))
                    ),
                    contentAlignment = Alignment.Center
                ) { Text("WA", color = Color(0xFFF2FAF4), fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                Column(Modifier.weight(1f).padding(start = 13.dp)) {
                    Text("WhatsApp 本机桥", color = WaInk, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(statusText, color = if (linked) WaGreenDeep else WaMuted, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
                }
                Icon(Icons.Outlined.QrCode2, contentDescription = null, tint = WaMuted, modifier = Modifier.size(22.dp))
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(WaLine))
            WaSectionLabel("桥接与设备")
            WaSettingsRow(
                Icons.Outlined.QrCode2, "关联设备",
                if (snapshot?.hasQr == true) "二维码已生成，等待扫描" else "启动内嵌 whatsapp-rust 并查看配对二维码",
                onBridge
            )
            WaSettingsRow(
                Icons.Outlined.Info, "桥状态",
                "${if (online) "在线" else if (cached) "离线缓存" else "离线"} · linked=$linked · ${snapshot?.chats?.size ?: 0} 个会话" +
                    (if (snapshot?.mock == true) " · QA Mock" else ""),
                onBridge
            )
            WaSectionLabel("商务工具")
            WaSettingsRow(
                Icons.Outlined.AutoAwesome, "AI 草稿与运行回执",
                "只起草，由你批准后才调用本机桥发送",
                onAi
            )
            WaSectionLabel("关于")
            WaSettingsRow(
                Icons.Outlined.Settings, "更新、缓存与诊断",
                "GitHub OTA、桥版本、构建与安全边界",
                onAbout
            )
            Text(
                "这是非官方的本地界面还原，仅用于自用测试与接入 WABridge。WhatsApp 是 Meta 的商标；本应用与 Meta 无关联。",
                color = WaMuted, fontSize = 11.5.sp, lineHeight = 17.sp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp)
            )
        }
    }
}

@Composable
private fun WaSectionLabel(text: String) {
    Text(
        text, color = WaGreenDeep, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 18.dp, top = 18.dp, bottom = 5.dp)
    )
}

@Composable
private fun WaSettingsRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(shape = CircleShape, color = WaSoft, modifier = Modifier.size(42.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = WaGreenDeep, modifier = Modifier.size(22.dp))
            }
        }
        Column(Modifier.weight(1f).padding(start = 13.dp)) {
            Text(title, color = WaInk, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = WaMuted, fontSize = 12.5.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@Composable
private fun WaBridgeSetupScreen(snapshot: BridgeSnapshot?, onBack: () -> Unit, onRefresh: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var qrBytes by remember { mutableStateOf<ByteArray?>(null) }
    var qrError by remember { mutableStateOf("") }
    val nativeVersion = remember { runCatching { com.glass.chat.WaNative.version() }.getOrDefault("未加载") }
    val loaded = remember { runCatching { com.glass.chat.WaNative.isLoaded() }.getOrDefault(false) }
    val online = snapshot?.online == true
    val linked = snapshot?.linked == true
    val hasQr = snapshot?.hasQr == true

    LaunchedEffect(hasQr) {
        if (!hasQr) {
            qrBytes = null
            qrError = ""
            return@LaunchedEffect
        }
        while (true) {
            val bytes = BridgeApi.loadQrPng()
            if (bytes != null) {
                qrBytes = bytes
                qrError = ""
            } else {
                qrError = "二维码读取失败（/api/qr.png）"
            }
            delay(1400)
        }
    }

    Column(
        Modifier.fillMaxSize().background(WaSurface).statusBarsPadding().navigationBarsPadding()
    ) {
        WaSimpleTopBar("关联设备", onBack, actions = {
            IconButton(onClick = onRefresh, modifier = Modifier.size(46.dp)) {
                Icon(Icons.Outlined.Refresh, contentDescription = "刷新桥状态", tint = WaInk, modifier = Modifier.size(22.dp))
            }
        })
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp)
        ) {
            Text(
                if (linked) "已关联 WhatsApp" else "关联 WhatsApp 到本机桥",
                color = WaInk, fontSize = 25.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp
            )
            Text(
                if (linked)
                    "本机 whatsapp-rust 桥返回 linked=true。聊天与发送状态以桥的 /api/session、/api/chats、/api/messages 为准。"
                else
                    "启动内嵌的 whatsapp-rust 协议桥，再用手机上的 WhatsApp → 已关联的设备 → 关联设备，扫描下面二维码。不会伪造登录状态。",
                color = WaMuted, fontSize = 14.sp, lineHeight = 21.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 14.dp)
            )
            Surface(shape = RoundedCornerShape(20.dp), color = WaSoft, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(15.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(10.dp).clip(CircleShape).background(
                                when {
                                    online && linked -> WaGreen
                                    online -> Color(0xFFE0A13A)
                                    snapshot?.fromCache == true -> Color(0xFFE0A13A)
                                    else -> WaMuted
                                }
                            )
                        )
                        Text(
                            when {
                                online && linked -> "桥在线 · linked=true"
                                online && hasQr -> "桥在线 · 等待扫码 · linked=false"
                                online -> "桥在线 · linked=false · status=${snapshot?.status.orEmpty()}"
                                snapshot?.fromCache == true -> "桥离线 · 显示本地缓存"
                                else -> "本机桥未启动"
                            },
                            color = WaInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    Text(
                        "native: $nativeVersion · lib loaded: $loaded · 127.0.0.1:8788" +
                            (if (snapshot?.mock == true) " · QA Mock" else ""),
                        color = WaMuted, fontSize = 11.5.sp, lineHeight = 16.sp,
                        modifier = Modifier.padding(top = 7.dp)
                    )
                    if (snapshot?.fromCache == true) {
                        Text(
                            "桥暂不可用：${snapshot.error ?: "连接失败"} · 缓存同步于 ${waClock(snapshot.cacheAt)}",
                            color = WaAmberInk, fontSize = 11.5.sp, lineHeight = 16.sp,
                            modifier = Modifier.padding(top = 5.dp)
                        )
                    }
                }
            }

            if (hasQr) {
                Surface(
                    shape = RoundedCornerShape(18.dp), color = Color(0xFFFDFFFB),
                    border = androidx.compose.foundation.BorderStroke(1.dp, WaLine),
                    modifier = Modifier.fillMaxWidth().padding(top = 14.dp)
                ) {
                    Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("用手机 WhatsApp 扫描二维码", color = WaInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        val bitmap = remember(qrBytes) {
                            qrBytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
                        }
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "WhatsApp 配对二维码",
                                modifier = Modifier.fillMaxWidth().aspectRatio(1f).padding(top = 10.dp)
                            )
                        } else {
                            Column(
                                Modifier.fillMaxWidth().aspectRatio(1f).padding(top = 10.dp),
                                verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Outlined.QrCode2, contentDescription = null, tint = WaMuted, modifier = Modifier.size(52.dp))
                                Text(qrError.ifBlank { "正在读取二维码…" }, color = WaMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                            }
                        }
                        Text("二维码会自动轮换；扫描前 linked 仍为 false。", color = WaMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }

            if (message.isNotBlank()) {
                Text(message, color = if (message.contains("失败")) WaDanger else WaGreenDeep, fontSize = 12.5.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 12.dp))
            }
            Button(
                onClick = {
                    if (!online) {
                        busy = true
                        message = "正在请求启动本机桥…"
                        try {
                            com.ctomall.ai.BridgeService.start(context)
                            scope.launch {
                                delay(4500)
                                onRefresh()
                                message = "已请求启动并刷新。若桥进入 qr 状态，这里会出现配对二维码。"
                                busy = false
                            }
                        } catch (error: Exception) {
                            message = "启动失败：${error.message ?: error.javaClass.simpleName}"
                            busy = false
                        }
                    } else {
                        message = "正在刷新桥状态…"
                        onRefresh()
                    }
                },
                enabled = !busy,
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WaGreen, contentColor = Color(0xFFF8FFFA)),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 13.dp),
                modifier = Modifier.padding(top = 14.dp)
            ) {
                Text(
                    when {
                        busy -> "启动中…"
                        !online -> "启动本机桥"
                        hasQr -> "刷新二维码"
                        linked -> "刷新桥状态"
                        else -> "刷新状态"
                    },
                    fontSize = 14.sp, fontWeight = FontWeight.SemiBold
                )
            }
            if (!loaded) {
                Text(
                    "glassbridge .so 未加载，无法启动本机桥。",
                    color = WaDanger, fontSize = 12.5.sp, modifier = Modifier.padding(top = 10.dp)
                )
            }
            Text(
                "桥接约束：QR / 会话 / 发送都来自 whatsapp-rust 0.9.0（glassbridge 0.2.0）。未扫码时 linked=false，页面中的 seed 会话是桥内回放，不是真实 WhatsApp 消息。",
                color = WaMuted, fontSize = 11.5.sp, lineHeight = 17.sp,
                modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
            )
        }
    }
}

private data class WaDisplayMessage(
    val id: String,
    val fromMe: Boolean,
    val text: String,
    val ts: Long,
    val status: String,
    val outboxItem: PreviewOutboxItem? = null
)

private fun Modifier.waChatPattern(): Modifier = drawBehind {
    drawRect(WaPaper)
    val tile = 176.dp.toPx()
    val ink = Color(0x1652645A)
    val width = 1.35.dp.toPx()
    val stroke = Stroke(width = width, cap = StrokeCap.Round)
    val cols = (size.width / tile).toInt() + 1
    val rows = (size.height / tile).toInt() + 1
    for (row in 0 until rows) {
        for (col in 0 until cols) {
            val ox = col * tile
            val oy = row * tile
            fun pt(x: Float, y: Float) = Offset(ox + x.dp.toPx(), oy + y.dp.toPx())
            // A small plus and ring doodle.
            drawLine(ink, pt(22f, 30f), pt(32f, 30f), width, StrokeCap.Round)
            drawLine(ink, pt(27f, 25f), pt(27f, 35f), width, StrokeCap.Round)
            drawCircle(ink, 6.dp.toPx(), pt(72f, 24f), style = stroke)
            // Wave (two soft arcs).
            val wave = Path().apply {
                val s = pt(108f, 27f); moveTo(s.x, s.y)
                val c1 = pt(114f, 18f); val c2 = pt(118f, 36f); val e = pt(124f, 27f)
                cubicTo(c1.x, c1.y, c2.x, c2.y, e.x, e.y)
                val d1 = pt(130f, 18f); val d2 = pt(134f, 36f); val f = pt(140f, 27f)
                cubicTo(d1.x, d1.y, d2.x, d2.y, f.x, f.y)
            }
            drawPath(wave, ink, style = stroke)
            // Tiny outlined chat bubble.
            val bubble = Path().apply {
                val a = pt(140f, 74f); moveTo(a.x, a.y)
                lineTo(pt(164f, 74f).x, pt(164f, 74f).y)
                lineTo(pt(164f, 88f).x, pt(164f, 88f).y)
                lineTo(pt(153f, 88f).x, pt(153f, 88f).y)
                lineTo(pt(148f, 93f).x, pt(148f, 93f).y)
                lineTo(pt(148f, 88f).x, pt(148f, 88f).y)
                lineTo(pt(140f, 88f).x, pt(140f, 88f).y)
                close()
            }
            drawPath(bubble, ink, style = stroke)
            // Small arch, dots and a chevron in the second half of the tile.
            val arch = Path().apply {
                val a = pt(30f, 84f); moveTo(a.x, a.y)
                val c1 = pt(30f, 73f); val c2 = pt(45f, 73f); val e = pt(45f, 84f)
                cubicTo(c1.x, c1.y, c2.x, c2.y, e.x, e.y)
            }
            drawPath(arch, ink, style = stroke)
            drawCircle(ink, 3.dp.toPx(), pt(88f, 78f), style = stroke)
            drawLine(ink, pt(102f, 72f), pt(110f, 78f), width, StrokeCap.Round)
            drawLine(ink, pt(102f, 84f), pt(110f, 78f), width, StrokeCap.Round)
            // Lower row.
            drawCircle(ink, 5.dp.toPx(), pt(24f, 137f), style = stroke)
            val wave2 = Path().apply {
                val s = pt(58f, 138f); moveTo(s.x, s.y)
                val c1 = pt(68f, 127f); val c2 = pt(78f, 150f); val e = pt(89f, 137f)
                cubicTo(c1.x, c1.y, c2.x, c2.y, e.x, e.y)
            }
            drawPath(wave2, ink, style = stroke)
            drawLine(ink, pt(122f, 130f), pt(132f, 130f), width, StrokeCap.Round)
            drawLine(ink, pt(122f, 137f), pt(132f, 137f), width, StrokeCap.Round)
            drawLine(ink, pt(122f, 144f), pt(130f, 144f), width, StrokeCap.Round)
        }
    }
}

@Composable
private fun WaThreadScreen(
    chat: PreviewChat,
    snapshot: BridgeSnapshot?,
    onBack: () -> Unit,
    onOpenBridge: () -> Unit,
    onSeen: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var messages by remember(chat.jid) { mutableStateOf<List<PreviewMessage>?>(null) }
    var error by remember(chat.jid) { mutableStateOf<String?>(null) }
    var reload by remember(chat.jid) { mutableStateOf(0) }
    var fromCache by remember(chat.jid) { mutableStateOf(false) }
    var cacheAt by remember(chat.jid) { mutableStateOf(0L) }
    var draft by remember(chat.jid) { mutableStateOf("") }
    var sending by remember(chat.jid) { mutableStateOf(false) }
    var notice by remember(chat.jid) { mutableStateOf("") }
    var outbox by remember(chat.jid) { mutableStateOf(OutboxStore.forChat(context, chat.jid)) }
    var pendingDialog by remember(chat.jid) { mutableStateOf<PreviewOutboxItem?>(null) }
    var callNotice by remember { mutableStateOf(false) }
    val threadListState = rememberLazyListState()
    val online = snapshot?.online == true
    val linked = snapshot?.linked == true
    val mock = snapshot?.mock == true
    val autoFlush = online && linked

    LaunchedEffect(chat.count) {
        if (chat.count > 0) onSeen()
    }
    LaunchedEffect(notice) {
        if (notice.isNotBlank()) {
            delay(6000)
            notice = ""
        }
    }

    LaunchedEffect(chat.jid, reload) {
        if (reload > 0) {
            messages = messages
            error = null
        }
        while (true) {
            try {
                val loaded = BridgeApi.loadMessages(context, chat.jid)
                messages = loaded.messages
                fromCache = loaded.fromCache
                cacheAt = loaded.cacheAt
                error = null
                if (OutboxStore.reconcile(context, chat.jid, loaded.messages)) {
                    outbox = OutboxStore.forChat(context, chat.jid)
                }
            } catch (t: Throwable) {
                if (messages == null) error = t.message ?: t.javaClass.simpleName
            }
            delay(2000)
        }
    }

    fun refreshOutbox() {
        outbox = OutboxStore.forChat(context, chat.jid)
    }

    fun sendDraft() {
        val text = draft.trim()
        if (text.isEmpty() || sending) return
        sending = true
        notice = ""
        scope.launch {
            val result = BridgeApi.sendMessage(chat.jid, text)
            if (result.ok) {
                if (draft.trim() == text) draft = ""
                OutboxStore.trackSent(context, chat.jid, text)
                refreshOutbox()
                notice = "已交给本机桥发送。等待 /api/messages 回写；回执以桥为准。"
                reload += 1
            } else {
                if (draft.trim() == text) draft = ""
                OutboxStore.add(context, chat.jid, text, result.error)
                refreshOutbox()
                notice = "发送失败，已加入待发队列（尚未发送）：${result.error}"
            }
            sending = false
        }
    }

    fun retryOutbox(item: PreviewOutboxItem) {
        if (sending) return
        sending = true
        pendingDialog = null
        notice = ""
        scope.launch {
            val result = BridgeApi.sendMessage(item.jid, item.body)
            if (result.ok) {
                OutboxStore.markSent(context, item.id)
                notice = "待发已重试并交给本机桥。等待 /api/messages 回写。"
                reload += 1
            } else {
                OutboxStore.markFailure(context, item.id, result.error)
                notice = "重试失败，仍在待发队列（未发送）：${result.error}"
            }
            refreshOutbox()
            sending = false
        }
    }

    LaunchedEffect(autoFlush, outbox) {
        if (!autoFlush) return@LaunchedEffect
        while (true) {
            val now = System.currentTimeMillis()
            val all = OutboxStore.forChat(context, chat.jid)
            val queued = all.filter { it.state == "queued" }
            val due = queued.filter { it.attempts < 5 && (it.nextRetryAt == 0L || it.nextRetryAt <= now) }
            if (due.isEmpty()) {
                val future = queued.filter { it.attempts < 5 && it.nextRetryAt > now }
                    .minOfOrNull { it.nextRetryAt } ?: break
                delay((future - now).coerceAtLeast(250L).coerceAtMost(30_000L))
                continue
            }
            for (item in due) {
                while (sending) delay(200)
                sending = true
                val result = BridgeApi.sendMessage(item.jid, item.body)
                if (result.ok) {
                    OutboxStore.markSent(context, item.id)
                    notice = "自动重试成功并交给本机桥。等待 /api/messages 回写。"
                    reload += 1
                } else {
                    OutboxStore.markFailure(context, item.id, result.error)
                    notice = "自动重试失败，仍在待发队列（未发送）：${result.error}"
                }
                refreshOutbox()
                sending = false
            }
        }
    }

    Column(
        Modifier.fillMaxSize().background(WaSurface).statusBarsPadding().navigationBarsPadding().imePadding()
    ) {
        Row(
            Modifier.fillMaxWidth().height(58.dp).padding(start = 2.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(46.dp)) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = "返回聊天列表", tint = WaInk, modifier = Modifier.size(24.dp))
            }
            Box(
                Modifier.size(38.dp).clip(CircleShape).background(waAvatarBrush(chat.jid)),
                contentAlignment = Alignment.Center
            ) {
                Text(waInitials(chat.name), color = Color(0xFFF5FBF7), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            Column(Modifier.weight(1f).padding(start = 9.dp)) {
                Text(
                    chat.name, color = WaInk, fontSize = 16.5.sp, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    when {
                        mock -> "QA Mock · 非真实账号"
                        online && linked -> if (chat.jid.endsWith("@g.us")) "群组 · 已关联设备" else "已关联设备"
                        online -> if (chat.jid.endsWith("@g.us")) "群组 · 未登录 · 桥内数据" else "未登录 · 桥内数据"
                        fromCache -> "本地缓存"
                        else -> "桥离线"
                    },
                    color = WaMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = { callNotice = true }, modifier = Modifier.size(46.dp)) {
                Icon(Icons.Outlined.Videocam, contentDescription = "视频通话", tint = WaInk, modifier = Modifier.size(23.dp))
            }
            IconButton(onClick = { callNotice = true }, modifier = Modifier.size(46.dp)) {
                Icon(Icons.Outlined.Call, contentDescription = "语音通话", tint = WaInk, modifier = Modifier.size(21.dp))
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(WaLine))
        if (fromCache) {
            WaHintStrip(
                text = "桥暂不可用，显示本地缓存 · 同步于 ${waClock(cacheAt)}",
                background = WaAmber, foreground = WaAmberInk,
                actionLabel = "重试", onAction = { reload += 1 }
            )
        }
        if (online && !linked && !mock) {
            WaHintStrip(
                text = "未关联设备 · 当前为桥内测试数据，不是真实 WhatsApp 消息",
                background = Color(0xFFE8F4EA), foreground = WaGreenDark,
                actionLabel = "关联", onAction = onOpenBridge
            )
        }
        if (mock) {
            WaHintStrip(
                text = "QA Mock · 非真实账号 · 仅验证发送与回执状态机",
                background = WaAmber, foreground = WaAmberInk
            )
        }

        Box(Modifier.weight(1f).fillMaxWidth().waChatPattern()) {
            when {
                messages == null && error == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = WaGreen, strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
                }
                error != null && messages == null -> Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = WaDanger, modifier = Modifier.size(34.dp))
                    Text("无法读取消息", color = WaInk, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp))
                    Text(
                        "本机桥不可用或 /api/messages 失败：${error ?: "未知错误"}",
                        color = WaMuted, fontSize = 13.sp, lineHeight = 19.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    TextButton(onClick = { reload += 1 }) { Text("重试", color = WaGreenDeep) }
                }
                else -> {
                    val list = messages.orEmpty()
                    val receipts = outbox.filter { it.state != "queued" }
                    val queued = outbox.filter { it.state == "queued" }
                    val orphanReceipts = receipts.filter { item ->
                        list.none { m -> m.fromMe && m.text == item.body && m.ts >= item.createdAt - 2000L }
                    }
                    val display = buildList {
                        list.forEach { add(WaDisplayMessage(it.id.ifBlank { "${it.ts}-${it.text}" }, it.fromMe, it.text, it.ts, it.status)) }
                        orphanReceipts.forEach { item ->
                            add(WaDisplayMessage("outbox-${item.id}", true, item.body, item.createdAt, item.state, item))
                        }
                        queued.forEach { item ->
                            add(WaDisplayMessage("queued-${item.id}", true, item.body, item.createdAt, "queued", item))
                        }
                    }.sortedBy { it.ts }
                    val separatorCount = display.indices.count { i ->
                        i == 0 || waDayKey(display[i - 1].ts) != waDayKey(display[i].ts)
                    }
                    LaunchedEffect(chat.jid, display.size) {
                        if (display.isNotEmpty()) {
                            delay(90)
                            threadListState.scrollToItem((display.size + separatorCount - 1).coerceAtLeast(0))
                        }
                    }
                    if (display.isEmpty()) {
                        Column(
                            Modifier.fillMaxSize().padding(24.dp),
                            verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFFF7F3EC)) {
                                Column(Modifier.padding(horizontal = 24.dp, vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = WaMuted, modifier = Modifier.size(24.dp))
                                    Text("还没有消息", color = WaInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                                    Text(
                                        "发送第一条消息；消息与回执以本机桥返回为准。",
                                        color = WaMuted, fontSize = 12.5.sp, lineHeight = 18.sp,
                                        modifier = Modifier.padding(top = 5.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            Modifier.fillMaxSize(),
                            state = threadListState,
                            contentPadding = PaddingValues(start = 11.dp, end = 11.dp, top = 10.dp, bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            display.forEachIndexed { index, message ->
                                val prev = display.getOrNull(index - 1)
                                if (prev == null || waDayKey(prev.ts) != waDayKey(message.ts)) {
                                    item(key = "day-${waDayKey(message.ts)}-$index") {
                                        Box(Modifier.fillMaxWidth().padding(vertical = 7.dp), contentAlignment = Alignment.Center) {
                                            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFF8F4EC), shadowElevation = 1.dp) {
                                                Text(
                                                    waDayLabel(message.ts), color = WaMuted, fontSize = 11.5.sp,
                                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                item(key = message.id) {
                                    if (message.status == "queued" && message.outboxItem != null) {
                                        WaQueuedBubble(message, onClick = { pendingDialog = message.outboxItem })
                                    } else {
                                        WaMessageBubble(message)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (notice.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(12.dp), color = WaAmber,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Row(Modifier.padding(start = 12.dp, end = 4.dp, top = 3.dp, bottom = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(notice, color = WaAmberInk, fontSize = 11.5.sp, lineHeight = 16.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = { notice = "" }, contentPadding = PaddingValues(horizontal = 8.dp)) {
                        Text("好", color = WaAmberInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Surface(color = WaSurface, shadowElevation = 5.dp) {
            Row(
                Modifier.fillMaxWidth().padding(start = 4.dp, end = 8.dp, top = 6.dp, bottom = 7.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                IconButton(onClick = { draft += "🙂" }, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.Outlined.EmojiEmotions, contentDescription = "插入表情", tint = WaMuted, modifier = Modifier.size(24.dp))
                }
                Surface(
                    shape = RoundedCornerShape(26.dp), color = WaSoft,
                    modifier = Modifier.weight(1f).heightIn(min = 46.dp, max = 132.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.weight(1f).padding(vertical = 10.dp)) {
                            if (draft.isEmpty()) Text("输入消息", color = WaMuted, fontSize = 15.sp)
                            BasicTextField(
                                value = draft,
                                onValueChange = { draft = it },
                                textStyle = androidx.compose.ui.text.TextStyle(color = WaInk, fontSize = 15.sp, lineHeight = 20.sp),
                                maxLines = 5,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        IconButton(onClick = { notice = "附件 / 相机尚未接入桥的媒体发送接口" }, modifier = Modifier.size(42.dp)) {
                            Icon(Icons.Outlined.AttachFile, contentDescription = "附件", tint = WaMuted, modifier = Modifier.size(22.dp))
                        }
                        IconButton(onClick = { notice = "相机 / 照片发送尚未接入桥的媒体接口" }, modifier = Modifier.size(42.dp)) {
                            Icon(Icons.Outlined.PhotoCamera, contentDescription = "相机", tint = WaMuted, modifier = Modifier.size(22.dp))
                        }
                    }
                }
                Spacer(Modifier.width(6.dp))
                Surface(
                    onClick = {
                        if (draft.isNotBlank()) sendDraft()
                        else notice = "语音消息尚未接入本机桥；可以先输入文字发送。"
                    },
                    shape = CircleShape,
                    color = WaGreen,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (sending) {
                            CircularProgressIndicator(color = Color(0xFFF8FFFA), strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        } else {
                            Icon(
                                if (draft.isNotBlank()) Icons.Outlined.Send else Icons.Outlined.Mic,
                                contentDescription = if (draft.isNotBlank()) "发送消息" else "语音消息",
                                tint = Color(0xFFF8FFFA), modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDialog?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDialog = null },
            containerColor = WaSurface,
            title = { Text("待发送消息", color = WaInk, fontSize = 18.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                Column {
                    Text(item.body, color = WaInk, fontSize = 14.sp, lineHeight = 20.sp)
                    Text(
                        "尚未发送。尝试 ${item.attempts} 次 · ${item.lastError}" +
                            if (item.nextRetryAt > System.currentTimeMillis()) " · 下次自动重试 ${waClock(item.nextRetryAt)}" else "",
                        color = WaAmberInk, fontSize = 12.sp, lineHeight = 18.sp,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { retryOutbox(item) }, enabled = !sending) {
                    Text("立即重试", color = WaGreenDeep, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        OutboxStore.remove(context, item.id)
                        pendingDialog = null
                        refreshOutbox()
                        notice = "已从待发队列移除（未发送）。"
                    }) { Text("移除", color = WaDanger) }
                    TextButton(onClick = { pendingDialog = null }) { Text("关闭", color = WaMuted) }
                }
            }
        )
    }

    if (callNotice) {
        AlertDialog(
            onDismissRequest = { callNotice = false },
            containerColor = WaSurface,
            title = { Text("通话尚未接入", color = WaInk, fontSize = 18.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                Text(
                    "当前 whatsapp-rust 接入只覆盖会话、消息、发送与回执。语音 / 视频通话的 calls 能力没有接入，本页不会伪造呼叫。",
                    color = WaMuted, fontSize = 14.sp, lineHeight = 21.sp
                )
            },
            confirmButton = { TextButton(onClick = { callNotice = false }) { Text("知道了", color = WaGreenDeep) } }
        )
    }
}

@Composable
private fun WaMessageBubble(message: WaDisplayMessage) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromMe) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = if (message.fromMe) 16.dp else 5.dp,
                topEnd = if (message.fromMe) 5.dp else 16.dp,
                bottomStart = 16.dp,
                bottomEnd = if (message.fromMe) 5.dp else 16.dp
            ),
            color = if (message.fromMe) WaOutgoing else Color(0xFFFDFEFC),
            shadowElevation = 1.dp,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Column(Modifier.padding(start = 11.dp, end = 9.dp, top = 7.dp, bottom = 5.dp)) {
                Text(message.text, color = WaInk, fontSize = 15.sp, lineHeight = 20.sp)
                Row(
                    Modifier.align(Alignment.End).padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(waClock(message.ts), color = WaMuted, fontSize = 10.5.sp)
                    if (message.fromMe) {
                        Spacer(Modifier.width(4.dp))
                        WaTicks(message.status)
                    }
                }
            }
        }
    }
}

@Composable
private fun WaTicks(status: String) {
    when (status.lowercase(Locale.ROOT)) {
        "read" -> Icon(Icons.Outlined.DoneAll, contentDescription = "已读", tint = WaBlueTick, modifier = Modifier.size(17.dp))
        "delivered" -> Icon(Icons.Outlined.DoneAll, contentDescription = "已送达", tint = WaMuted, modifier = Modifier.size(17.dp))
        else -> Icon(Icons.Outlined.Check, contentDescription = "已交给桥", tint = WaMuted, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun WaQueuedBubble(message: WaDisplayMessage, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 5.dp, bottomStart = 16.dp, bottomEnd = 5.dp),
            color = WaAmber,
            shadowElevation = 1.dp,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Column(Modifier.padding(start = 11.dp, end = 9.dp, top = 7.dp, bottom = 6.dp)) {
                Text(message.text, color = WaInk, fontSize = 15.sp, lineHeight = 20.sp)
                Row(
                    Modifier.align(Alignment.End).padding(top = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = WaAmberInk, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("等待发送 · 点击重试或移除", color = WaAmberInk, fontSize = 10.5.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.width(4.dp))
                    Text(waClock(message.ts), color = WaAmberInk, fontSize = 10.5.sp)
                }
            }
        }
    }
}
