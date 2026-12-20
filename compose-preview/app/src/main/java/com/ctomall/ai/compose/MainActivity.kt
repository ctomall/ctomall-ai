package com.ctomall.ai.compose

import android.content.Context
import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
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

// H5 design tokens (assets/styles.css) restored for the legacy AI / diagnostics
// screens. Dark values keep the green brand but avoid white cards on a dark
// iOS shell (those two legacy screens are wrapped by the same provider).
internal data class CtomallPalette(
    val green: Color,
    val deep: Color,
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val bg: Color,
    val mint: Color,
    val line: Color,
    val amber: Color,
    val surface: Color,
    val soft: Color,
    val needs: Color,
    val needsInk: Color,
    val chatBg: Color,
    val bubbleOut: Color
)

internal val CtomallLightPalette = CtomallPalette(
    green = Color(0xFF007D63), deep = Color(0xFF005B47), ink = Color(0xFF10241D),
    ink2 = Color(0xFF3F554C), ink3 = Color(0xFF63776D), bg = Color(0xFFF5F8F2),
    mint = Color(0xFFDFF2E8), line = Color(0xFFD8E3D7), amber = Color(0xFFFBEBDE),
    surface = Color(0xFFFCFEFA), soft = Color(0xFFEBF1E9), needs = Color(0xFFB54D19),
    needsInk = Color(0xFF7A330E), chatBg = Color(0xFFEEF4EA), bubbleOut = Color(0xFFD8F1DF)
)

internal val CtomallDarkPalette = CtomallPalette(
    green = Color(0xFF2AC16C), deep = Color(0xFF73D9A6), ink = Color(0xFFF0F3EF),
    ink2 = Color(0xFFB3BBB6), ink3 = Color(0xFF929A94), bg = Color(0xFF0D110E),
    mint = Color(0xFF1B4532), line = Color(0xFF2D342F), amber = Color(0xFF3A2E18),
    surface = Color(0xFF171C19), soft = Color(0xFF252B27), needs = Color(0xFFFF9B72),
    needsInk = Color(0xFFFFC9AE), chatBg = Color(0xFF10140F), bubbleOut = Color(0xFF1D3E2F)
)

internal val LocalCtomallPalette = staticCompositionLocalOf { CtomallLightPalette }

private val CtomallGreen: Color
    @Composable @ReadOnlyComposable get() = LocalCtomallPalette.current.green
private val CtomallDeep: Color
    @Composable @ReadOnlyComposable get() = LocalCtomallPalette.current.deep
private val CtomallInk: Color
    @Composable @ReadOnlyComposable get() = LocalCtomallPalette.current.ink
private val CtomallInk2: Color
    @Composable @ReadOnlyComposable get() = LocalCtomallPalette.current.ink2
private val CtomallInk3: Color
    @Composable @ReadOnlyComposable get() = LocalCtomallPalette.current.ink3
private val CtomallBg: Color
    @Composable @ReadOnlyComposable get() = LocalCtomallPalette.current.bg
private val CtomallMint: Color
    @Composable @ReadOnlyComposable get() = LocalCtomallPalette.current.mint
private val CtomallLine: Color
    @Composable @ReadOnlyComposable get() = LocalCtomallPalette.current.line
private val CtomallAmber: Color
    @Composable @ReadOnlyComposable get() = LocalCtomallPalette.current.amber
private val CtomallSurface: Color
    @Composable @ReadOnlyComposable get() = LocalCtomallPalette.current.surface
private val CtomallSoft: Color
    @Composable @ReadOnlyComposable get() = LocalCtomallPalette.current.soft
private val CtomallNeeds: Color
    @Composable @ReadOnlyComposable get() = LocalCtomallPalette.current.needs
private val CtomallNeedsInk: Color
    @Composable @ReadOnlyComposable get() = LocalCtomallPalette.current.needsInk
private val CtomallChatBg: Color
    @Composable @ReadOnlyComposable get() = LocalCtomallPalette.current.chatBg
private val CtomallBubbleOut: Color
    @Composable @ReadOnlyComposable get() = LocalCtomallPalette.current.bubbleOut

private val ctomallAvatarPalette = listOf(
    listOf(Color(0xFF2B6D58), Color(0xFF174A3B)),
    listOf(Color(0xFFB58849), Color(0xFF8E6832)),
    listOf(Color(0xFFA95D43), Color(0xFF864432)),
    listOf(Color(0xFF497484), Color(0xFF315666)),
    listOf(Color(0xFF788346), Color(0xFF596531)),
    listOf(Color(0xFF765A71), Color(0xFF584252))
)

private fun ctomallAvatarBrush(jid: String): Brush {
    val colors = ctomallAvatarPalette[kotlin.math.abs(jid.hashCode()) % ctomallAvatarPalette.size]
    return Brush.linearGradient(colors)
}

/** H5 `.chat-scroll` 160dp tile doodle pattern, redrawn with Compose vector strokes. */
@Composable
private fun Modifier.ctomallChatPattern(): Modifier {
    val palette = LocalCtomallPalette.current
    return Modifier.drawBehind {
    drawRect(palette.chatBg)
    val tile = 160.dp.toPx()
    val width = 1.4.dp.toPx()
    val ink = Color(0x14007A60)
    val stroke = Stroke(width = width, cap = StrokeCap.Round)
    val cols = (size.width / tile).toInt() + 1
    val rows = (size.height / tile).toInt() + 1
    for (row in 0 until rows) {
        for (col in 0 until cols) {
            val ox = col * tile
            val oy = row * tile
            fun pt(x: Float, y: Float) = Offset(ox + x.dp.toPx(), oy + y.dp.toPx())
            drawLine(ink, pt(18f, 28f), pt(28f, 28f), width, StrokeCap.Round)
            drawLine(ink, pt(23f, 23f), pt(23f, 33f), width, StrokeCap.Round)
            drawCircle(ink, 5.dp.toPx(), pt(66f, 22f), style = stroke)
            val wave = Path().apply {
                val s = pt(104f, 24f)
                moveTo(s.x, s.y)
                val c1 = pt(109f, 24f); val c2 = pt(109f, 32f); val e = pt(114f, 32f)
                cubicTo(c1.x, c1.y, c2.x, c2.y, e.x, e.y)
                val d1 = pt(119f, 32f); val d2 = pt(119f, 24f); val f = pt(124f, 24f)
                cubicTo(d1.x, d1.y, d2.x, d2.y, f.x, f.y)
            }
            drawPath(wave, ink, style = stroke)
            drawLine(ink, pt(132f, 52f), pt(140f, 60f), width, StrokeCap.Round)
            drawLine(ink, pt(140f, 52f), pt(132f, 60f), width, StrokeCap.Round)
            val wave2 = Path().apply {
                val s = pt(28f, 82f); moveTo(s.x, s.y)
                val c1 = pt(36f, 70f); val c2 = pt(46f, 90f); val e = pt(54f, 80f)
                cubicTo(c1.x, c1.y, c2.x, c2.y, e.x, e.y)
            }
            drawPath(wave2, ink, style = stroke)
            drawCircle(ink, 3.dp.toPx(), pt(92f, 82f), style = stroke)
            val bubble = Path().apply {
                val a = pt(116f, 74f); moveTo(a.x, a.y)
                val b = pt(130f, 74f); lineTo(b.x, b.y)
                val c = pt(130f, 84f); lineTo(c.x, c.y)
                val d = pt(122f, 84f); lineTo(d.x, d.y)
                val e = pt(118f, 88f); lineTo(e.x, e.y)
                val f = pt(118f, 84f); lineTo(f.x, f.y)
                val g = pt(116f, 84f); lineTo(g.x, g.y); close()
            }
            drawPath(bubble, ink, style = stroke)
            val chevron = Path().apply {
                val a = pt(18f, 128f); moveTo(a.x, a.y)
                val b = pt(26f, 132f); lineTo(b.x, b.y)
                val c = pt(18f, 136f); lineTo(c.x, c.y)
            }
            drawPath(chevron, ink, style = stroke)
            drawCircle(ink, 5.dp.toPx(), pt(62f, 128f), style = stroke)
            val arch = Path().apply {
                val a = pt(122f, 126f); moveTo(a.x, a.y)
                val c1 = pt(122f, 121f); val c2 = pt(126f, 118f); val e = pt(130f, 118f)
                cubicTo(c1.x, c1.y, c2.x, c2.y, e.x, e.y)
                val d1 = pt(134f, 118f); val d2 = pt(138f, 121f); val f = pt(138f, 126f)
                cubicTo(d1.x, d1.y, d2.x, d2.y, f.x, f.y)
            }
            drawPath(arch, ink, style = stroke)
        }
    }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        runCatching { LegacyUpgradeImport.runIfNeeded(applicationContext) }
        setContent {
            val dark = isSystemInDarkTheme()
            CompositionLocalProvider(
                LocalCtomallPalette provides if (dark) CtomallDarkPalette else CtomallLightPalette
            ) {
                val scheme = if (dark) {
                    darkColorScheme(
                        primary = CtomallGreen, onPrimary = Color.White,
                        primaryContainer = CtomallMint, onPrimaryContainer = CtomallDeep,
                        secondary = CtomallGreen, onSecondary = Color.White,
                        secondaryContainer = CtomallMint, onSecondaryContainer = CtomallDeep,
                        background = CtomallBg, onBackground = CtomallInk,
                        surface = CtomallSurface, onSurface = CtomallInk,
                        surfaceVariant = CtomallSoft, onSurfaceVariant = CtomallInk2,
                        outline = CtomallLine
                    )
                } else {
                    lightColorScheme(
                        primary = CtomallGreen, onPrimary = Color.White,
                        primaryContainer = CtomallMint, onPrimaryContainer = CtomallDeep,
                        secondary = CtomallGreen, onSecondary = Color.White,
                        secondaryContainer = CtomallMint, onSecondaryContainer = CtomallDeep,
                        background = CtomallBg, onBackground = CtomallInk,
                        surface = CtomallSurface, onSurface = CtomallInk,
                        surfaceVariant = CtomallSoft, onSurfaceVariant = CtomallInk2,
                        outline = CtomallLine
                    )
                }
                MaterialTheme(colorScheme = scheme) {
                    CtomallComposePreview()
                }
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

internal fun iosValidChatName(rawName: String?): String? {
    val cleaned = rawName?.trim().orEmpty()
    if (cleaned.isEmpty() || cleaned.equals("null", ignoreCase = true)) return null
    if (cleaned == "未命名会话" || cleaned == "未命名群聊") return null
    return cleaned
}

/** The bridge may return JSON null/blank for a chat name; never show "null"
 * or treat an opaque `@lid` id as a phone number. Use a readable fallback. */
internal fun iosReadableChatName(rawName: String?, jid: String): String {
    iosValidChatName(rawName)?.let { return it }
    val local = jid.substringBefore('@').substringBefore(':').trim()
    return when {
        local.isEmpty() -> "未命名会话"
        jid.endsWith("@g.us") -> "未命名群聊"
        jid.endsWith("@lid") -> "未命名会话"
        local.all { it.isDigit() } -> "+$local"
        else -> local
    }
}

internal object BridgeApi {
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
        val name = iosReadableChatName(
            if (o.isNull("name")) null else o.optString("name", ""),
            jid
        )
        return PreviewChat(
            jid = jid,
            name = name,
            lastText = if (o.isNull("lastText")) "" else o.optString("lastText", ""),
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
            }.let { ChatNameMemory.apply(context, it) }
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
                val chats = ChatNameMemory.apply(context, cached.chats)
                BridgeSnapshot(
                    online = false,
                    status = "",
                    linked = cached.linked,
                    mock = cached.mock,
                    chats = chats,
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
    WhatsAppIosShell()
}

@Composable
private fun H5BottomDock(current: String, pendingAi: Int, onPick: (String) -> Unit) {
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 14.dp, end = 14.dp, bottom = 12.dp)) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = CtomallSurface.copy(alpha = 0.97f),
            shadowElevation = 18.dp,
            border = BorderStroke(1.dp, Color(0x1A10241D))
        ) {
            Row(
                Modifier.fillMaxWidth().height(66.dp).padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockTabItem(current, "chats", "消息", Icons.Outlined.ChatBubbleOutline, onPick)
                DockTabItem(current, "calls", "通话", Icons.Outlined.Call, onPick)
                DockTabItem(current, "ai", "AI", Icons.Outlined.AutoAwesome, onPick, badge = pendingAi)
                DockTabItem(current, "leads", "客户", Icons.Outlined.PeopleOutline, onPick)
                DockTabItem(current, "me", "我的", Icons.Outlined.PersonOutline, onPick)
            }
        }
    }
}

@Composable
private fun RowScope.DockTabItem(
    current: String,
    id: String,
    label: String,
    icon: ImageVector,
    onPick: (String) -> Unit,
    badge: Int = 0
) {
    val selected = current == id
    Surface(
        onClick = { onPick(id) },
        shape = RoundedCornerShape(21.dp),
        color = if (selected) CtomallInk else Color.Transparent,
        modifier = Modifier.weight(1f).height(52.dp)
    ) {
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(Modifier.width(28.dp).height(24.dp), contentAlignment = Alignment.Center) {
                Icon(
                    icon, contentDescription = null,
                    tint = if (selected) Color(0xFFF3FAF5) else CtomallInk3,
                    modifier = Modifier.size(21.dp)
                )
                if (badge > 0) {
                    Box(
                        Modifier.align(Alignment.TopEnd).offset(x = 2.dp, y = (-3).dp)
                            .height(16.dp).defaultMinSize(minWidth = 16.dp).clip(CircleShape)
                            .background(CtomallNeeds),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (badge > 99) "99+" else "$badge",
                            color = Color(0xFFFEF7EF), fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(3.dp))
            Text(
                label, color = if (selected) Color(0xFFF3FAF5) else CtomallInk3,
                fontSize = 10.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun H5PlaceholderScreen(eyebrow: String, title: String, subtitle: String) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ScreenTitle(eyebrow, title, subtitle)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CtomallSurface,
            border = BorderStroke(1.dp, CtomallLine),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("原生页面尚未迁入", color = CtomallInk, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    "这里只保留 H5 的底部导航位置与视觉；不会用演示数据冒充这个页面。",
                    color = CtomallInk3, fontSize = 12.sp, lineHeight = 18.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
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
    onOpen: (PreviewChat) -> Unit,
    onOpenAi: () -> Unit,
    onOpenProfile: () -> Unit
) {
    val snap = snapshot
    val online = snap?.online == true
    val cached = snap?.fromCache == true
    val bridgeConnected = snap != null && (online || cached)
    val usingBridge = bridgeConnected && snap!!.chats.isNotEmpty()
    val chats = if (bridgeConnected) snap!!.chats else demoChats
    val context = LocalContext.current
    val pendingDrafts = PreviewAiReceiptStore.list(context).count { it.decision == "pending" }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var searching by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val sectionMeta = if (cached) {
        "本地缓存 · ${snap!!.chats.size} 个会话 · ${clock(snap.cacheAt)}"
    } else if (bridgeConnected) {
        "桥内数据 · ${snap!!.chats.size} 个会话"
    } else {
        "演示列表 · 未连接"
    }
    val rowTag = when {
        !bridgeConnected -> "演示"
        snap?.mock == true -> "QA Mock"
        snap?.linked != true -> "seed"
        cached -> "本地缓存"
        else -> "桥内"
    }
    if (searching) {
        ChatSearchScreen(
            chats = chats, rowTag = rowTag, query = searchQuery,
            onQueryChange = { searchQuery = it },
            onClose = { searching = false; searchQuery = "" },
            onOpen = onOpen
        )
        return
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 18.dp)
    ) {
        item { InboxTopBar(onOpenProfile, onOpenSearch = { searching = true; searchQuery = "" }) }
        item { Spacer(Modifier.height(18.dp)) }
        item {
            InboxHero(pendingDrafts, chats.size, onOpenAi) {
                scope.launch {
                    val last = (listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0)
                    listState.animateScrollToItem(8.coerceAtMost(last))
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
        item { InboxFilterRail() }
        item { Spacer(Modifier.height(6.dp)) }
        item { InboxBridgeLine(snapshot, loading, onRefresh) }
        item { SectionHeading("会话", sectionMeta) }
        items(chats, key = { it.jid }) { chat ->
            ChatRow(chat = chat, tag = rowTag, onOpen = { onOpen(chat) })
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
                    modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun InboxTopBar(onOpenProfile: () -> Unit, onOpenSearch: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(shape = RoundedCornerShape(11.dp), color = CtomallInk, modifier = Modifier.size(32.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Outlined.ChatBubbleOutline, contentDescription = null,
                    tint = Color(0xFFEFF8F1), modifier = Modifier.size(21.dp)
                )
            }
        }
        Spacer(Modifier.width(7.dp))
        Text(
            "Ctomall", color = CtomallInk, fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.8).sp
        )
        Spacer(Modifier.width(5.dp))
        Surface(shape = RoundedCornerShape(6.dp), color = CtomallMint) {
            Text(
                "AI", color = CtomallDeep, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                letterSpacing = 0.3.sp, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
            )
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onOpenSearch, modifier = Modifier.size(40.dp)) {
            Icon(Icons.Outlined.Search, contentDescription = "搜索会话", tint = CtomallInk2, modifier = Modifier.size(22.dp))
        }
        Surface(onClick = onOpenProfile, shape = CircleShape, color = CtomallDeep, modifier = Modifier.size(32.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text("M", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun InboxHero(pendingDrafts: Int, chatsCount: Int, onOpenAi: () -> Unit, onShowChats: () -> Unit) {
    val date = SimpleDateFormat("M月d日 · EEEE", Locale.CHINA).format(Date())
    val greeting = when (java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)) {
        in 0..11 -> "上午好"
        in 12..17 -> "下午好"
        else -> "晚上好"
    }
    Column(Modifier.fillMaxWidth()) {
        Text(
            date, color = CtomallInk3, fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp
        )
        Spacer(Modifier.height(12.dp))
        val headline = buildAnnotatedString {
            if (pendingDrafts > 0) {
                withStyle(SpanStyle(color = CtomallNeeds)) { append(pendingDrafts.toString()) }
                append(" 条 AI 草稿，\n等你过目。")
            } else {
                append("今天的草稿已清空，\n接着跟进客户。")
            }
        }
        Text(
            headline, color = CtomallInk, fontSize = 34.sp, lineHeight = 39.sp,
            fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.0).sp
        )
        val subtitle = "$greeting。这里是本机 $chatsCount 个会话" +
            if (pendingDrafts > 0) "，还有 $pendingDrafts 条草稿等你过目。" else "，先看看客户消息。"
        Text(
            subtitle,
            color = CtomallInk2, fontSize = 14.sp, lineHeight = 22.sp,
            modifier = Modifier.padding(top = 12.dp)
        )
        Row(
            Modifier.fillMaxWidth().padding(top = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onOpenAi,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CtomallGreen, contentColor = Color.White),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 13.dp)
            ) { Text("打开审阅台  →", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(14.dp))
            Text(
                "查看 $chatsCount 个会话  →", color = CtomallDeep, fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onShowChats)
                    .padding(horizontal = 4.dp, vertical = 10.dp)
            )
        }
        Text(
            "AI 只起草，不替你发送。", color = CtomallInk3, fontSize = 11.sp,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
private fun InboxFilterRail() {
    val labels = listOf("全部", "未读", "高意向", "待确认", "已归档")
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        labels.forEachIndexed { index, label ->
            val active = index == 0
            Surface(
                shape = RoundedCornerShape(50),
                color = if (active) CtomallInk else CtomallSurface,
                border = if (active) null else BorderStroke(1.dp, CtomallLine)
            ) {
                Text(
                    label, color = if (active) CtomallSurface else CtomallInk2,
                    fontSize = 12.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 15.dp, vertical = 11.dp)
                )
            }
        }
    }
}

@Composable
private fun InboxBridgeLine(snapshot: BridgeSnapshot?, loading: Boolean, onRefresh: () -> Unit) {
    val online = snapshot?.online == true
    val mock = snapshot?.mock == true
    val cached = snapshot?.fromCache == true
    val dotColor = when {
        online && mock -> Color(0xFFB58A3A)
        online -> CtomallGreen
        cached -> Color(0xFFB58A3A)
        else -> CtomallInk3
    }
    val label = when {
        online && mock -> "QA Mock · 非真实账号 · linked=${snapshot?.linked == true}"
        online -> "桥接器在线 · ${snapshot?.status ?: ""} · linked=${snapshot?.linked == true}"
        cached && mock -> "QA Mock · 非真实账号 · 本地缓存"
        cached -> "桥暂不可用 · 显示本地缓存"
        loading -> "正在读取本机桥…"
        else -> "本机桥未连接"
    }
    val detail = when {
        online && mock -> "QA Mock 桥返回 linked=true 的测试数据；不是真实 WhatsApp 账号，也不是真实消息。"
        cached -> "读取失败：${snapshot?.error ?: "—"}。显示上次成功缓存 · 同步于 ${clock(snapshot?.cacheAt ?: 0L)}。"
        !online && !loading -> "在「我的」页点「启动本机桥」或连接 QA Mock，再点刷新。不会伪造登录。"
        else -> ""
    }
    Column(Modifier.fillMaxWidth().padding(top = 2.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(dotColor))
            Spacer(Modifier.width(6.dp))
            Text(
                label, color = if (online && !mock) CtomallDeep else CtomallInk2,
                fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            TextButton(
                onClick = onRefresh, enabled = !loading,
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                modifier = Modifier.height(30.dp)
            ) { Text(if (loading) "读取中…" else "刷新", color = CtomallDeep, fontSize = 11.sp) }
        }
        if (detail.isNotBlank()) {
            Text(
                detail, color = CtomallInk3, fontSize = 10.5.sp, lineHeight = 15.sp,
                modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 1.dp)
            )
        }
    }
}

@Composable
private fun SectionHeading(title: String, meta: String) {
    Row(
        Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = CtomallInk, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp)
        Spacer(Modifier.weight(1f))
        Text(meta, color = CtomallInk3, fontSize = 10.5.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ChatSearchScreen(
    chats: List<PreviewChat>,
    rowTag: String,
    query: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit,
    onOpen: (PreviewChat) -> Unit
) {
    BackHandler(onBack = onClose)
    val q = query.trim()
    val filtered = if (q.isEmpty()) chats else chats.filter {
        it.name.contains(q, ignoreCase = true) ||
            it.lastText.contains(q, ignoreCase = true) ||
            it.jid.contains(q, ignoreCase = true)
    }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 10.dp, end = 20.dp, top = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = "退出搜索", tint = CtomallInk)
            }
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("搜索会话和消息", color = CtomallInk3, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = CtomallInk3) },
                singleLine = true,
                shape = RoundedCornerShape(22.dp)
            )
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(CtomallLine))
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp)
        ) {
            item {
                SectionHeading(
                    "会话",
                    if (q.isEmpty()) "输入关键词" else "${filtered.size} 个结果"
                )
            }
            if (q.isEmpty()) {
                item {
                    Text(
                        "输入联系人名字或消息关键词。", color = CtomallInk3,
                        fontSize = 12.sp, lineHeight = 18.sp,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            } else if (filtered.isEmpty()) {
                item {
                    Text(
                        "没有匹配的会话或消息。", color = CtomallInk3,
                        fontSize = 12.sp, lineHeight = 18.sp,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            } else {
                items(filtered, key = { it.jid }) { chat ->
                    ChatRow(chat = chat, tag = rowTag, onOpen = { onOpen(chat) })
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
    Surface(shape = RoundedCornerShape(20.dp), color = CtomallMint) {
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
private fun ChatRow(chat: PreviewChat, tag: String, onOpen: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 11.dp, horizontal = 2.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                Modifier.size(46.dp).clip(CircleShape).background(ctomallAvatarBrush(chat.jid)),
                contentAlignment = Alignment.Center
            ) {
                Text(chat.name.take(1), color = Color(0xFFF2FAF4), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        chat.name, color = CtomallInk, fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                    )
                    Text(clock(chat.lastAt), color = CtomallInk3, fontSize = 10.5.sp)
                }
                Text(
                    chat.lastText.ifBlank { "（没有文本消息）" }, color = CtomallInk2,
                    fontSize = 12.sp, lineHeight = 17.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 3.dp)
                )
                Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (tag == "seed" || tag == "演示") CtomallSoft else CtomallMint
                    ) {
                        Text(
                            tag, color = if (tag == "seed" || tag == "演示") CtomallInk2 else CtomallDeep,
                            fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    if (chat.count > 0) {
                        Surface(shape = RoundedCornerShape(50), color = CtomallMint) {
                            Text(
                                "${chat.count} 条", color = CtomallDeep, fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().padding(start = 58.dp).height(1.dp).background(CtomallLine))
    }
}

@Composable
private fun ChatThreadScreen(chat: PreviewChat, onBack: () -> Unit, autoFlush: Boolean) {
    BackHandler(onBack = onBack)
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
            Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = "返回消息列表", tint = CtomallInk)
            }
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(ctomallAvatarBrush(chat.jid)),
                contentAlignment = Alignment.Center
            ) {
                Text(chat.name.take(1), color = Color(0xFFF2FAF4), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f).padding(start = 8.dp)) {
                Text(chat.name, color = CtomallInk, fontSize = 14.5.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    if (demo) "演示会话 · 未接本机桥"
                    else "本机桥线程 · ${chat.jid.take(22)}",
                    color = CtomallInk3, fontSize = 10.sp
                )
            }
            IconButton(onClick = { reload += 1 }, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Outlined.Refresh, contentDescription = "刷新消息", tint = CtomallInk2)
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(CtomallLine))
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
                Modifier.weight(1f).fillMaxWidth().ctomallChatPattern(),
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
                    shape = RoundedCornerShape(24.dp)
                )
                Spacer(Modifier.width(6.dp))
                Button(
                    onClick = { sendDraft() },
                    enabled = !sending && draft.isNotBlank(),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.padding(bottom = 4.dp).size(48.dp)
                ) {
                    if (sending) Text("…", fontSize = 14.sp)
                    else Icon(Icons.Outlined.Send, contentDescription = "发送", modifier = Modifier.size(20.dp))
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
    Surface(shape = RoundedCornerShape(18.dp), color = CtomallMint) {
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
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CtomallSurface),
        border = BorderStroke(1.dp, CtomallLine)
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
                shape = RoundedCornerShape(
                    topStart = if (message.fromMe) 16.dp else 5.dp,
                    topEnd = if (message.fromMe) 5.dp else 16.dp,
                    bottomStart = 16.dp, bottomEnd = 16.dp
                ),
                color = if (message.fromMe) CtomallBubbleOut else CtomallSurface,
                border = BorderStroke(1.dp, if (message.fromMe) Color(0x17006E50) else CtomallLine)
            ) {
                Text(
                    message.text.ifBlank { "[非文本消息]" },
                    Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
                    color = CtomallInk, fontSize = 13.5.sp, lineHeight = 20.sp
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
private fun ScreenTitle(eyebrow: String, title: String, subtitle: String? = null) {
    Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp)) {
        Text(
            eyebrow, color = CtomallInk3, fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold, letterSpacing = 1.1.sp
        )
        Text(
            title, color = CtomallInk, fontSize = 34.sp, lineHeight = 38.sp,
            fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.9).sp,
            modifier = Modifier.padding(top = 8.dp)
        )
        if (subtitle != null) {
            Text(
                subtitle, color = CtomallInk3, fontSize = 13.sp, lineHeight = 20.sp,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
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
        ScreenTitle("AI 审阅", "你点头，才算数。", "每次外部发送都会先停在这里。AI 只起草，不替你发送。")
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = if (cfg.apiKey.isBlank()) CtomallAmber else CtomallMint,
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
                    Text(aiError, color = CtomallNeeds, fontSize = 11.sp, lineHeight = 16.sp,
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
        "error" -> CtomallAmber to CtomallNeeds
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
                Text(r.error.take(180), color = CtomallNeeds, fontSize = 10.sp, lineHeight = 15.sp,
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
    Surface(shape = RoundedCornerShape(20.dp), color = CtomallMint) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Text("whatsapp-rust 桥接器", color = CtomallDeep, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp)
            Text("native: $nativeVersion", color = CtomallInk2, fontSize = 10.sp, lineHeight = 15.sp,
                modifier = Modifier.padding(top = 4.dp))
            Text("lib loaded: $loaded · 端口 8788（与主 App / QA Mock 二选一）", color = CtomallInk3, fontSize = 9.sp,
                modifier = Modifier.padding(top = 2.dp))
            if (!loaded) {
                Text("glassbridge .so 未加载；启动不会生效。", color = CtomallNeeds, fontSize = 10.sp,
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
    Surface(shape = RoundedCornerShape(20.dp), color = CtomallMint) {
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
private fun H5AccountCard(context: Context, mainPackage: Boolean) {
    val compactVersion = PreviewUpdater.currentVersionLabel(context).replace("-compose", "")
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CtomallSurface,
        border = BorderStroke(1.dp, CtomallLine),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.fillMaxWidth().padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(58.dp).clip(CircleShape)
                    .background(Brush.linearGradient(listOf(Color(0xFF2B6D58), Color(0xFF174A3B)))),
                contentAlignment = Alignment.Center
            ) { Text("M", color = Color(0xFFEEF8F1), fontSize = 18.sp, fontWeight = FontWeight.Bold) }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text("Ctomall", color = CtomallInk, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.4).sp)
                Text(
                    "${context.packageName} · $compactVersion",
                    color = CtomallInk3, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp),
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            Surface(shape = RoundedCornerShape(50), color = CtomallMint) {
                Text(
                    if (mainPackage) "原生主端" else "本地预览", color = CtomallDeep,
                    fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ProfileScreen(snapshot: BridgeSnapshot?, loading: Boolean, onRefresh: () -> Unit) {
    val context = LocalContext.current
    val mainPackage = context.packageName == "com.ctomall.ai"
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ScreenTitle("我的", "信任，要看得见。", "桥接器还活着吗？数据去哪了？AI 花了多少？都在这里。")
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            H5AccountCard(context, mainPackage)
            ProfileCard("签名", "与主 App 相同：RSA 3072，证书 SHA-256 f6163de8…d6a78a3（Android 界面不可见全文）")
            ProfileCard("构建", "Gradle 9.6.0 · Kotlin 2.3.21 · Compose BOM 2026.11.01 · Material3 1.6.0-alpha01")
            ProfileCard(
                "当前状态",
                if (mainPackage)
                    "Compose 原生主客户端 ${PreviewUpdater.currentVersionLabel(context)}（applicationId com.ctomall.ai）：已替换 WebView 入口；消息 / 线程 / 发送 / outbox / 缓存 / AI 审阅 / 运行回执 / OTA / Keystore；可启动内嵌 whatsapp-rust 桥并显示 QR 与真实 linked 状态。"
                else
                    "Compose 预览：消息 / 线程 / 发送 / outbox / 缓存 / AI 审阅 / 运行回执 / OTA / Keystore；可手动启动内嵌 whatsapp-rust 桥并在 qr 状态显示配对二维码（未扫码）。\nWebView 主 App 仍是当前官方 OTA 通道（v0.3.6 / code 10）。"
            )
            Surface(shape = RoundedCornerShape(20.dp), color = CtomallMint) {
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
                    "边界：Compose 原生主客户端 v0.8.17-compose（同 com.ctomall.ai 包名与签名，code 51；Android 原生 + iOS Liquid Glass 风格聊天外壳 + 暗色模式 + 页面转场 + 一键 GitHub OTA：可读更新摘要 / 返回自动刷新授权 / Haze 真实背景模糊（首页滚动时走无 HazeEffect/无阴影快路径，停止 400ms 恢复） + Inter 字体 + font_scale 1.3 大字体布局 + TalkBack 语义（Tab 选中/未读标签）+ 跟随系统 animator scale 的减弱动效 + 弹簧触感 + Dock 选中项 NAV-03 落槽回弹（scale/translation only） + 首页滚动离开顶部显示回到顶部圆钮，点按钮或再点聊天 tab 平滑回顶（NAV-03 再点回顶·库外推导；animator=0 瞬时） + 首页纯色背景/不透明搜索筛选以恢复滚动性能 + 滚动中 Dock/AI 按钮实色无阴影、落槽图层按需创建 + adjustResize + 桥接配对流程 + 空聊天名回退/本地名称记忆/WAL 只读恢复 + 多会话同名 wire name 防污染（保留旧记忆/最早存活名） + 线程顶栏头像/名称/IANA时区+UTC偏移/国家当地时间 + 线程顶栏与输入栏固定浅色实底玻璃（深色模式不再变黑） + 线程页渐变光晕/淡纹理/气泡细高光描边 + 白色胶囊五栏 Dock（聊天/通话/橙色渐变AI助手/联系人/我，图标+文字，固定浅色） + 发送 20 秒无回写标为未确认）；真实账号回归（用户已授权）：保留数据升级后真实历史与重连通过，但 glassbridge 0.2.0 原生发送路由不自洽（/api/session/send 为 404；/api/send、/api/quote 只回 ok 无 /api/messages 回写或 ACK），发送/ACK 仍阻塞，v1.0.0 暂缓；AI endpoint / model 与运行回执未加密，API key 用 Android Keystore AES-GCM；仅 QA Mock 模型验证；seed 不是真实 WhatsApp 消息。"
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
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CtomallSurface,
        border = BorderStroke(1.dp, CtomallLine)
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp)) {
            Text(title, color = CtomallInk3, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            Text(value, color = CtomallInk, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

// The WhatsApp-style shell owns navigation. These bridges keep the existing
// review desk and technical profile reachable without coupling them to the
// old H5 navigation chrome.
@Composable
internal fun LegacyAiPreviewScreen(
    snapshot: BridgeSnapshot?,
    selectedChat: PreviewChat?,
    onRefresh: () -> Unit
) {
    AiPreviewScreen(snapshot = snapshot, selectedChat = selectedChat, onRefresh = onRefresh)
}

@Composable
internal fun LegacyProfileScreen(
    snapshot: BridgeSnapshot?,
    loading: Boolean,
    onRefresh: () -> Unit
) {
    ProfileScreen(snapshot = snapshot, loading = loading, onRefresh = onRefresh)
}
