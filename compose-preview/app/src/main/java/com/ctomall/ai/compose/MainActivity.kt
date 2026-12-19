package com.ctomall.ai.compose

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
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
    val chats: List<PreviewChat>,
    val error: String?
)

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

    suspend fun loadSnapshot(): BridgeSnapshot = withContext(Dispatchers.IO) {
        try {
            val se = getJson("/api/session").optJSONObject("session")
            val array = getJson("/api/chats").optJSONArray("chats") ?: JSONArray()
            val chats = (0 until array.length()).mapNotNull { i ->
                array.optJSONObject(i)?.let { parseChat(it) }
            }
            BridgeSnapshot(
                online = true,
                status = se?.optString("status", "") ?: "",
                linked = se?.optBoolean("linked", false) ?: false,
                chats = chats,
                error = null
            )
        } catch (error: Throwable) {
            BridgeSnapshot(false, "", false, emptyList(), error.message ?: error.javaClass.simpleName)
        }
    }

    suspend fun loadMessages(jid: String): List<PreviewMessage> = withContext(Dispatchers.IO) {
        val encoded = URLEncoder.encode(jid, "UTF-8")
        val array = getJson("/api/messages?chat=$encoded").optJSONArray("messages") ?: JSONArray()
        (0 until array.length()).mapNotNull { i ->
            val m = array.optJSONObject(i) ?: return@mapNotNull null
            PreviewMessage(
                id = m.optString("id", ""),
                fromMe = m.optBoolean("fromMe", false),
                text = m.optString("text", ""),
                ts = m.optLong("ts", 0L),
                status = m.optString("status", "")
            )
        }
    }
}

private fun clock(ts: Long): String {
    if (ts <= 0L) return ""
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ts))
}

@Composable
private fun CtomallComposePreview() {
    var tab by remember { mutableStateOf("chats") }
    var selectedChat by remember { mutableStateOf<PreviewChat?>(null) }
    var snapshot by remember { mutableStateOf<BridgeSnapshot?>(null) }
    var loading by remember { mutableStateOf(true) }
    var refreshKey by remember { mutableStateOf(0) }

    LaunchedEffect(refreshKey) {
        loading = true
        snapshot = BridgeApi.loadSnapshot()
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
                        ChatThreadScreen(chat = chat, onBack = { selectedChat = null })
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
    val online = snapshot?.online == true
    val chats = if (online && snapshot.chats.isNotEmpty()) snapshot.chats else demoChats
    val usingBridge = online && snapshot.chats.isNotEmpty()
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
                    if (usingBridge)
                        "桥内数据 · ${snapshot!!.chats.size} 个会话 · 只读预览"
                    else "演示列表 · 尚未连上本机桥",
                    color = CtomallInk3,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp)
                )
            }
            items(chats, key = { it.jid }) { chat ->
                ChatRow(chat = chat, onOpen = { onOpen(chat) })
            }
            if (usingBridge && !snapshot!!.linked) {
                item {
                    Text(
                        "当前 linked=false。桥内 seed / 回放不是真实 WhatsApp 同步消息；真实账号验证仍待完成。",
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
    Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFFE7F3EC)) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("●", color = if (online) CtomallGreen else Color(0xFF9C7A42), fontSize = 13.sp)
                Spacer(Modifier.width(6.dp))
                Text(
                    if (online) "本机桥在线 · ${snapshot?.status ?: ""} · linked=${snapshot?.linked == true}"
                    else if (loading) "正在读取本机桥…" else "本机桥未连接 · 显示演示列表",
                    color = CtomallDeep,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                if (online) "数据源：/api/session + /api/chats（只读）"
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
private fun ChatThreadScreen(chat: PreviewChat, onBack: () -> Unit) {
    var messages by remember(chat.jid) { mutableStateOf<List<PreviewMessage>?>(null) }
    var error by remember(chat.jid) { mutableStateOf<String?>(null) }
    var reload by remember(chat.jid) { mutableStateOf(0) }

    LaunchedEffect(chat.jid, reload) {
        messages = null
        error = null
        try {
            messages = if (chat.jid.startsWith("demo:")) emptyList() else BridgeApi.loadMessages(chat.jid)
        } catch (t: Throwable) {
            error = t.message ?: t.javaClass.simpleName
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
                    if (chat.jid.startsWith("demo:")) "演示会话 · 未接本机桥"
                    else "本机桥只读线程 · ${chat.jid.take(18)}",
                    color = CtomallInk3, fontSize = 10.sp
                )
            }
            TextButton(onClick = { reload += 1 }) { Text("刷新", color = CtomallGreen) }
        }
        if (chat.jid.startsWith("demo:")) {
            InfoCard("演示会话", "这个预览条目没有桥内消息。请连接主 App 的真实桥后从会话列表打开桥内线程。")
        } else if (messages == null && error == null) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = CtomallGreen, strokeWidth = 2.dp)
            }
        } else if (error != null) {
            InfoCard("无法读取消息", "本机桥不可用或 /api/messages 失败：${error}")
        } else {
            val list = messages.orEmpty()
            if (list.isEmpty()) {
                InfoCard("空线程", "本机桥 /api/messages 暂未返回消息。")
            }
            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(list, key = { it.id.ifBlank { "${it.ts}-${it.text}" } }) { MessageBubble(it) }
            }
        }
        Surface(
            color = Color(0xFFEAF2EC),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                "Compose 预览只读 · 发送 / outbox / AI 草稿 / 回执 仍在主 App 的 WebView 版中",
                color = CtomallInk2, fontSize = 11.sp, lineHeight = 16.sp,
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp)
            )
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
                "本机桥在线 · 状态 ${snapshot.status} · linked=${snapshot.linked}。真实数据只覆盖消息标签的只读展示。"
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
            ProfileCard("版本", "0.3.7-compose-preview · versionCode 11（独立预览包，与主 App 并存）")
            ProfileCard("签名", "与主 App 相同：RSA 3072，证书 SHA-256 f6163de8…d6a78a3（Android 界面不可见全文）")
            ProfileCard("构建", "Gradle 9.6.0 · Kotlin 2.3.21 · Compose BOM 2026.11.01 · Material3 1.6.0-alpha01")
            ProfileCard("当前状态", "只读原生骨架：消息 / 线程读取本机桥；AI 审阅只是入口占位。\nWebView 主 App 仍是当前官方 OTA 通道（v0.3.6 / code 10）。")
            Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFFE7F3EC)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text("本机桥状态", color = CtomallDeep, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (snapshot?.online == true)
                            "在线 · status=${snapshot.status} · linked=${snapshot.linked} · ${snapshot.chats.size} 个会话"
                        else if (loading) "读取中…" else "未连接（${snapshot?.error ?: "—"}）",
                        color = CtomallInk2, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp)
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onRefresh) { Text("刷新", color = CtomallGreen) }
                    }
                }
            }
            Text(
                "边界：Compose 预览还没有替换 WebView 主 App；未打包 whatsapp-rust .so / OTA / AI 网关 / outbox / 回执；不能把它当作完整 v1.0。界面数据中的 seed 不是真实 WhatsApp 消息。",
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
