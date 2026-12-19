package com.ctomall.ai.compose

import android.content.Context
import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val CtomallGreen = Color(0xFF007D63)
private val CtomallDeep = Color(0xFF0B4937)
private val CtomallInk = Color(0xFF11261E)
private val CtomallInk2 = Color(0xFF4A6358)
private val CtomallInk3 = Color(0xFF6C8077)
private val CtomallBg = Color(0xFFF3F7F0)
private val CtomallMint = Color(0xFFD8F0E3)
private val CtomallLine = Color(0xFFD8E3D7)
private val CtomallAmber = Color(0xFFFFF0D8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        runCatching { LegacyUpgradeImport.runIfNeeded(applicationContext) }
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = CtomallGreen,
                    onPrimary = Color.White,
                    primaryContainer = CtomallMint,
                    onPrimaryContainer = CtomallDeep,
                    secondary = CtomallGreen,
                    onSecondary = Color.White,
                    secondaryContainer = CtomallMint,
                    onSecondaryContainer = CtomallDeep,
                    background = CtomallBg,
                    onBackground = CtomallInk,
                    surface = Color.White,
                    onSurface = CtomallInk,
                    surfaceVariant = Color(0xFFEAF2EC),
                    onSurfaceVariant = CtomallInk2,
                    outline = CtomallLine
                )
            ) {
                CtomallComposePreview()
            }
        }
    }
}

data class PreviewChat(
    val jid: String,
    val name: String,
    val lastText: String,
    val lastAt: Long,
    val count: Int
)

data class PreviewMessage(
    val id: String,
    val fromMe: Boolean,
    val text: String,
    val ts: Long,
    val status: String
)

data class BridgeSnapshot(
    val online: Boolean,
    val status: String,
    val linked: Boolean,
    val mock: Boolean,
    val chats: List<PreviewChat>,
    val error: String?,
    val fromCache: Boolean = false,
    val cacheAt: Long = 0L,
    val hasQr: Boolean = false
)

data class SendResult(val ok: Boolean, val error: String)
data class MessageLoad(val messages: List<PreviewMessage>, val fromCache: Boolean, val cacheAt: Long)

private val demoChats = listOf(
    PreviewChat("demo:azhe", "阿哲", "行，我提前半小时到", 0L, 4),
    PreviewChat("demo:mama", "妈妈", "别买太多，冰箱放不下", 0L, 1),
    PreviewChat("demo:design", "设计组", "收到，我把稿子再顺一遍", 0L, 1)
)

private object BridgeApi {
    private fun getJson(path: String): JSONObject {
        val connection = URL("http://127.0.0.1:8788$path").openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 1500
        connection.readTimeout = 3500
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw IllegalStateException("HTTP $code")
            val text = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            return JSONObject(text)
        } finally {
            connection.disconnect()
        }
    }

    private fun parseChat(o: JSONObject): PreviewChat {
        val jid = o.optString("jid", "")
        val name = o.optString("name", "").ifBlank { jid }
        return PreviewChat(
            jid = jid,
            name = name,
            lastText = o.optString("lastText", ""),
            lastAt = o.optLong("lastAt", 0L),
            count = o.optInt("count", 0)
        )
    }

    suspend fun loadSnapshot(context: Context): BridgeSnapshot = withContext(Dispatchers.IO) {
        try {
            val se = getJson("/api/session").optJSONObject("session")
            val array = getJson("/api/chats").optJSONArray("chats") ?: JSONArray()
            val chats = (0 until array.length()).mapNotNull { i ->
                array.optJSONObject(i)?.let { parseChat(it) }
            }
            val linked = se?.optBoolean("linked", false) ?: false
            val mock = se?.optBoolean("mock", false) ?: false
            val nativeHasQr = runCatching {
                JSONObject(com.glass.chat.WaNative.status()).optBoolean("hasQr", false)
            }.getOrDefault(false)
            val hasQr = (se?.optBoolean("hasQr", false) ?: false) || nativeHasQr
            PreviewCache.saveChats(context, chats, mock, linked, System.currentTimeMillis())
            BridgeSnapshot(
                online = true,
                status = se?.optString("status", "") ?: "",
                linked = linked,
                mock = mock,
                chats = chats,
                error = null,
                hasQr = hasQr
            )
        } catch (error: Throwable) {
            val cached = PreviewCache.loadChats(context)
            if (cached != null) {
                BridgeSnapshot(
                    online = false,
                    status = "",
                    linked = cached.linked,
                    mock = cached.mock,
                    chats = cached.chats,
                    error = error.message ?: error.javaClass.simpleName,
                    fromCache = true,
                    cacheAt = cached.at
                )
            } else {
                BridgeSnapshot(false, "", false, false, emptyList(), error.message ?: error.javaClass.simpleName)
            }
        }
    }

    suspend fun loadMessages(context: Context, jid: String): MessageLoad = withContext(Dispatchers.IO) {
        try {
            val encoded = URLEncoder.encode(jid, "UTF-8")
            val array = getJson("/api/messages?chat=$encoded").optJSONArray("messages") ?: JSONArray()
            val list = (0 until array.length()).mapNotNull { i ->
                val m = array.optJSONObject(i) ?: return@mapNotNull null
                PreviewMessage(
                    id = m.optString("id", ""),
                    fromMe = m.optBoolean("fromMe", false),
                    text = m.optString("text", ""),
                    ts = m.optLong("ts", 0L),
                    status = m.optString("status", "")
                )
            }
            PreviewCache.saveMessages(context, jid, list, System.currentTimeMillis())
            MessageLoad(list, false, 0L)
        } catch (error: Throwable) {
            val cached = PreviewCache.loadMessages(context, jid)
            if (cached != null) MessageLoad(cached.first, true, cached.second) else throw error
        }
    }

    suspend fun loadQrPng(): ByteArray? = withContext(Dispatchers.IO) {
        try {
            val connection = URL("http://127.0.0.1:8788/api/qr.png").openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 1500
            connection.readTimeout = 3500
            try {
                if (connection.responseCode !in 200..299) return@withContext null
                val bytes = connection.inputStream.use { it.readBytes() }
                if (bytes.isEmpty()) null else bytes
            } finally {
                connection.disconnect()
            }
        } catch (error: Throwable) {
            null
        }
    }

    suspend fun sendMessage(jid: String, text: String): SendResult = withContext(Dispatchers.IO) {
        val connection = URL("http://127.0.0.1:8788/api/send").openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.connectTimeout = 1500
        connection.readTimeout = 5000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
        try {
            val body = JSONObject().put("to", jid).put("text", text).toString().toByteArray(Charsets.UTF_8)
            connection.outputStream.use { it.write(body) }
            val code = connection.responseCode
            val stream = if (code >= 400) connection.errorStream else connection.inputStream
            val response = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            if (code in 200..299) {
                val parsed = runCatching { JSONObject(response) }.getOrNull()
                if (parsed?.optBoolean("ok", false) == true) SendResult(true, "")
                else SendResult(false, if (response.isBlank()) "HTTP $code" else "HTTP $code: $response")
            } else {
                SendResult(false, if (response.isBlank()) "HTTP $code" else "HTTP $code: $response")
            }
        } catch (error: Throwable) {
            SendResult(false, error.message ?: error.javaClass.simpleName)
        } finally {
            connection.disconnect()
        }
    }
}

private fun clock(ts: Long): String {
    if (ts <= 0L) return ""
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ts))
}

@Composable
private fun CtomallComposePreview() {
    val context = LocalContext.current
    var tab by remember { mutableStateOf("chats") }
    var selectedChat by remember { mutableStateOf<PreviewChat?>(null) }
    var snapshot by remember { mutableStateOf<BridgeSnapshot?>(null) }
    var loading by remember { mutableStateOf(true) }
    var refreshKey by remember { mutableStateOf(0) }

    LaunchedEffect(refreshKey) {
        loading = true
        snapshot = BridgeApi.loadSnapshot(context)
        loading = false
    }

    LaunchedEffect(tab, snapshot?.online == true) {
        if (tab != "me" || snapshot?.online != true) return@LaunchedEffect
        while (true) {
            delay(1600)
            val latest = BridgeApi.loadSnapshot(context)
            snapshot = latest
            if (!latest.online) break
        }
    }

    Scaffold(
        containerColor = CtomallBg,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = tab == "chats",
                    onClick = { tab = "chats" },
                    icon = { Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null) },
                    label = { Text("消息") }
                )
                NavigationBarItem(
                    selected = tab == "ai",
                    onClick = { tab = "ai" },
                    icon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null) },
                    label = { Text("AI 审阅") }
                )
                NavigationBarItem(
                    selected = tab == "me",
                    onClick = { tab = "me"; selectedChat = null },
                    icon = { Icon(Icons.Outlined.PersonOutline, contentDescription = null) },
                    label = { Text("我的") }
                )
            }
        }
    ) { inner ->
        Box(Modifier.fillMaxSize().padding(inner)) {
            when (tab) {
                "chats" -> {
                    val chat = selectedChat
                    if (chat == null) {
                        ChatListScreen(
                            snapshot = snapshot,
                            loading = loading,
                            onRefresh = { refreshKey += 1 },
                            onOpen = { selectedChat = it }
                        )
                    } else {
                        ChatThreadScreen(
                            chat = chat,
                            onBack = { selectedChat = null },
                            autoFlush = snapshot?.online == true && snapshot?.linked == true
                        )
                    }
                }
                "ai" -> AiPreviewScreen(
                    snapshot = snapshot,
                    selectedChat = selectedChat,
                    onRefresh = { refreshKey += 1 }
                )
                else -> ProfileScreen(snapshot = snapshot, loading = loading, onRefresh = { refreshKey += 1 })
            }
        }
    }
}

@Composable
private fun Pill(text: String, background: Color, foreground: Color) {
    Surface(shape = RoundedCornerShape(50), color = background) {
        Text(
            text,
            Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            color = foreground,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ChatListScreen(
    snapshot: BridgeSnapshot?,
    loading: Boolean,
    onRefresh: () -> Unit,
    onOpen: (PreviewChat) -> Unit
) {
    val snap = snapshot
    val online = snap?.online == true
    val cached = snap?.fromCache == true
    val bridgeConnected = snap != null && (online || cached)
    val usingBridge = bridgeConnected && snap!!.chats.isNotEmpty()
    val chats = if (bridgeConnected) snap!!.chats else demoChats
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(Modifier.weight(1f)) {
                Text("Ctomall AI", color = CtomallGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("消息", color = CtomallInk, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            }
            Pill("Compose · 原生界面", CtomallMint, CtomallDeep)
        }
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { BridgeCard(snapshot, loading, onRefresh) }
            item {
                Text(
                    if (usingBridge && cached)
                        "本地缓存 · ${snap!!.chats.size} 个会话 · 同步于 ${clock(snap.cacheAt)}"
                    else if (usingBridge)
                        "桥内数据 · ${snap!!.chats.size} 个会话 · Compose"
                    else if (bridgeConnected)
                        "桥内数据 · 0 个会话 · Compose"
                    else "演示列表 · 尚未连上本机桥",
                    color = CtomallInk3,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp)
                )
            }
            items(chats, key = { it.jid }) { chat ->
                ChatRow(chat = chat, onOpen = { onOpen(chat) })
            }
            if (bridgeConnected && chats.isEmpty()) {
                item {
                    Text(
                        "本机桥已连接，但 /api/chats 没有返回会话。" +
                            (if (snap!!.linked) "可能有历史同步限制，请以桥为准。" else " linked=false 时空 store 是正常的；扫码登录后才会有真实会话。") +
                            " 这里不是演示列表。",
                        color = CtomallInk3, fontSize = 11.sp, lineHeight = 17.sp,
                        modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 2.dp)
                    )
                }
            }
            if (bridgeConnected && (!snap!!.linked || snap.mock)) {
                item {
                    Text(
                        if (snap.mock)
                            "QA Mock 桥返回 linked=true 的测试数据；不是真实 WhatsApp 账号，也不是真实消息。"
                        else "当前 linked=false。桥内 seed / 回放不是真实 WhatsApp 同步消息；真实账号验证仍待完成。",
                        color = CtomallInk3,
                        fontSize = 11.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BridgeCard(snapshot: BridgeSnapshot?, loading: Boolean, onRefresh: () -> Unit) {
    val online = snapshot?.online == true
    val mock = snapshot?.mock == true
    val cached = snapshot?.fromCache == true
    Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFFE7F3EC)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("●", color = if (online && !mock) CtomallGreen else Color(0xFF9C7A42), fontSize = 13.sp)
                Spacer(Modifier.width(6.dp))
                Text(
                    if (online && mock) "QA Mock · 非真实账号 · linked=${snapshot?.linked == true}"
                    else if (online) "本机桥在线 · ${snapshot?.status ?: ""} · linked=${snapshot?.linked == true}"
                    else if (cached && mock) "QA Mock · 非真实账号 · 本地缓存"
                    else if (cached) "桥暂不可用 · 显示本地缓存"
                    else if (loading) "正在读取本机桥…" else "本机桥未连接 · 显示演示列表",
                    color = CtomallDeep,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                if (online && mock) "QA Mock 桥返回 linked=true 的测试数据；不是真实 WhatsApp 账号，也不是真实消息。"
                else if (online) "数据源：/api/session + /api/chats（桥内列表）"
                else if (cached) "读取失败：${snapshot?.error ?: "—"}。显示上次成功缓存 · 同步于 ${clock(snapshot?.cacheAt ?: 0L)}。"
                else "在「我的」页点「启动本机桥」或连接 QA Mock，再点刷新。不会伪造登录。",
                color = CtomallInk2,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                modifier = Modifier.padding(top = 5.dp)
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onRefresh, enabled = !loading) {
                    Text(if (loading) "读取中…" else "刷新桥数据", color = CtomallGreen, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun ChatRow(chat: PreviewChat, onOpen: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = CircleShape, color = CtomallMint, modifier = Modifier.size(44.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text(chat.name.take(1), color = CtomallDeep, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
            Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
                Text(chat.name, color = CtomallInk, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(chat.lastText.ifBlank { "（没有文本消息）" }, color = CtomallInk2, fontSize = 11.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 3.dp))
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(clock(chat.lastAt), color = CtomallInk3, fontSize = 10.sp)
                Text("${chat.count} 条", color = CtomallInk3, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
private fun ChatThreadScreen(chat: PreviewChat, onBack: () -> Unit, autoFlush: Boolean) {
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
    val demo = chat.jid.startsWith("demo:")

    LaunchedEffect(chat.jid, reload) {
        if (demo) {
            messages = emptyList()
            error = null
            return@LaunchedEffect
        }
        messages = null
        error = null
        fromCache = false
        cacheAt = 0L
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
                error = t.message ?: t.javaClass.simpleName
            }
            delay(2000)
        }
    }

    fun refreshOutbox() {
        outbox = OutboxStore.forChat(context, chat.jid)
    }

    fun sendDraft() {
        val text = draft.trim()
        if (text.isEmpty() || sending || demo) return
        sending = true
        notice = ""
        scope.launch {
            val result = BridgeApi.sendMessage(chat.jid, text)
            if (result.ok) {
                draft = ""
                OutboxStore.trackSent(context, chat.jid, text)
                refreshOutbox()
                notice = "已交给本机桥发送。等待 /api/messages 回写；ACK 以桥为准。"
                reload += 1
            } else {
                OutboxStore.add(context, chat.jid, text, result.error)
                refreshOutbox()
                notice = "发送失败，已加入本机待发队列（仍未发送）：${result.error}"
            }
            sending = false
        }
    }

    fun retryOutbox(item: PreviewOutboxItem) {
        if (sending) return
        sending = true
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
        if (!autoFlush || demo) return@LaunchedEffect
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

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text("← 消息", color = CtomallGreen, fontWeight = FontWeight.SemiBold) }
            Column(Modifier.weight(1f)) {
                Text(chat.name, color = CtomallInk, fontSize = 18.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    if (demo) "演示会话 · 未接本机桥"
                    else "本机桥线程 · ${chat.jid.take(18)}",
                    color = CtomallInk3, fontSize = 10.sp
                )
            }
            TextButton(onClick = { reload += 1 }) { Text("刷新", color = CtomallGreen) }
        }
        if (!demo && fromCache) {
            Surface(
                color = CtomallAmber,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Text(
                    "桥暂不可用，显示本地缓存 · 同步于 ${clock(cacheAt)}",
                    color = CtomallInk2, fontSize = 10.sp, lineHeight = 15.sp,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                )
            }
        }
        if (demo) {
            InfoCard("演示会话", "这个演示条目没有桥内消息。请先在「我的」页启动内嵌桥并从桥内会话列表打开线程。")
        } else if (messages == null && error == null) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = CtomallGreen, strokeWidth = 2.dp)
            }
        } else if (error != null) {
            InfoCard("无法读取消息", "本机桥不可用或 /api/messages 失败：${error}")
        } else {
            val list = messages.orEmpty()
            val queuedOutbox = outbox.filter { it.state == "queued" }
            val receipts = outbox.filter { it.state != "queued" }
            if (list.isEmpty()) {
                InfoCard("空线程", "本机桥 /api/messages 暂未返回消息。")
            }
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(list, key = { it.id.ifBlank { "${it.ts}-${it.text}" } }) { MessageBubble(it) }
                if (queuedOutbox.isNotEmpty()) {
                    item {
                        OutboxPanel(
                            queuedOutbox, sending,
                            onRetry = { retryOutbox(it) },
                            onRemove = {
                                OutboxStore.remove(context, it.id)
                                refreshOutbox()
                                notice = "已从待发队列移除（未发送）。"
                            }
                        )
                    }
                }
                if (receipts.isNotEmpty()) {
                    item {
                        ReceiptPanel(receipts, onClear = {
                            OutboxStore.clearReceipts(context, chat.jid)
                            refreshOutbox()
                        })
                    }
                }
            }
        }
        if (!demo) {
            Row(
                Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.weight(1f),
                    enabled = !sending,
                    placeholder = { Text("通过本机桥发送消息…", fontSize = 12.sp) },
                    maxLines = 4,
                    shape = RoundedCornerShape(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Button(
                    onClick = { sendDraft() },
                    enabled = !sending && draft.isNotBlank(),
                    modifier = Modifier.padding(bottom = 4.dp)
                ) {
                    Text(if (sending) "…" else "发送", fontSize = 12.sp)
                }
            }
            if (notice.isNotBlank()) {
                Surface(
                    color = Color(0xFFEAF2EC),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        notice, color = CtomallInk2, fontSize = 11.sp, lineHeight = 16.sp,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)
                    )
                }
            }
            Text(
                "Compose：发送 / outbox / 自动退避重试 / ACK 映射 / 手动重试 / 移除 / 本地缓存回退 / AI 草稿与运行回执（本机 SharedPreferences）。",
                color = CtomallInk3, fontSize = 9.sp, lineHeight = 13.sp,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 8.dp)
            )
        } else {
            Surface(
                color = Color(0xFFEAF2EC),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    "演示会话 · 不能发送。请在「我的」页启动内嵌桥并从桥内会话进入。",
                    color = CtomallInk2, fontSize = 11.sp, lineHeight = 16.sp,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun OutboxPanel(
    items: List<PreviewOutboxItem>,
    busy: Boolean,
    onRetry: (PreviewOutboxItem) -> Unit,
    onRemove: (PreviewOutboxItem) -> Unit
) {
    Surface(shape = RoundedCornerShape(18.dp), color = CtomallAmber) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Text("待发队列 · 未发送 · 本机持久保存", color = CtomallInk, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            items.forEach { item ->
                val retryHint = when {
                    item.attempts >= 5 -> " · 自动重试已暂停"
                    item.nextRetryAt > System.currentTimeMillis() -> " · 下次自动 ${clock(item.nextRetryAt)}"
                    else -> ""
                }
                Column(Modifier.padding(top = 8.dp)) {
                    Text(item.body, color = CtomallInk, fontSize = 12.sp, lineHeight = 18.sp)
                    Text(
                        "尝试 ${item.attempts} 次$retryHint · ${item.lastError}",
                        color = CtomallInk2, fontSize = 10.sp, lineHeight = 15.sp,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { onRemove(item) }, enabled = !busy) {
                            Text("移除", color = CtomallInk2)
                        }
                        TextButton(onClick = { onRetry(item) }, enabled = !busy) {
                            Text("重试", color = CtomallGreen, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptPanel(items: List<PreviewOutboxItem>, onClear: () -> Unit) {
    Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFFE7F3EC)) {
        Column(Modifier.fillMaxWidth().padding(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("发送回执 · ACK 映射", color = CtomallDeep, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onClear) { Text("清除回执", color = CtomallInk2, fontSize = 10.sp) }
            }
            items.forEach { item ->
                val label = when (item.state) {
                    "sent" -> "已发送 · 等待回执"
                    "delivered" -> "已送达 (delivered)"
                    "read" -> "已读 (read)"
                    else -> item.state
                }
                Column(Modifier.padding(top = 7.dp)) {
                    Text(item.body, color = CtomallInk, fontSize = 12.sp, lineHeight = 18.sp)
                    Text(
                        label + (if (item.bridgeMsgId.isNotBlank()) " · ${item.bridgeMsgId.take(28)}" else ""),
                        color = CtomallInk2, fontSize = 10.sp, lineHeight = 15.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Card(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(title, color = CtomallInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(body, color = CtomallInk2, fontSize = 11.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 5.dp))
        }
    }
}

@Composable
private fun MessageBubble(message: PreviewMessage) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromMe) Arrangement.End else Arrangement.Start
    ) {
        Column(Modifier.widthIn(max = 300.dp), horizontalAlignment = if (message.fromMe) Alignment.End else Alignment.Start) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (message.fromMe) CtomallMint else Color.White
            ) {
                Text(
                    message.text.ifBlank { "[非文本消息]" },
                    Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    color = CtomallInk, fontSize = 13.sp, lineHeight = 19.sp
                )
            }
            val meta = listOf(clock(message.ts), if (message.fromMe) message.status else "")
                .filter { it.isNotBlank() }.joinToString(" · ")
            if (meta.isNotBlank()) {
                Text(meta, color = CtomallInk3, fontSize = 9.sp, modifier = Modifier.padding(top = 3.dp, start = 2.dp, end = 2.dp))
            }
        }
    }
}

@Composable
private fun ScreenTitle(eyebrow: String, title: String) {
    Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 8.dp)) {
        Text(eyebrow, color = CtomallGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Text(title, color = CtomallInk, fontSize = 28.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AiPreviewScreen(
    snapshot: BridgeSnapshot?,
    selectedChat: PreviewChat?,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var cfg by remember { mutableStateOf(PreviewAiConfigStore.load(context)) }
    var showConfig by remember { mutableStateOf(false) }
    var endpoint by remember { mutableStateOf(cfg.endpoint) }
    var model by remember { mutableStateOf(cfg.model) }
    var apiKey by remember { mutableStateOf("") }
    var cfgNotice by remember { mutableStateOf("") }
    val chat = selectedChat ?: snapshot?.chats?.firstOrNull()
    var messages by remember(chat?.jid) { mutableStateOf<List<PreviewMessage>?>(null) }
    var ctxError by remember(chat?.jid) { mutableStateOf("") }
    var draft by remember(chat?.jid) { mutableStateOf<PreviewAiDraft?>(null) }
    var aiError by remember(chat?.jid) { mutableStateOf("") }
    var generating by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("") }
    var receiptId by remember(chat?.jid) { mutableStateOf("") }
    var receipts by remember { mutableStateOf(PreviewAiReceiptStore.list(context)) }

    LaunchedEffect(chat?.jid) {
        messages = null
        ctxError = ""
        draft = null
        aiError = ""
        notice = ""
        receiptId = ""
        receipts = PreviewAiReceiptStore.list(context)
        if (chat == null) return@LaunchedEffect
        try {
            val loaded = BridgeApi.loadMessages(context, chat.jid)
            messages = loaded.messages
        } catch (t: Throwable) {
            ctxError = t.message ?: t.javaClass.simpleName
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ScreenTitle("AI 审阅", "Compose 草稿 · 人工批准")
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = if (cfg.apiKey.isBlank()) CtomallAmber else Color(0xFFE7F3EC),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("AI 网关", color = CtomallDeep, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (cfg.apiKey.isBlank()) "未配置 key" else cfg.model,
                        color = CtomallInk2, fontSize = 10.sp
                    )
                }
                Text(
                    if (cfg.apiKey.isBlank()) "请先配置 endpoint / model / API key；没有 key 不会调用模型。"
                    else "Endpoint: ${cfg.endpoint}",
                    color = CtomallInk2, fontSize = 10.sp, lineHeight = 15.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
                if (cfg.apiKey.isNotBlank()) {
                    Text(
                        "API key：Android Keystore AES-GCM（已保存）",
                        color = CtomallInk3, fontSize = 9.sp, modifier = Modifier.padding(top = 2.dp)
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { showConfig = !showConfig }) {
                        Text(if (showConfig) "收起配置" else "配置网关", color = CtomallGreen, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (showConfig) {
                    OutlinedTextField(
                        value = endpoint, onValueChange = { endpoint = it },
                        label = { Text("Endpoint（完整 chat/completions）") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = model, onValueChange = { model = it },
                        label = { Text("Model") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(
                        value = apiKey, onValueChange = { apiKey = it },
                        label = { Text(if (cfg.apiKey.isBlank()) "API key" else "API key（留空沿用已保存）") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(onClick = {
                            PreviewAiConfigStore.save(context, endpoint, model, apiKey)
                            cfg = PreviewAiConfigStore.load(context)
                            apiKey = ""
                            showConfig = false
                            cfgNotice = "AI 网关配置已保存"
                        }) { Text("保存配置") }
                    }
                }
                if (cfgNotice.isNotBlank()) {
                    Text(cfgNotice, color = CtomallInk2, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
        InfoCard(
            "草稿上下文",
            when {
                chat == null -> "没有可用会话。先到「消息」页连接桥（或 QA Mock）并打开一个对话。"
                ctxError.isNotBlank() -> "无法读取 ${chat.name} 的消息：$ctxError"
                messages == null -> "正在读取 ${chat.name} 的对话上下文…"
                else -> "${chat.name} · ${messages!!.size} 条消息" +
                    (if (snapshot?.mock == true) " · QA Mock 桥数据（非真实账号）"
                    else if (snapshot?.linked == true) " · linked=true"
                    else " · linked=false（seed 回放）") +
                    "\n只把最近 10 条消息、最后 3 条 incoming 原文作为 sources 发给模型。"
            }
        )
        if (chat != null && ctxError.isBlank()) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                Button(
                    onClick = {
                        generating = true
                        aiError = ""
                        notice = ""
                        draft = null
                        val host = runCatching { URL(cfg.endpoint).host }.getOrNull() ?: ""
                        val rid = "ai-" + System.currentTimeMillis()
                        val now = System.currentTimeMillis()
                        scope.launch {
                            when (val outcome = PreviewModelGateway.requestDraft(context, chat.jid, messages.orEmpty())) {
                                is PreviewAiOutcome.Ok -> {
                                    draft = outcome.draft
                                    receiptId = rid
                                    PreviewAiReceiptStore.add(context, PreviewAiReceipt(
                                        id = rid, createdAt = now,
                                        chatJid = chat.jid, chatName = chat.name,
                                        model = outcome.draft.model, endpointHost = host,
                                        reply = outcome.draft.reply,
                                        evidenceIds = outcome.draft.evidence.map { it.id },
                                        risk = outcome.draft.risk,
                                        rejectedEvidence = outcome.draft.rejectedEvidence,
                                        decision = "pending", decisionAt = 0L,
                                        outboxId = "", error = ""
                                    ))
                                    receipts = PreviewAiReceiptStore.list(context)
                                    notice = "AI 已生成草稿，等待你确认。"
                                }
                                is PreviewAiOutcome.Failed -> {
                                    aiError = outcome.error
                                    PreviewAiReceiptStore.add(context, PreviewAiReceipt(
                                        id = rid, createdAt = now,
                                        chatJid = chat.jid, chatName = chat.name,
                                        model = cfg.model, endpointHost = host,
                                        reply = "", evidenceIds = emptyList(),
                                        risk = "", rejectedEvidence = 0,
                                        decision = "error", decisionAt = System.currentTimeMillis(),
                                        outboxId = "", error = outcome.error
                                    ))
                                    receipts = PreviewAiReceiptStore.list(context)
                                }
                            }
                            generating = false
                        }
                    },
                    enabled = !generating && !sending && messages != null && messages!!.isNotEmpty()
                ) {
                    Text(if (generating) "正在起草…" else "用 AI 起草回复")
                }
                if (aiError.isNotBlank()) {
                    Text(aiError, color = Color(0xFF9C4120), fontSize = 11.sp, lineHeight = 16.sp,
                        modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
        draft?.let { d ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CtomallAmber,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Pill("待你确认", Color.White, Color(0xFF8A5A16))
                        Spacer(Modifier.width(8.dp))
                        Text("AI 草稿 · ${d.model}", color = CtomallInk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedTextField(
                        value = d.reply,
                        onValueChange = { draft = d.copy(reply = it) },
                        label = { Text("草稿正文（可修改）") },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        minLines = 2, maxLines = 6
                    )
                    Text("引用依据 · 仅来自本次对话", color = CtomallInk2, fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                    if (d.evidence.isEmpty()) {
                        Text("没有引用有效依据（请人工确认）", color = CtomallInk2, fontSize = 10.sp,
                            modifier = Modifier.padding(top = 3.dp))
                    } else {
                        d.evidence.forEach { e ->
                            Text("• ${e.id}  ${e.quote}", color = CtomallInk2, fontSize = 10.sp,
                                lineHeight = 15.sp, modifier = Modifier.padding(top = 3.dp))
                        }
                    }
                    if (d.rejectedEvidence > 0) {
                        Text("已忽略 ${d.rejectedEvidence} 条无效引用", color = CtomallInk3,
                            fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                    }
                    Text("提示：${d.risk}", color = CtomallInk2, fontSize = 10.sp, lineHeight = 15.sp,
                        modifier = Modifier.padding(top = 6.dp))
                    Text("AI 只能起草，没有发送权限。你点「批准并发送」才会走 /api/send。",
                        color = CtomallInk3, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.End) {
                        OutlinedButton(
                            onClick = {
                                if (receiptId.isNotBlank()) {
                                    PreviewAiReceiptStore.decide(context, receiptId, "rejected", "")
                                    receipts = PreviewAiReceiptStore.list(context)
                                }
                                receiptId = ""
                                draft = null
                                notice = "已拒绝 AI 草稿，没有发送。"
                            },
                            enabled = !sending
                        ) { Text("拒绝") }
                        Spacer(Modifier.width(6.dp))
                        Button(
                            onClick = {
                                val text = d.reply.trim()
                                if (text.isEmpty()) {
                                    aiError = "草稿为空"
                                } else {
                                    sending = true
                                    val rid = receiptId
                                    scope.launch {
                                        val sent = BridgeApi.sendMessage(chat!!.jid, text)
                                        if (sent.ok) {
                                            val tracked = OutboxStore.trackSent(context, chat.jid, text)
                                            PreviewAiReceiptStore.decide(context, rid, "approved", tracked.id)
                                            notice = "已批准并发送。等待消息页的 /api/messages 回写与 ACK。"
                                        } else {
                                            val queued = OutboxStore.add(context, chat.jid, text, sent.error)
                                            PreviewAiReceiptStore.decide(context, rid, "approved", queued.id, error = sent.error)
                                            notice = "发送失败，已加入本机 outbox（未发送）：${sent.error}"
                                        }
                                        aiError = ""
                                        receiptId = ""
                                        receipts = PreviewAiReceiptStore.list(context)
                                        draft = null
                                        sending = false
                                    }
                                }
                            },
                            enabled = !sending
                        ) { Text(if (sending) "发送中…" else "批准并发送") }
                    }
                }
            }
        }
        if (notice.isNotBlank()) {
            Text(notice, color = CtomallInk2, fontSize = 11.sp, lineHeight = 16.sp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp))
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onRefresh) { Text("刷新桥状态", color = CtomallGreen) }
        }
        if (receipts.isNotEmpty()) {
            Text(
                "AI 运行回执 · 最近 ${minOf(receipts.size, 10)} 条",
                color = CtomallDeep, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 4.dp)
            )
            receipts.take(10).forEach { AiReceiptCard(it) }
        }
        Text(
            "边界：AI 只用本机对话快照 / QA Mock 模型验证；没有真实 provider key。AI 没有 /api/send 调用路径，只有你批准才会发送。运行回执只存在本机未加密 SharedPreferences。",
            color = CtomallInk3, fontSize = 10.sp, lineHeight = 15.sp,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 22.dp)
        )
    }
}

@Composable
private fun AiReceiptCard(r: PreviewAiReceipt) {
    val (bg, fg) = when (r.decision) {
        "approved" -> CtomallMint to CtomallDeep
        "rejected" -> CtomallAmber to Color(0xFF8A5A16)
        "error" -> Color(0xFFFFE7D9) to Color(0xFF9C4120)
        else -> Color(0xFFEAF2EC) to CtomallInk2
    }
    val label = when (r.decision) {
        "pending" -> "待确认"
        "approved" -> "已批准"
        "rejected" -> "已拒绝"
        "error" -> "失败"
        else -> r.decision
    }
    Surface(shape = RoundedCornerShape(17.dp), color = Color.White,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Pill(label, bg, fg)
                Spacer(Modifier.width(8.dp))
                Text("${r.model} · ${clock(r.createdAt)}", color = CtomallInk3, fontSize = 10.sp)
            }
            Text(
                r.reply.ifBlank { "(没有草稿正文)" }.take(150),
                color = CtomallInk, fontSize = 12.sp, lineHeight = 18.sp,
                modifier = Modifier.padding(top = 5.dp)
            )
            Text(
                "引用 ${r.evidenceIds.size} 条 · ${r.endpointHost.ifBlank { "—" }}" +
                    (if (r.outboxId.isNotBlank()) " · outbox ${r.outboxId.take(8)}" else ""),
                color = CtomallInk3, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp)
            )
            if (r.error.isNotBlank()) {
                Text(r.error.take(180), color = Color(0xFF9C4120), fontSize = 10.sp, lineHeight = 15.sp,
                    modifier = Modifier.padding(top = 3.dp))
            }
        }
    }
}

@Composable
private fun EmbeddedBridgeCard(snapshot: BridgeSnapshot?, onRefresh: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val nativeVersion = remember { com.glass.chat.WaNative.version() }
    val loaded = remember { com.glass.chat.WaNative.isLoaded() }
    var qrBytes by remember { mutableStateOf<ByteArray?>(null) }
    var qrError by remember { mutableStateOf("") }

    LaunchedEffect(snapshot?.hasQr) {
        if (snapshot?.hasQr != true) {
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
            delay(1600)
        }
    }
    Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFFE7F3EC)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text("内嵌 whatsapp-rust 桥（Compose 内置）", color = CtomallDeep, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("native: $nativeVersion", color = CtomallInk2, fontSize = 10.sp, lineHeight = 15.sp,
                modifier = Modifier.padding(top = 4.dp))
            Text("lib loaded: $loaded · 端口 8788（与主 App / QA Mock 二选一）", color = CtomallInk3, fontSize = 9.sp,
                modifier = Modifier.padding(top = 2.dp))
            if (!loaded) {
                Text("glassbridge .so 未加载；启动不会生效。", color = Color(0xFF9C4120), fontSize = 10.sp,
                    modifier = Modifier.padding(top = 4.dp))
            }
            Button(
                onClick = {
                    busy = true
                    message = "正在请求启动本机桥…"
                    try {
                        com.ctomall.ai.BridgeService.start(context)
                        scope.launch {
                            delay(4500)
                            onRefresh()
                            message = "已请求启动并刷新。若桥进入 qr 状态，将在此显示配对二维码。"
                            busy = false
                        }
                    } catch (error: Exception) {
                        message = "启动失败：${error.message ?: error.javaClass.simpleName}"
                        busy = false
                    }
                },
                enabled = !busy && loaded,
                modifier = Modifier.padding(top = 6.dp)
            ) { Text(if (busy) "启动中…" else "启动本机桥") }
            if (message.isNotBlank()) {
                Text(message, color = CtomallInk2, fontSize = 10.sp, lineHeight = 15.sp,
                    modifier = Modifier.padding(top = 4.dp))
            }
            if (snapshot?.hasQr == true) {
                Text(
                    "扫码配对 · 手机 WhatsApp → 已关联的设备 → 关联设备",
                    color = CtomallInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 8.dp)
                )
                val bitmap = remember(qrBytes) {
                    qrBytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
                }
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "WhatsApp 配对二维码",
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f).padding(top = 6.dp)
                    )
                } else {
                    Text(
                        qrError.ifBlank { "正在读取二维码…" },
                        color = CtomallInk2, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Text(
                    "二维码会自动轮换；未扫码前 linked 仍为 false。",
                    color = CtomallInk3, fontSize = 9.sp, modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun PreviewOtaCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf(false) }
    var manifest by remember { mutableStateOf<PreviewUpdateManifest?>(null) }
    var downloadedPath by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var canInstall by remember { mutableStateOf(PreviewUpdater.canInstall(context)) }
    val current = PreviewUpdater.currentVersionLabel(context)
    val url = PreviewOtaConfig.manifestUrl(context)
    Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFFE7F3EC)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text("在线更新 · GitHub OTA", color = CtomallDeep, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("当前 $current", color = CtomallInk2, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            Text(
                "清单：${url.take(150)}${if (url.length > 150) "…" else ""}",
                color = CtomallInk3, fontSize = 9.sp, lineHeight = 14.sp,
                modifier = Modifier.padding(top = 3.dp)
            )
            Button(
                onClick = {
                    busy = true
                    manifest = null
                    downloadedPath = ""
                    message = ""
                    scope.launch {
                        when (val result = PreviewUpdater.check(context, url)) {
                            is PreviewUpdateCheck.Available -> {
                                manifest = result.manifest
                                message = "发现新版本 ${result.manifest.versionName} (code ${result.manifest.versionCode})"
                            }
                            is PreviewUpdateCheck.Latest -> message =
                                "已是最新：清单 ${result.manifest.versionName} (code ${result.manifest.versionCode}) ≤ 当前 code"
                            is PreviewUpdateCheck.Failed -> message = "检查失败：${result.error}"
                        }
                        busy = false
                    }
                },
                enabled = !busy && !downloading,
                modifier = Modifier.padding(top = 6.dp)
            ) { Text(if (busy) "检查中…" else "检查更新") }
            manifest?.let { m ->
                Text(
                    "新版本 ${m.versionName} · code ${m.versionCode} · ${m.size} bytes",
                    color = CtomallInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Text("SHA-256 ${m.sha256.take(24)}…", color = CtomallInk3, fontSize = 9.sp,
                    modifier = Modifier.padding(top = 2.dp))
                if (m.notes.isNotBlank()) {
                    Text(m.notes.take(360), color = CtomallInk2, fontSize = 10.sp, lineHeight = 15.sp,
                        modifier = Modifier.padding(top = 4.dp))
                }
                Button(
                    onClick = {
                        downloading = true
                        message = "下载并校验中…"
                        scope.launch {
                            val result = PreviewUpdater.download(context, m)
                            if (result.ok) {
                                downloadedPath = result.path
                                message = "下载完成，SHA-256 已校验（${result.bytes} bytes）"
                            } else {
                                message = "下载失败：${result.error}"
                            }
                            canInstall = PreviewUpdater.canInstall(context)
                            downloading = false
                        }
                    },
                    enabled = !downloading && downloadedPath.isBlank(),
                    modifier = Modifier.padding(top = 4.dp)
                ) { Text(if (downloading) "下载并校验中…" else "下载并校验") }
            }
            if (downloadedPath.isNotBlank()) {
                Text(
                    "更新包：${File(downloadedPath).name}（本地 ota 目录）",
                    color = CtomallInk2, fontSize = 10.sp, modifier = Modifier.padding(top = 6.dp)
                )
                if (!canInstall) {
                    Text("需先允许本应用安装未知应用。", color = CtomallInk2, fontSize = 10.sp,
                        modifier = Modifier.padding(top = 4.dp))
                    Button(onClick = {
                        PreviewUpdater.openInstallPermission(context)
                        canInstall = PreviewUpdater.canInstall(context)
                    }) { Text("授权安装未知应用") }
                    TextButton(onClick = { canInstall = PreviewUpdater.canInstall(context) }) {
                        Text("已授权，刷新状态", color = CtomallGreen, fontSize = 10.sp)
                    }
                }
                Button(
                    onClick = { PreviewUpdater.install(context, File(downloadedPath)) },
                    enabled = canInstall
                ) { Text("安装更新") }
            }
            if (message.isNotBlank()) {
                Text(message, color = CtomallInk2, fontSize = 10.sp, lineHeight = 15.sp,
                    modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
private fun ProfileScreen(snapshot: BridgeSnapshot?, loading: Boolean, onRefresh: () -> Unit) {
    val context = LocalContext.current
    val mainPackage = context.packageName == "com.ctomall.ai"
    val versionNote = if (mainPackage) " · Compose 原生主客户端" else " · 独立预览包，与主 App 并存"
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ScreenTitle("我的", if (mainPackage) "Ctomall AI · Compose" else "Ctomall Compose 预览")
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ProfileCard("包名 / applicationId", context.packageName)
            ProfileCard("版本", PreviewUpdater.currentVersionLabel(context) + versionNote)
            ProfileCard("签名", "与主 App 相同：RSA 3072，证书 SHA-256 f6163de8…d6a78a3（Android 界面不可见全文）")
            ProfileCard("构建", "Gradle 9.6.0 · Kotlin 2.3.21 · Compose BOM 2026.11.01 · Material3 1.6.0-alpha01")
            ProfileCard(
                "当前状态",
                if (mainPackage)
                    "Compose 原生主客户端 ${PreviewUpdater.currentVersionLabel(context)}（applicationId com.ctomall.ai）：已替换 WebView 入口；消息 / 线程 / 发送 / outbox / 缓存 / AI 审阅 / 运行回执 / OTA / Keystore；可启动内嵌 whatsapp-rust 桥并显示 QR（未扫码）。"
                else
                    "Compose 预览：消息 / 线程 / 发送 / outbox / 缓存 / AI 审阅 / 运行回执 / OTA / Keystore；可手动启动内嵌 whatsapp-rust 桥并在 qr 状态显示配对二维码（未扫码）。\nWebView 主 App 仍是当前官方 OTA 通道（v0.3.6 / code 10）。"
            )
            Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFFE7F3EC)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text("本机桥状态", color = CtomallDeep, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (snapshot?.online == true)
                            (if (snapshot.mock) "在线 · QA Mock（非真实账号） · " else "在线 · ") +
                                "status=${snapshot.status} · linked=${snapshot.linked} · ${snapshot.chats.size} 个会话"
                        else if (loading) "读取中…" else "未连接（${snapshot?.error ?: "—"}）",
                        color = CtomallInk2, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp)
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onRefresh) { Text("刷新", color = CtomallGreen) }
                    }
                }
            }
            EmbeddedBridgeCard(snapshot, onRefresh)
            PreviewOtaCard()
            Text(
                if (mainPackage)
                    "边界：Compose 原生主客户端 v0.4.1-compose（同 com.ctomall.ai 包名与签名，code 25 > 0.3.6 code10；已接 GitHub OTA latest/update.json；旧 ai_gateway / ctomall_domain.db 一次性迁移；cleartext 仅 loopback、allowBackup=false）。未真实扫码登录 / 历史 / ACK；真实账号验证仍 blocked；QR 仅在 QA relay 下生成过（未扫码）；AI endpoint / model 与运行回执未加密，API key 用 Android Keystore AES-GCM；仅 QA Mock 模型验证；seed 不是真实 WhatsApp 消息。"
                else
                    "边界：Compose 预览还没有替换 WebView 主 App；内嵌 whatsapp-rust .so 可手动启动，并可在 qr 状态显示配对二维码（未扫码登录 / 未真实账号验证）；OTA 仅验证清单 / 下载 / 校验（无正式更新清单）；AI endpoint / model 与运行回执为未加密 SharedPreferences，API key 由 Android Keystore AES-GCM 加密；仅 QA Mock 模型验证。界面数据中的 seed 不是真实 WhatsApp 消息。",
                color = CtomallInk3, fontSize = 10.sp, lineHeight = 16.sp,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = 22.dp)
            )
        }
    }
}

@Composable
private fun ProfileCard(title: String, value: String) {
    Surface(shape = RoundedCornerShape(18.dp), color = Color.White) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp)) {
            Text(title, color = CtomallInk3, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            Text(value, color = CtomallInk, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 4.dp))
        }
    }
}
