package com.ctomall.ai.compose

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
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
    val cacheAt: Long = 0L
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
            PreviewCache.saveChats(context, chats, mock, linked, System.currentTimeMillis())
            BridgeSnapshot(
                online = true,
                status = se?.optString("status", "") ?: "",
                linked = linked,
                mock = mock,
                chats = chats,
                error = null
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
                    onClick = { tab = "ai"; selectedChat = null },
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
                "ai" -> AiPreviewScreen(snapshot = snapshot, onRefresh = { refreshKey += 1 })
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
    val usingBridge = snap != null && (online || cached) && snap.chats.isNotEmpty()
    val chats = if (usingBridge) snap!!.chats else demoChats
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(Modifier.weight(1f)) {
                Text("Ctomall AI", color = CtomallGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text("消息", color = CtomallInk, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            }
            Pill("Compose · 原生预览", CtomallMint, CtomallDeep)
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
                        "桥内数据 · ${snap!!.chats.size} 个会话 · 预览"
                    else "演示列表 · 尚未连上本机桥",
                    color = CtomallInk3,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp)
                )
            }
            items(chats, key = { it.jid }) { chat ->
                ChatRow(chat = chat, onOpen = { onOpen(chat) })
            }
            if (usingBridge && (!snap!!.linked || snap.mock)) {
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
                else "先打开主 App 的「真实桥接」启动桥，再点刷新。Compose 预览不伪造成登录。",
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
            InfoCard("演示会话", "这个预览条目没有桥内消息。请连接主 App 的真实桥后从会话列表打开桥内线程。")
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
                "Compose 预览：发送 / outbox / linked=true 自动退避重试 / ACK 映射 / 手动重试 / 移除 / 本地缓存回退；AI 草稿与运行回执仍在主 App。",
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
                    "演示会话 · 不能发送。请连接主 App 的真实桥并从桥内会话进入。",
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
private fun AiPreviewScreen(snapshot: BridgeSnapshot?, onRefresh: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ScreenTitle("AI 审阅", "下一个原生屏")
        InfoCard(
            "AI 审阅 · Compose 入口（设计预览）",
            "WebView 版的 Model Gateway、证据引用、编辑 / 拒绝 / 批准发送、AI 运行回执，将在下一阶段搬进 Compose。这里先显示入口与边界，不调用模型、不发送消息。"
        )
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CtomallAmber,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Column(Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Pill("待你确认", Color.White, Color(0xFF8A5A16))
                    Spacer(Modifier.width(8.dp))
                    Text("Compose AI 草稿（示例占位）", color = CtomallInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Text("“收到，我确认一下再回复你。”", color = CtomallInk, fontSize = 13.sp, lineHeight = 20.sp,
                    modifier = Modifier.padding(top = 9.dp))
                Text("AI 没有发送权限。正式 Compose 闭环仍需人工批准。", color = CtomallInk2, fontSize = 10.sp,
                    modifier = Modifier.padding(top = 8.dp))
            }
        }
        InfoCard(
            "当前直通桥内预览",
            if (snapshot?.online == true)
                "本机桥在线 · 状态 ${snapshot.status} · linked=${snapshot.linked}。真实数据覆盖消息读取与发送 / outbox 预览；AI 不调用。"
            else "本机桥未连接。先回消息标签点刷新，或启动主 App 的真实桥。"
        )
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onRefresh) { Text("刷新状态", color = CtomallGreen) }
        }
    }
}

@Composable
private fun ProfileScreen(snapshot: BridgeSnapshot?, loading: Boolean, onRefresh: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ScreenTitle("我的", "Ctomall Compose 预览")
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ProfileCard("包名 / applicationId", "com.ctomall.ai.compose")
            ProfileCard("版本", "0.3.11-compose-preview · versionCode 15（独立预览包，与主 App 并存）")
            ProfileCard("签名", "与主 App 相同：RSA 3072，证书 SHA-256 f6163de8…d6a78a3（Android 界面不可见全文）")
            ProfileCard("构建", "Gradle 9.6.0 · Kotlin 2.3.21 · Compose BOM 2026.11.01 · Material3 1.6.0-alpha01")
            ProfileCard("当前状态", "Compose 预览：消息 / 线程 / 发送 / 本地 outbox（自动退避重试、手动重试 / 移除）/ ACK 映射 / 本地缓存回退；AI 审阅只是入口占位。\nWebView 主 App 仍是当前官方 OTA 通道（v0.3.6 / code 10）。")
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
            Text(
                "边界：Compose 预览还没有替换 WebView 主 App；未打包 whatsapp-rust .so / OTA / AI 网关 / 回执；发送 / outbox / 本地缓存仅预览部分实现。界面数据中的 seed 不是真实 WhatsApp 消息。",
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
