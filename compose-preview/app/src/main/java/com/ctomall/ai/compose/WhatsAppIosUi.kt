package com.ctomall.ai.compose

import android.app.Activity
import android.content.Context
import android.graphics.BitmapFactory
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.io.File

private val IosFontFamily = FontFamily(
    Font(R.font.inter_variable, weight = FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.inter_variable, weight = FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.inter_variable, weight = FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.inter_variable, weight = FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700)))
)

// iOS WhatsApp design reference: App Store screenshots for WhatsApp (iPhone,
// zh-CN, version 26.49.75, fetched 2026-12-20). These are hand-built Compose
// primitives; no Apple or WhatsApp assets are bundled.

@Immutable
private data class IosPalette(
    val green: Color,
    val greenDark: Color,
    val greenTint: Color,
    val ink: Color,
    val muted: Color,
    val secondary: Color,
    val background: Color,
    val grouped: Color,
    val control: Color,
    val separator: Color,
    val paper: Color,
    val outgoing: Color,
    val incoming: Color,
    val encryptBg: Color,
    val amber: Color,
    val amberInk: Color,
    val danger: Color,
    val blueTick: Color,
    val actionBlue: Color,
    val tabSelected: Color,
    val sheet: Color,
    val dateChip: Color,
    val patternInk: Color,
    val haze: HazeStyle,
    val sheen: Brush,
    val edge: Brush
)

private val IosLightPalette = IosPalette(
    green = Color(0xFF1FB65B),
    greenDark = Color(0xFF0B7C4D),
    greenTint = Color(0xFFD9FDD3),
    ink = Color(0xFF121613),
    muted = Color(0xFF8A8F93),
    secondary = Color(0xFF6C7378),
    background = Color(0xFFFEFEFD),
    grouped = Color(0xFFF2F2F6),
    control = Color(0xFFF0F1F2),
    separator = Color(0xFFE6E7E9),
    paper = Color(0xFFF2EBDD),
    outgoing = Color(0xFF2FAE67),
    incoming = Color(0xFFFFFEFB),
    encryptBg = Color(0xFFFFF4C4),
    amber = Color(0xFFFFF2D6),
    amberInk = Color(0xFF7A571A),
    danger = Color(0xFFD13A32),
    blueTick = Color(0xFF2D9CDB),
    actionBlue = Color(0xFF007AFF),
    tabSelected = Color(0xCCE5E5E2),
    sheet = Color(0xFFF8F8F7),
    dateChip = Color(0xE8FFFFFF),
    patternInk = Color(0x1D6D604D),
    haze = HazeStyle(
        backgroundColor = Color.Transparent,
        tints = listOf(HazeTint(Color(0x52FFFDF8))),
        blurRadius = 16.dp,
        noiseFactor = 0f,
        fallbackTint = HazeTint(Color(0xE6F7F5EF))
    ),
    sheen = Brush.verticalGradient(listOf(Color(0x3DFFFFFF), Color(0x00FFFFFF), Color(0x16FFFFFF))),
    edge = Brush.verticalGradient(listOf(Color(0xCCFFFFFF), Color(0x55FFFFFF), Color(0x24FFFFFF)))
)

// Dark palette follows the system. It is not a simple inversion: the paper
// stays slightly warm, message bubbles stay opaque, and glass uses a dark
// tint + restrained white rim so Haze still reads as a material on top of it.
private val IosDarkPalette = IosPalette(
    green = Color(0xFF2AC16C),
    greenDark = Color(0xFF62D999),
    greenTint = Color(0xFF1B4632),
    ink = Color(0xFFF0F3EF),
    muted = Color(0xFF929A94),
    secondary = Color(0xFFB3BBB6),
    background = Color(0xFF141916),
    grouped = Color(0xFF0C100D),
    control = Color(0xFF252B27),
    separator = Color(0xFF2D342F),
    paper = Color(0xFF17140F),
    outgoing = Color(0xFF1E7A52),
    incoming = Color(0xFF232724),
    encryptBg = Color(0xFF3A311A),
    amber = Color(0xFF3A2E18),
    amberInk = Color(0xFFF0D18A),
    danger = Color(0xFFFF7268),
    blueTick = Color(0xFF62BDF4),
    actionBlue = Color(0xFF58AFFF),
    tabSelected = Color(0xFF2B312D),
    sheet = Color(0xFF222724),
    dateChip = Color(0xE62B302C),
    patternInk = Color(0x30E8DFCD),
    haze = HazeStyle(
        backgroundColor = Color.Transparent,
        tints = listOf(HazeTint(Color(0x521A201C))),
        blurRadius = 16.dp,
        noiseFactor = 0f,
        fallbackTint = HazeTint(Color(0xE61B211D))
    ),
    sheen = Brush.verticalGradient(listOf(Color(0x2EFFFFFF), Color(0x00FFFFFF), Color(0x12FFFFFF))),
    edge = Brush.verticalGradient(listOf(Color(0x72FFFFFF), Color(0x30FFFFFF), Color(0x16FFFFFF)))
)

private val LocalIosPalette = staticCompositionLocalOf { IosLightPalette }

// Follow the platform animator scale (Accessibility > Remove animations and the
// developer animator scale). 0 means decorative motion is skipped entirely.
private val LocalIosMotionScale = compositionLocalOf { 1f }

private fun readIosMotionScale(context: Context): Float {
    val scale = Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f
    )
    return if (scale.isFinite()) scale.coerceIn(0f, 1f) else 1f
}

@Composable
private fun rememberIosMotionScale(): Float {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var scale by remember { mutableFloatStateOf(readIosMotionScale(context)) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                scale = readIosMotionScale(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    return scale
}

private val IosGreen: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.green
private val IosGreenDark: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.greenDark
private val IosGreenTint: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.greenTint
private val IosInk: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.ink
private val IosMuted: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.muted
private val IosSecondary: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.secondary
private val IosBackground: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.background
private val IosGrouped: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.grouped
private val IosControl: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.control
private val IosSeparator: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.separator
private val IosPaper: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.paper
private val IosOutgoing: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.outgoing
private val IosIncoming: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.incoming
private val IosEncryptBg: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.encryptBg
private val IosAmber: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.amber
private val IosAmberInk: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.amberInk
private val IosDanger: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.danger
private val IosBlueTick: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.blueTick
private val IosActionBlue: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.actionBlue
private val IosTabSelected: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.tabSelected
private val IosSheet: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.sheet
private val IosDateChip: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.dateChip
private val IosPatternInk: Color
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.patternInk

private val IosGlass = Color(0xCCFAF8F2)
private val IosGlassStrong = Color(0xE0FBF9F2)
private val IosGlassBorder = Color(0x99FFFFFF)
private val IosAvatarBlue = Color(0xFF6EA6D8)
private val IosAvatarPurple = Color(0xFF9D82B7)
private val IosAvatarTeal = Color(0xFF52AAA0)
private val IosAvatarOrange = Color(0xFFDC9464)
private val IosAvatarGreen = Color(0xFF86A558)
private val IosAvatarRose = Color(0xFFCB7D89)

// Haze draws the fallbackTint scrim when real blur is unavailable.
private val IosGlassHaze: HazeStyle
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.haze
private val IosGlassSheen: Brush
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.sheen
private val IosGlassEdge: Brush
    @Composable @ReadOnlyComposable get() = LocalIosPalette.current.edge

@Composable
private fun Modifier.iosGlass(hazeState: HazeState, shape: Shape, blurEnabled: Boolean = true): Modifier {
    val blurAllowed = blurEnabled
    val fallbackColor = IosGlassHaze.fallbackTint.color
    val base = if (blurAllowed) {
        this.shadow(2.dp, shape, clip = false)
            .clip(shape)
            .hazeEffect(hazeState, style = IosGlassHaze) {
                expandLayerBounds = false
            }
    } else {
        // Scrolling fast path: no HazeEffect node, no layered shadow; a flat
        // fallback tint keeps the bar legible until scrolling settles.
        this.clip(shape).background(fallbackColor, shape)
    }
    return base
        .background(IosGlassSheen, shape)
        .border(0.8.dp, IosGlassEdge, shape)
}

private val iosAvatarPalette = listOf(
    IosAvatarBlue, IosAvatarPurple, IosAvatarTeal, IosAvatarOrange, IosAvatarGreen, IosAvatarRose
)

private fun iosAvatarColor(jid: String): Color = when (jid) {
    "8613912345678@s.whatsapp.net" -> IosAvatarBlue
    "8613800138000@s.whatsapp.net" -> IosAvatarPurple
    "120363000000000001@g.us" -> IosAvatarGreen
    else -> iosAvatarPalette[Math.floorMod(jid.hashCode(), iosAvatarPalette.size)]
}

private fun iosInitials(name: String): String {
    val trimmed = name.trim().ifBlank { "?" }
    return if (trimmed.any { it.code > 0x2E80 }) trimmed.take(1) else {
        val words = trimmed.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.size >= 2) (words[0].take(1) + words[1].take(1)).uppercase(Locale.ROOT)
        else trimmed.take(2).uppercase(Locale.ROOT)
    }
}

private fun iosIsGroupJid(jid: String): Boolean = jid.endsWith("@g.us")

// These three conversations are the fixture written by the bridge's QA-only
// /api/demo/seed endpoint. They stay labeled even if the bridge is later linked,
// so fixture data can never pass as real WhatsApp messages.
private val iosQaSeedJids = setOf(
    "8613912345678@s.whatsapp.net",
    "8613800138000@s.whatsapp.net",
    "120363000000000001@g.us"
)

private fun iosIsSeedChat(chat: PreviewChat): Boolean = chat.jid in iosQaSeedJids

private fun iosListTime(ts: Long): String {
    if (ts <= 0L) return ""
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = ts }
    val sameDay = now.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
        now.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    val isYesterday = yesterday.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
        yesterday.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)
    return when {
        sameDay -> SimpleDateFormat("H:mm", Locale.getDefault()).format(Date(ts))
        isYesterday -> "昨天"
        now.get(Calendar.YEAR) == then.get(Calendar.YEAR) ->
            SimpleDateFormat("M月d日", Locale.CHINA).format(Date(ts))
        else -> SimpleDateFormat("yyyy/M/d", Locale.CHINA).format(Date(ts))
    }
}

private fun iosClock(ts: Long): String {
    if (ts <= 0L) return ""
    return SimpleDateFormat("H:mm", Locale.getDefault()).format(Date(ts))
}

private fun iosDayKey(ts: Long): String = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date(ts))

private fun iosDayLabel(ts: Long): String {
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

private data class IosBubbleShape(private val fromMe: Boolean) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val radius = with(density) { 22.dp.toPx() }
        val tailW = with(density) { 7.dp.toPx() }
        val tailH = with(density) { 8.dp.toPx() }
        val path = Path()
        val body = if (fromMe) {
            Rect(0f, 0f, size.width - tailW, size.height - tailH)
        } else {
            Rect(tailW, 0f, size.width, size.height - tailH)
        }
        path.addRoundRect(RoundRect(body, CornerRadius(radius)))
        if (fromMe) {
            path.moveTo(size.width - tailW - 1f, size.height - tailH - 1f)
            path.lineTo(size.width, size.height)
            path.lineTo(size.width - tailW, size.height - tailH)
        } else {
            path.moveTo(tailW + 1f, size.height - tailH - 1f)
            path.lineTo(0f, size.height)
            path.lineTo(tailW, size.height - tailH)
        }
        path.close()
        return Outline.Generic(path)
    }
}

private sealed interface IosOverlay {
    data class Thread(val chat: PreviewChat) : IosOverlay
    data object Search : IosOverlay
    data object NewChat : IosOverlay
    data object BridgeSetup : IosOverlay
    data object AiReview : IosOverlay
    data object Update : IosOverlay
    data object About : IosOverlay
}

@Composable
internal fun WhatsAppIosShell() {
    val context = LocalContext.current
    var snapshot by remember { mutableStateOf<BridgeSnapshot?>(null) }
    var loading by remember { mutableStateOf(true) }
    var refreshTick by remember { mutableStateOf(0) }
    var seenTick by remember { mutableStateOf(0) }
    var autoStartAttempted by remember { mutableStateOf(false) }
    var tab by rememberSaveable { mutableStateOf("chats") }
    var chatFilter by rememberSaveable { mutableStateOf("全部") }
    var stack by remember { mutableStateOf<List<IosOverlay>>(emptyList()) }
    var navForward by remember { mutableStateOf(true) }
    val top = stack.lastOrNull()
    val tabHaze = rememberHazeState()
    var chatsScrolling by remember { mutableStateOf(false) }
    var homeScrollTopTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(tab) {
        if (tab != "chats") chatsScrolling = false
    }

    LaunchedEffect(refreshTick) {
        loading = true
        while (true) {
            val next = BridgeApi.loadSnapshot(context)
            snapshot = next
            loading = false
            delay(if (next.online) 2500 else 5000)
        }
    }

    // Same embedded-bridge auto-start as v0.5.0. Do not touch port 8788 if it
    // already answers (the QA Mock or an already running bridge).
    LaunchedEffect(snapshot != null, loading, snapshot?.online) {
        if (autoStartAttempted || loading || snapshot == null) return@LaunchedEffect
        autoStartAttempted = true
        if (snapshot?.online == true) return@LaunchedEffect
        // WaNative's static initializer loads the 10MB glassbridge .so. Do that
        // on IO so cold start never blocks the main thread in System.loadLibrary.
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

    val unreadTotal = remember(snapshot, seenTick) {
        val s = snapshot
        if (s != null && (s.online || s.fromCache)) {
            s.chats.sumOf { WaSeenStore.unreadCount(context, it) }
        } else 0
    }

    fun push(overlay: IosOverlay) {
        navForward = true
        stack = stack + overlay
    }
    fun pop() {
        navForward = false
        if (stack.isNotEmpty()) stack = stack.dropLast(1)
    }
    fun openChat(chat: PreviewChat) {
        WaSeenStore.markSeen(context, chat.jid, chat.count)
        seenTick += 1
        push(IosOverlay.Thread(chat))
    }

    val darkTheme = isSystemInDarkTheme()
    val iosMotionScale = rememberIosMotionScale()
    val view = LocalView.current
    SideEffect {
        val activity = context as? Activity ?: return@SideEffect
        WindowCompat.getInsetsController(activity.window, view).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }

    BackHandler(enabled = stack.isNotEmpty() || tab != "chats") {
        if (stack.isNotEmpty()) pop() else tab = "chats"
    }

    CompositionLocalProvider(
        LocalIosMotionScale provides iosMotionScale,
        LocalIosPalette provides if (darkTheme) IosDarkPalette else IosLightPalette,
        LocalCtomallPalette provides if (darkTheme) CtomallDarkPalette else CtomallLightPalette,
        LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = IosFontFamily)
    ) {
    AnimatedContent(
        targetState = top,
        transitionSpec = {
            if (iosMotionScale <= 0f) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                val slideInMs = (300f * iosMotionScale).toInt().coerceAtLeast(1)
                val slideOutMs = (260f * iosMotionScale).toInt().coerceAtLeast(1)
                val fadeInMs = (180f * iosMotionScale).toInt().coerceAtLeast(1)
                val fadeOutMs = (160f * iosMotionScale).toInt().coerceAtLeast(1)
                if (navForward) {
                    (slideInHorizontally(animationSpec = tween(slideInMs), initialOffsetX = { it }) + fadeIn(tween(fadeInMs))) togetherWith
                        (slideOutHorizontally(animationSpec = tween(slideOutMs), targetOffsetX = { -it / 4 }) + fadeOut(tween(fadeOutMs)))
                } else {
                    (slideInHorizontally(animationSpec = tween(slideInMs), initialOffsetX = { -it / 4 }) + fadeIn(tween(fadeInMs))) togetherWith
                        (slideOutHorizontally(animationSpec = tween(slideOutMs), targetOffsetX = { it }) + fadeOut(tween(fadeOutMs)))
                }
            }
        },
        label = "iosPageStack"
    ) { route ->
    when (route) {
        null -> {
            Box(Modifier.fillMaxSize().background(IosBackground)) {
                val tabHazeSource = if (tab == "chats" && chatsScrolling) Modifier else Modifier.hazeSource(tabHaze)
                Box(Modifier.fillMaxSize().then(tabHazeSource)) {
                    when (tab) {
                        "chats" -> IosChatsHome(
                            snapshot = snapshot,
                            loading = loading,
                            filter = chatFilter,
                            onFilter = { chatFilter = it },
                            seenTick = seenTick,
                            onOpenChat = { openChat(it) },
                            onSearch = { push(IosOverlay.Search) },
                            onNewChat = { push(IosOverlay.NewChat) },
                            onUpdates = { tab = "updates" },
                            onBridge = { push(IosOverlay.BridgeSetup) },
                            onAi = { push(IosOverlay.AiReview) },
                            onRefresh = { refreshTick += 1 },
                            scrollTopTick = homeScrollTopTick,
                            onScrollChange = { chatsScrolling = it }
                        )
                        "updates" -> IosUpdatesScreen(onRefresh = { refreshTick += 1 })
                        "contacts" -> IosContactsScreen(onOpenBridge = { push(IosOverlay.BridgeSetup) })
                        "calls" -> IosCallsScreen(onOpenBridge = { push(IosOverlay.BridgeSetup) })
                        "settings" -> IosSettingsTabScreen(
                            snapshot = snapshot,
                            loading = loading,
                            onBridge = { push(IosOverlay.BridgeSetup) },
                            onAi = { push(IosOverlay.AiReview) },
                            onAbout = { push(IosOverlay.Update) },
                            onRefresh = { refreshTick += 1 }
                        )
                    }
                }
                IosBottomTabBar(
                    current = tab,
                    unreadTotal = unreadTotal,
                    scrolling = chatsScrolling,
                    modifier = Modifier.align(Alignment.BottomCenter),
                    onPick = { picked ->
                        when (picked) {
                            "ai" -> push(IosOverlay.AiReview)
                            "chats" -> {
                                val wasChatContext = tab == "chats" || tab == "updates"
                                tab = "chats"
                                if (wasChatContext) homeScrollTopTick += 1
                            }
                            else -> tab = picked
                        }
                    }
                )
            }
        }
        is IosOverlay.Thread -> {
            val live = snapshot?.chats?.firstOrNull { it.jid == route.chat.jid } ?: route.chat
            IosThreadScreen(
                chat = live,
                snapshot = snapshot,
                onBack = { pop() },
                onOpenBridge = { push(IosOverlay.BridgeSetup) },
                onSeen = {
                    WaSeenStore.markSeen(context, live.jid, live.count)
                    seenTick += 1
                }
            )
        }
        IosOverlay.Search -> IosSearchScreen(snapshot = snapshot, onBack = { pop() }, onOpen = { openChat(it) })
        IosOverlay.NewChat -> IosNewChatScreen(
            snapshot = snapshot, onBack = { pop() }, onOpen = { openChat(it) },
            onBridge = { push(IosOverlay.BridgeSetup) }
        )
        IosOverlay.BridgeSetup -> IosBridgeSetupScreen(
            snapshot = snapshot, onBack = { pop() }, onRefresh = { refreshTick += 1 }
        )
        IosOverlay.AiReview -> Column(
            Modifier.fillMaxSize().background(IosBackground).statusBarsPadding().navigationBarsPadding()
        ) {
            IosNavBar(title = "AI 审阅", onBack = { pop() })
            Box(Modifier.weight(1f).fillMaxWidth()) {
                LegacyAiPreviewScreen(snapshot = snapshot, selectedChat = null, onRefresh = { refreshTick += 1 })
            }
        }
        IosOverlay.Update -> IosUpdateScreen(
            onBack = { pop() },
            onDiagnostics = { push(IosOverlay.About) }
        )
        IosOverlay.About -> Column(
            Modifier.fillMaxSize().background(IosBackground).statusBarsPadding().navigationBarsPadding()
        ) {
            IosNavBar(title = "更新与诊断", onBack = { pop() })
            Box(Modifier.weight(1f).fillMaxWidth()) {
                LegacyProfileScreen(snapshot = snapshot, loading = loading, onRefresh = { refreshTick += 1 })
            }
        }
    }
    }
    }
}

@Composable
private fun IosBottomTabBar(
    current: String,
    unreadTotal: Int,
    scrolling: Boolean = false,
    modifier: Modifier = Modifier,
    onPick: (String) -> Unit
) {
    val shape = RoundedCornerShape(34.dp)
    Box(
        modifier = modifier.fillMaxWidth(0.84f)
            .navigationBarsPadding().padding(bottom = 9.dp)
    ) {
        // The reference dock is a bright white floating capsule. Keep it light in
        // both themes (same chrome family as the thread header/composer) so it
        // never falls back to a near-black Haze layer in dark mode.
        CompositionLocalProvider(LocalIosPalette provides IosLightPalette) {
            Box(
                Modifier.fillMaxWidth().height(72.dp)
                    .then(if (scrolling) Modifier else Modifier.shadow(10.dp, shape, clip = false))
                    .clip(shape)
                    .then(
                        if (scrolling) Modifier.background(Color(0xFFFCFCFA), shape)
                        else Modifier.background(
                            Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF6F8F4))),
                            shape
                        )
                    )
                    .border(0.8.dp, Color(0xEEFFFFFF), shape)
            )
            Row(
                Modifier.fillMaxWidth().height(72.dp).padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IosTabItem(current, "chats", "聊天", Icons.Outlined.ChatBubbleOutline, Icons.Filled.Chat, onPick, badge = unreadTotal)
                IosTabItem(current, "calls", "通话", Icons.Outlined.Call, Icons.Filled.Call, onPick)
                IosAiDockItem(scrolling = scrolling, onClick = { onPick("ai") })
                IosTabItem(current, "contacts", "联系人", Icons.Outlined.PeopleOutline, Icons.Filled.People, onPick)
                IosTabItem(current, "settings", "我", Icons.Outlined.PersonOutline, Icons.Filled.Person, onPick)
            }
        }
    }
}

// UI Motion · NAV-03 (弹球落槽) — 库外推导。The public library index only lists
// this motion; these are our tuned parameters, not the original video prompt.
// Animate transform only (scale/translation) on the newly selected Dock icon.
private object IosDockMotionSpec {
    const val settleStartScale = 0.86f
    const val settleLiftDp = 5f
    const val settleDamping = 0.48f
    const val settleStiffness = 560f
    const val pressScale = 0.90f
    const val pressDamping = 0.55f
    const val pressStiffness = 720f
}

@Composable
private fun RowScope.IosTabItem(
    current: String,
    id: String,
    label: String,
    iconOutlined: ImageVector,
    iconFilled: ImageVector,
    onPick: (String) -> Unit,
    badge: Int = 0
) {
    // Updates/status is reached from the chat home story ring; keep 聊天 as the
    // active dock item while that sub-screen is open.
    val selected = current == id || (id == "chats" && current == "updates")
    val motionScale = LocalIosMotionScale.current
    val settle = remember { Animatable(0f) }
    LaunchedEffect(selected, motionScale) {
        if (selected && motionScale > 0f) {
            settle.snapTo(0f)
            settle.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = IosDockMotionSpec.settleDamping,
                    stiffness = IosDockMotionSpec.settleStiffness
                )
            )
        } else {
            settle.snapTo(0f)
        }
    }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && motionScale > 0f) IosDockMotionSpec.pressScale else 1f,
        animationSpec = if (motionScale == 0f) snap() else spring(
            dampingRatio = IosDockMotionSpec.pressDamping,
            stiffness = IosDockMotionSpec.pressStiffness
        ),
        label = "iosTabScale"
    )
    val haptic = LocalHapticFeedback.current
    Box(
        Modifier.weight(1f).fillMaxHeight().clickable(
            interactionSource = interaction,
            indication = null,
            role = Role.Tab
        ) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onPick(id)
        }.semantics { this.selected = selected },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale }
        ) {
            val settleActive = selected && motionScale > 0f && settle.value != 1f
            Box(
                contentAlignment = Alignment.Center,
                modifier = if (settleActive) {
                    Modifier.graphicsLayer {
                        val progress = settle.value
                        val settleScale =
                            IosDockMotionSpec.settleStartScale +
                                (1f - IosDockMotionSpec.settleStartScale) * progress
                        scaleX = settleScale
                        scaleY = settleScale
                        translationY =
                            IosDockMotionSpec.settleLiftDp.dp.toPx() * (1f - progress)
                    }
                } else Modifier
            ) {
                Icon(
                    if (selected) iconFilled else iconOutlined,
                    contentDescription = null,
                    tint = if (selected) IosInk else IosMuted,
                    modifier = Modifier.size(25.dp)
                )
                if (badge > 0) {
                    Box(
                        Modifier.align(Alignment.TopEnd).offset(x = 7.dp, y = (-5).dp)
                            .heightIn(min = 17.dp).widthIn(min = 17.dp).clip(CircleShape)
                            .background(IosGreen).padding(horizontal = 4.dp)
                            .clearAndSetSemantics {
                                contentDescription = if (badge > 99) "超过 99 条未读" else "$badge 条未读"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (badge > 99) "99+" else badge.toString(),
                            color = Color(0xFFFFFEFA), fontSize = 10.sp, lineHeight = 11.sp,
                            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                            maxLines = 1, softWrap = false
                        )
                    }
                }
            }
            Spacer(Modifier.height(3.dp))
            Text(
                label, color = if (selected) IosInk else IosMuted,
                fontSize = 10.5.sp, lineHeight = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1, softWrap = false
            )
        }
    }
}

@Composable
private fun RowScope.IosAiDockItem(scrolling: Boolean = false, onClick: () -> Unit) {
    val motionScale = LocalIosMotionScale.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && motionScale > 0f) 0.92f else 1f,
        animationSpec = if (motionScale == 0f) snap() else spring(dampingRatio = 0.55f, stiffness = 720f),
        label = "iosAiDockScale"
    )
    val haptic = LocalHapticFeedback.current
    Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
        Surface(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
            shape = CircleShape,
            color = Color.Transparent,
            tonalElevation = 0.dp,
            shadowElevation = if (scrolling) 0.dp else 8.dp,
            border = BorderStroke(1.dp, Color(0x66FFFFFF)),
            modifier = Modifier.size(56.dp).offset(y = (-13).dp)
                .graphicsLayer { scaleX = scale; scaleY = scale }
        ) {
            Box(
                Modifier.fillMaxSize().then(
                    if (scrolling) Modifier.background(Color(0xFFF7A84A), CircleShape)
                    else Modifier.background(
                        Brush.verticalGradient(listOf(Color(0xFFFFC26C), Color(0xFFF29A3C))),
                        CircleShape
                    )
                ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.AutoAwesome,
                    contentDescription = "AI 助手",
                    tint = Color(0xFFFFFCF7),
                    modifier = Modifier.size(27.dp)
                )
            }
        }
    }
}
@Composable
private fun IosCircleButton(
    icon: ImageVector,
    desc: String,
    background: Color = IosControl,
    tint: Color = IosInk,
    size: Int = 38,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        shape = CircleShape, color = background,
        modifier = Modifier.size(size.dp).semantics { role = Role.Button }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = desc, tint = tint, modifier = Modifier.size((size - 15).dp))
        }
    }
}

@Composable
private fun Modifier.iosHomeBackdrop(): Modifier {
    val top = IosBackground
    val bottom = IosGrouped
    return drawBehind {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(top, bottom),
                startY = 0f,
                endY = size.height
            )
        )
    }
}

@Composable
private fun IosChatsHome(
    snapshot: BridgeSnapshot?,
    loading: Boolean,
    filter: String,
    onFilter: (String) -> Unit,
    seenTick: Int,
    onOpenChat: (PreviewChat) -> Unit,
    onSearch: () -> Unit,
    onNewChat: () -> Unit,
    onUpdates: () -> Unit,
    onBridge: () -> Unit,
    onAi: () -> Unit,
    onRefresh: () -> Unit,
    scrollTopTick: Int = 0,
    onScrollChange: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val motionScale = LocalIosMotionScale.current
    val scope = rememberCoroutineScope()
    fun scrollHomeToTop() {
        scope.launch {
            if (motionScale > 0f) listState.animateScrollToItem(0) else listState.scrollToItem(0)
        }
    }
    LaunchedEffect(scrollTopTick) {
        if (scrollTopTick > 0) {
            if (motionScale > 0f) listState.animateScrollToItem(0) else listState.scrollToItem(0)
        }
    }
    val showScrollTop by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }.collectLatest { scrolling ->
            if (scrolling) {
                onScrollChange(true)
            } else {
                delay(400)
                onScrollChange(false)
            }
        }
    }
    DisposableEffect(listState) {
        onDispose { onScrollChange(false) }
    }
    var sheetOpen by remember { mutableStateOf(false) }
    var filterSheetOpen by remember { mutableStateOf(false) }
    val snap = snapshot
    val reachable = snap != null && (snap.online || snap.fromCache)
    val allChats = if (reachable) snap!!.chats.sortedByDescending { it.lastAt } else emptyList()
    val withUnread = remember(allChats, seenTick) {
        allChats.map { it to WaSeenStore.unreadCount(context, it) }
    }
    val filtered = when (filter) {
        "未读" -> withUnread.filter { it.second > 0 }
        "群组" -> withUnread.filter { iosIsGroupJid(it.first.jid) }
        else -> withUnread
    }
    val seedCount = allChats.count(::iosIsSeedChat)
    val seedLike = allChats.isNotEmpty() && (snap?.mock == true || snap?.linked != true || seedCount > 0)
    val showSeed = reachable && allChats.isNotEmpty() && seedLike
    val showCache = snap?.fromCache == true
    val showMock = snap?.mock == true

    Box(Modifier.fillMaxSize().background(IosBackground)) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp).height(46.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IosCircleButton(Icons.Outlined.MoreHoriz, "更多选项", size = 40) { sheetOpen = true }
                Text(
                    "聊天", color = IosInk, fontSize = 23.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp,
                    textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
                )
                IosCircleButton(
                    Icons.Outlined.Add, "新聊天", background = IosGreen, tint = Color(0xFFF9FFFA), size = 40
                ) { onNewChat() }
            }
            Row(
                Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 9.dp, bottom = 12.dp),
                verticalAlignment = Alignment.Top
            ) {
                IosStatusItem("我的状态", plus = true, onClick = onUpdates) {
                    IosStoryBubble("我", IosControl, IosSecondary)
                }
                Spacer(Modifier.width(18.dp))
                IosStatusItem("本机桥", onClick = onBridge) {
                    IosStoryBubble("桥", IosBackground, IosGreenDark, ring = true)
                }
            }
            Surface(
                onClick = onSearch, shape = RoundedCornerShape(22.dp),
                color = IosBackground,
                border = BorderStroke(0.8.dp, IosSeparator.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(44.dp)
                    .semantics { role = Role.Button }
            ) {
                Row(Modifier.fillMaxSize().padding(start = 13.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Search, contentDescription = "搜索", tint = IosSecondary, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "搜索或向 AI 提问", color = IosMuted, fontSize = 15.5.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Surface(shape = RoundedCornerShape(50), color = IosGreenTint) {
                        Row(
                            Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = IosGreenDark, modifier = Modifier.size(11.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("AI", color = IosGreenDark, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("全部", "未读").forEach { label ->
                    val selected = label == filter
                    Surface(
                        onClick = { onFilter(label) },
                        modifier = Modifier.semantics {
                            this.selected = selected
                            role = Role.Button
                        },
                        shape = RoundedCornerShape(50),
                        color = if (selected) IosInk else IosBackground,
                        border = if (selected) null else BorderStroke(0.8.dp, IosSeparator.copy(alpha = 0.55f))
                    ) {
                        Text(
                            label, color = if (selected) IosBackground else IosSecondary,
                            fontSize = 14.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                }
                Spacer(Modifier.weight(1f))
                Surface(
                    onClick = { filterSheetOpen = true },
                    shape = RoundedCornerShape(50), color = IosBackground,
                    border = BorderStroke(0.8.dp, IosSeparator.copy(alpha = 0.55f)),
                    modifier = Modifier.semantics { role = Role.Button }
                ) {
                    Box {
                        Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.FilterList, contentDescription = "筛选", tint = IosSecondary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(filtered.size.toString(), color = IosSecondary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                        }
                        if (withUnread.any { it.second > 0 }) {
                            Box(
                                Modifier.align(Alignment.TopEnd).offset(x = (-3).dp, y = 0.dp).size(7.dp)
                                    .clip(CircleShape).background(IosGreen)
                            )
                        }
                    }
                }
            }

            if (showCache) {
                IosHintStrip(
                    "桥暂不可用，显示本地缓存 · 同步于 ${iosClock(snap?.cacheAt ?: 0L)}",
                    IosAmber, IosAmberInk, "刷新", onRefresh
                )
            }
            if (showSeed) {
                val text = when {
                    showMock -> "QA Mock · 非真实账号 · 仅测试数据"
                    snap?.linked != true -> "未关联设备 · 以下为桥内测试数据，不是真实 WhatsApp 消息"
                    else -> "含 $seedCount 个 QA seed 回放会话 · 不是真实 WhatsApp 消息"
                }
                IosHintStrip(text, IosEncryptBg, IosAmberInk, if (snap?.linked == true) "桥接" else "关联", onBridge)
            }
            if (!reachable && !loading) {
                IosHintStrip("本机桥未启动 · 启动后可查看二维码并关联设备", IosAmber, IosAmberInk, "启动", onBridge)
            }

            Box(Modifier.weight(1f).fillMaxWidth()) {
                when {
                    loading && snap == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = IosGreen, strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
                    }
                    !reachable -> IosEmptyState(
                        "还没有聊天",
                        "启动内嵌的 whatsapp-rust 桥并关联设备，聊天会出现在这里。不会用演示会话冒充真实消息。",
                        "关联设备", onBridge
                    )
                    filtered.isEmpty() -> IosEmptyState(
                        title = if (allChats.isEmpty()) "没有聊天" else "没有符合条件的聊天",
                        body = when {
                            allChats.isEmpty() -> "已连接本机桥，但 /api/chats 没有返回会话。关联设备并完成同步后再看看。"
                            filter == "未读" -> "所有聊天都已查看。"
                            filter == "群组" -> "还没有群组聊天。"
                            else -> "换个筛选条件试试。"
                        },
                        action = if (allChats.isEmpty()) "关联设备" else "查看全部",
                        onAction = if (allChats.isEmpty()) onBridge else { { onFilter("全部") } }
                    )
                    else -> LazyColumn(Modifier.fillMaxSize(), state = listState) {
                        items(filtered, key = { it.first.jid }) { pair ->
                            IosChatRow(
                                chat = pair.first, unread = pair.second,
                                seed = iosIsSeedChat(pair.first),
                                onClick = { onOpenChat(pair.first) }
                            )
                        }
                        item(key = "e2e-footer") {
                            Row(
                                Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 15.dp, bottom = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.Lock, contentDescription = null, tint = IosMuted, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("你的个人消息已进行", color = IosMuted, fontSize = 11.5.sp)
                                Text("端到端加密", color = IosGreenDark, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        item { Spacer(Modifier.height(96.dp)) }
                    }
                }
            }
        }
        if (showScrollTop) {
            Box(
                Modifier.align(Alignment.BottomEnd).navigationBarsPadding()
                    .padding(end = 18.dp, bottom = 104.dp)
            ) {
                IosCircleButton(
                    Icons.Filled.ArrowUpward, "回到顶部",
                    background = IosInk, tint = IosBackground,
                    size = 40, onClick = { scrollHomeToTop() }
                )
            }
        }
        if (sheetOpen) {
            IosActionSheet(
                actions = listOf(
                    "搜索聊天" to onSearch,
                    "AI 审阅" to onAi,
                    "关联设备" to onBridge,
                    "刷新聊天" to onRefresh
                ),
                onDismiss = { sheetOpen = false }
            )
        }
        if (filterSheetOpen) {
            IosActionSheet(
                actions = listOf(
                    "全部" to { onFilter("全部") },
                    "未读" to { onFilter("未读") },
                    "群组" to { onFilter("群组") }
                ),
                onDismiss = { filterSheetOpen = false }
            )
        }
    }
}

@Composable
private fun IosStatusItem(
    label: String,
    plus: Boolean = false,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        Modifier.widthIn(min = 56.dp).clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(50.dp), contentAlignment = Alignment.Center) {
            content()
            if (plus) {
                Box(
                    Modifier.align(Alignment.BottomEnd).offset(x = (-1).dp, y = (-1).dp)
                        .size(18.dp).clip(CircleShape).background(IosGreen)
                        .border(2.dp, IosBackground, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = IosSecondary, fontSize = 11.5.sp, maxLines = 1)
    }
}

@Composable
private fun IosStoryBubble(text: String, background: Color, foreground: Color, ring: Boolean = false) {
    Box(
        Modifier.size(48.dp).clip(CircleShape).background(if (ring) IosGreen else background)
            .padding(if (ring) 2.5.dp else 0.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.fillMaxSize().clip(CircleShape).background(background),
            contentAlignment = Alignment.Center
        ) {
            Text(text, color = foreground, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun IosHintStrip(
    text: String,
    background: Color,
    foreground: Color,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Surface(
        color = background, shape = RoundedCornerShape(18.dp),
        border = BorderStroke(0.8.dp, foreground.copy(alpha = 0.10f)),
        modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 4.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 11.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.AutoAwesome, contentDescription = null,
                tint = foreground.copy(alpha = 0.78f), modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text, color = foreground, fontSize = 12.2.sp, lineHeight = 17.sp,
                fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f)
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.width(6.dp))
                Surface(
                    onClick = onAction, shape = RoundedCornerShape(50),
                    color = foreground.copy(alpha = 0.10f)
                ) {
                    Text(
                        actionLabel, color = foreground, fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun IosChatRow(chat: PreviewChat, unread: Int, seed: Boolean, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 14.dp, top = 10.dp, bottom = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IosAvatar(chat, 46)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        chat.name, color = IosInk, fontSize = 16.5.sp, fontWeight = FontWeight.SemiBold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                    )
                    if (seed) {
                        Spacer(Modifier.width(6.dp))
                        Surface(shape = RoundedCornerShape(4.dp), color = IosControl) {
                            Text(
                                "seed", color = IosMuted, fontSize = 9.5.sp, fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        iosListTime(chat.lastAt),
                        color = if (unread > 0) IosGreenDark else IosMuted,
                        fontSize = 12.5.sp
                    )
                }
                Row(Modifier.padding(top = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        chat.lastText.ifBlank { "没有文本预览" },
                        color = if (unread > 0) IosSecondary else IosMuted,
                        fontSize = 14.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (unread > 0) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier.heightIn(min = 21.dp).widthIn(min = 21.dp).clip(CircleShape)
                                .background(IosGreen).padding(horizontal = 5.dp)
                                .clearAndSetSemantics {
                                    contentDescription = if (unread > 99) "超过 99 条未读" else "$unread 条未读"
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (unread > 99) "99+" else unread.toString(),
                                color = Color(0xFFFFFEFA), fontSize = 11.5.sp, lineHeight = 14.sp,
                                fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                                maxLines = 1, softWrap = false
                            )
                        }
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().padding(start = 73.dp).height(0.7.dp).background(IosSeparator))
    }
}

@Composable
private fun IosAvatar(chat: PreviewChat, size: Int) {
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(iosAvatarColor(chat.jid))
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center
    ) {
        if (iosIsGroupJid(chat.jid)) {
            Icon(
                Icons.Filled.Groups, contentDescription = null, tint = Color(0xFFF7FBF9),
                modifier = Modifier.size((size * 0.5f).dp)
            )
        } else {
            Text(
                iosInitials(chat.name), color = Color(0xFFF8FCF9),
                fontSize = (size * 0.34f).sp, fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun IosEmptyState(title: String, body: String, action: String, onAction: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(start = 34.dp, end = 34.dp, bottom = 78.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(shape = CircleShape, color = IosControl, modifier = Modifier.size(82.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = IosGreenDark, modifier = Modifier.size(36.dp))
            }
        }
        Text(title, color = IosInk, fontSize = 21.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 18.dp))
        Text(body, color = IosMuted, fontSize = 15.sp, lineHeight = 21.sp, modifier = Modifier.padding(top = 8.dp), textAlign = TextAlign.Center)
        TextButton(onClick = onAction, modifier = Modifier.padding(top = 7.dp)) {
            Text(action, color = IosGreenDark, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun IosActionSheet(actions: List<Pair<String, () -> Unit>>, onDismiss: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            Modifier.fillMaxSize().background(Color(0x55000000)).clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp).navigationBarsPadding()
            ) {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(IosSheet)
                ) {
                    actions.forEachIndexed { index, (label, action) ->
                        if (index > 0) {
                            Box(Modifier.fillMaxWidth().padding(start = 16.dp).height(0.6.dp).background(IosSeparator))
                        }
                        Box(
                            Modifier.fillMaxWidth().height(56.dp).clickable(role = Role.Button) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDismiss()
                                action()
                            },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = IosActionBlue, fontSize = 19.sp)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(15.dp))
                        .background(IosSheet).clickable(role = Role.Button) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDismiss()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("取消", color = IosActionBlue, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun IosNavBar(title: String, onBack: () -> Unit, trailing: @Composable RowScope.() -> Unit = {}) {
    Box(Modifier.fillMaxWidth().height(46.dp)) {
        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart).size(46.dp)) {
            Icon(Icons.Outlined.ChevronLeft, contentDescription = "返回", tint = IosInk, modifier = Modifier.size(32.dp))
        }
        Text(
            title, color = IosInk, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.Center), maxLines = 1
        )
        Row(
            Modifier.align(Alignment.CenterEnd).padding(end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = trailing
        )
    }
}

@Composable
private fun IosCenteredTopBar(
    title: String,
    background: Color = IosBackground,
    left: @Composable () -> Unit = {},
    right: @Composable () -> Unit = {}
) {
    Row(
        Modifier.fillMaxWidth().background(background).statusBarsPadding().height(50.dp)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(42.dp), contentAlignment = Alignment.CenterStart) { left() }
        Text(
            title, color = IosInk, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center, maxLines = 1, modifier = Modifier.weight(1f)
        )
        Box(Modifier.size(42.dp), contentAlignment = Alignment.CenterEnd) { right() }
    }
}

@Composable
private fun IosUpdatesScreen(onRefresh: () -> Unit) {
    Column(Modifier.fillMaxSize().background(IosBackground)) {
        IosCenteredTopBar("更新", right = {
            IosCircleButton(Icons.Outlined.Refresh, "刷新", background = IosControl, size = 38) { onRefresh() }
        })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(56.dp), contentAlignment = Alignment.BottomEnd) {
                    Surface(shape = CircleShape, color = IosControl, modifier = Modifier.size(52.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.DonutLarge, contentDescription = null, tint = IosMuted, modifier = Modifier.size(26.dp))
                        }
                    }
                    Box(
                        Modifier.size(20.dp).clip(CircleShape).background(IosGreen)
                            .border(2.dp, IosBackground, CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Outlined.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp)) }
                }
                Column(Modifier.padding(start = 13.dp)) {
                    Text("我的状态", color = IosInk, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text("分享文字、照片或视频", color = IosMuted, fontSize = 14.5.sp, modifier = Modifier.padding(top = 2.dp))
                }
            }
            Box(Modifier.fillMaxWidth().padding(start = 69.dp).height(0.7.dp).background(IosSeparator))
            Text("状态", color = IosInk, fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 20.dp))
            Column(
                Modifier.fillMaxWidth().padding(top = 33.dp, bottom = 116.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(shape = CircleShape, color = IosControl, modifier = Modifier.size(76.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.DonutLarge, contentDescription = null, tint = IosMuted, modifier = Modifier.size(34.dp))
                    }
                }
                Text("还没有状态更新", color = IosInk, fontSize = 19.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 15.dp))
                Text(
                    "状态、频道与媒体发布尚未由本机桥提供接口。这里不会用演示内容填充。",
                    color = IosMuted, fontSize = 15.sp, lineHeight = 21.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 7.dp, start = 18.dp, end = 18.dp)
                )
            }
        }
    }
}

@Composable
private fun IosContactsScreen(onOpenBridge: () -> Unit) {
    Column(Modifier.fillMaxSize().background(IosBackground)) {
        IosCenteredTopBar("联系人")
        Column(
            Modifier.fillMaxSize().padding(start = 34.dp, end = 34.dp, bottom = 88.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(shape = CircleShape, color = IosControl, modifier = Modifier.size(84.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.PeopleOutline, contentDescription = null, tint = IosGreenDark, modifier = Modifier.size(36.dp))
                }
            }
            Text("还没有同步联系人", color = IosInk, fontSize = 21.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 17.dp))
            Text(
                "当前桥接口没有暴露联系人列表；先关联设备，再从聊天页查看已有会话。这里不会用演示联系人填充。",
                color = IosMuted, fontSize = 15.sp, lineHeight = 21.sp, textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 7.dp)
            )
            TextButton(onClick = onOpenBridge) { Text("查看本机桥", color = IosGreenDark, fontWeight = FontWeight.SemiBold) }
        }
    }
}

@Composable
private fun IosCallsScreen(onOpenBridge: () -> Unit) {
    Column(Modifier.fillMaxSize().background(IosBackground)) {
        IosCenteredTopBar("通话")
        Column(
            Modifier.fillMaxSize().padding(start = 34.dp, end = 34.dp, bottom = 88.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(shape = CircleShape, color = IosControl, modifier = Modifier.size(84.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Call, contentDescription = null, tint = IosGreenDark, modifier = Modifier.size(35.dp))
                }
            }
            Text("还没有通话记录", color = IosInk, fontSize = 21.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 17.dp))
            Text(
                "当前 whatsapp-rust 接入只返回聊天 / 消息；calls 能力没有接入，所以这里不伪造通话历史或摘要。",
                color = IosMuted, fontSize = 15.sp, lineHeight = 21.sp, textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 7.dp)
            )
            TextButton(onClick = onOpenBridge) { Text("查看本机桥", color = IosGreenDark, fontWeight = FontWeight.SemiBold) }
        }
    }
}

/**
 * `update.json.notes` is release Markdown. The OTA screen only needs a short
 * scannable summary: take bullets from the first meaningful section, strip
 * syntax, and drop asset/hash/version metadata that is already shown above.
 */
private fun iosOtaSummaryLines(notes: String, maxLines: Int = 5): List<String> {
    if (notes.isBlank()) return emptyList()
    val lines = notes.lines().map { it.trim() }
    val headings = lines.withIndex().filter { it.value.startsWith("## ") }
    val scopes = if (headings.isNotEmpty()) {
        headings.indices.map { index ->
            val start = headings[index].index + 1
            val end = if (index + 1 < headings.size) headings[index + 1].index else lines.size
            lines.subList(start, end)
        }
    } else {
        listOf(lines)
    }
    val metadata = listOf(".apk", "sha-256", "applicationid", "github release")
    for (scope in scopes) {
        val bullets = scope.mapNotNull { raw ->
            if (!raw.startsWith("- ") && !raw.startsWith("* ")) return@mapNotNull null
            var clean = raw.removePrefix("- ").removePrefix("* ").trim()
            clean = clean.replace("`", "").replace("**", "")
            clean = Regex("\\[([^\\]]+)\\]\\([^)]+\\)").replace(clean, "$1")
            clean = clean.replace(Regex("\\s+"), " ").trim()
            val lower = clean.lowercase(Locale.ROOT)
            if (clean.isEmpty() || metadata.any { lower.contains(it) }) return@mapNotNull null
            if (clean.length > 150) clean.take(147).trimEnd() + "…" else clean
        }
        if (bullets.isNotEmpty()) return bullets.take(maxLines)
    }
    val fallback = lines
        .filter { it.isNotBlank() && !it.startsWith("#") }
        .joinToString(" ")
        .replace("`", "")
        .replace("**", "")
        .replace(Regex("\\s+"), " ")
        .trim()
    return if (fallback.isBlank()) emptyList() else listOf(fallback.take(240))
}

@Composable
private fun IosUpdateScreen(onBack: () -> Unit, onDiagnostics: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(true) }
    var tick by remember { mutableStateOf(0) }
    var manifest by remember { mutableStateOf<PreviewUpdateManifest?>(null) }
    var latestManifest by remember { mutableStateOf<PreviewUpdateManifest?>(null) }
    var checkError by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var stage by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var preparedPath by remember { mutableStateOf("") }
    var canInstall by remember { mutableStateOf(PreviewUpdater.canInstall(context)) }
    val manifestUrl = remember { PreviewOtaConfig.manifestUrl(context) }
    val currentLabel = PreviewUpdater.currentVersionLabel(context)
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canInstall = PreviewUpdater.canInstall(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(tick) {
        checking = true
        checkError = ""
        when (val result = PreviewUpdater.check(context, manifestUrl)) {
            is PreviewUpdateCheck.Available -> {
                manifest = result.manifest
                latestManifest = result.manifest
                message = ""
                preparedPath = ""
            }
            is PreviewUpdateCheck.Latest -> {
                manifest = null
                latestManifest = result.manifest
            }
            is PreviewUpdateCheck.Failed -> checkError = result.error
        }
        checking = false
        canInstall = PreviewUpdater.canInstall(context)
    }

    fun beginUpgrade() {
        val m = manifest ?: return
        if (busy) return
        busy = true
        checkError = ""
        message = ""
        val cached = preparedPath
        if (cached.isBlank()) stage = "正在从 GitHub 下载 ${m.versionName}…"
        scope.launch {
            val result = if (cached.isNotBlank()) {
                PreviewDownloadResult(true, path = cached)
            } else {
                PreviewUpdater.download(context, m)
            }
            if (!result.ok) {
                checkError = "下载失败：${result.error}"
                busy = false
                stage = ""
                return@launch
            }
            preparedPath = result.path
            message = "下载完成，SHA-256 已校验（${result.bytes} bytes）"
            val allowed = PreviewUpdater.canInstall(context)
            canInstall = allowed
            if (!allowed) {
                stage = "需要允许本应用安装未知应用"
                message = "已下载并校验。允许后回到这里再点「继续安装」。"
                PreviewUpdater.openInstallPermission(context)
                busy = false
                return@launch
            }
            stage = "正在打开 Android 系统安装器…"
            runCatching { PreviewUpdater.install(context, File(result.path)) }
                .onFailure { checkError = "无法打开系统安装器：${it.message ?: it.javaClass.simpleName}" }
            busy = false
        }
    }

    Column(Modifier.fillMaxSize().background(IosGrouped).statusBarsPadding().navigationBarsPadding()) {
        IosNavBar(title = "在线升级", onBack = onBack, trailing = {
            TextButton(onClick = onDiagnostics) {
                Text("旧版诊断", color = IosActionBlue, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            IosSettingsSectionLabel("GitHub 在线升级")
            Surface(shape = RoundedCornerShape(18.dp), color = IosBackground, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = RoundedCornerShape(10.dp), color = IosGreen, modifier = Modifier.size(36.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Outlined.Refresh, contentDescription = null,
                                    tint = Color(0xFFF8FFFA), modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(Modifier.padding(start = 11.dp).weight(1f)) {
                            Text(
                                when {
                                    checking -> "正在检查…"
                                    manifest != null -> "发现新版本 ${manifest?.versionName}"
                                    else -> "已是最新版本"
                                },
                                color = IosInk, fontSize = 17.sp, fontWeight = FontWeight.SemiBold
                            )
                            Text("当前 $currentLabel", color = IosMuted, fontSize = 12.5.sp, modifier = Modifier.padding(top = 2.dp))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    if (checking) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(color = IosGreenDark, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            Text(
                                "正在读取 GitHub latest 的 update.json…",
                                color = IosMuted, fontSize = 13.sp, modifier = Modifier.padding(start = 9.dp)
                            )
                        }
                    } else if (checkError.isNotBlank()) {
                        Text(checkError, color = IosDanger, fontSize = 13.sp, lineHeight = 18.sp)
                        Button(
                            onClick = { tick += 1 },
                            colors = ButtonDefaults.buttonColors(containerColor = IosGreen, contentColor = Color(0xFFF8FFFA)),
                            modifier = Modifier.padding(top = 10.dp)
                        ) { Text("重试检查") }
                    } else {
                        val m = manifest
                        if (m != null) {
                            Text(
                                "${m.versionName} · code ${m.versionCode} · ${m.size} bytes",
                                color = IosInk, fontSize = 13.sp, fontWeight = FontWeight.Medium
                            )
                            Text("SHA-256 ${m.sha256.take(20)}…", color = IosMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                            val summary = remember(m.notes) { iosOtaSummaryLines(m.notes) }
                            if (summary.isNotEmpty()) {
                                Column(Modifier.padding(top = 8.dp)) {
                                    Text("更新摘要", color = IosMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                    summary.forEach { line ->
                                        Row(Modifier.padding(top = 5.dp)) {
                                            Text("•", color = IosGreenDark, fontSize = 12.sp, lineHeight = 17.sp)
                                            Text(
                                                line, color = IosSecondary, fontSize = 12.sp, lineHeight = 17.sp,
                                                modifier = Modifier.padding(start = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            if (!canInstall) {
                                Text(
                                    "首次安装需要允许本应用安装未知应用；点「一键升级」会先带你到系统授权页。",
                                    color = IosMuted, fontSize = 12.sp, lineHeight = 17.sp,
                                    modifier = Modifier.padding(top = 10.dp)
                                )
                            } else if (preparedPath.isNotBlank() && !busy) {
                                Text(
                                    "安装权限已允许。点「继续安装」打开系统安装器。",
                                    color = IosGreenDark, fontSize = 12.sp, lineHeight = 17.sp,
                                    modifier = Modifier.padding(top = 10.dp)
                                )
                            }
                            Button(
                                onClick = { beginUpgrade() },
                                enabled = !busy,
                                colors = ButtonDefaults.buttonColors(containerColor = IosGreen, contentColor = Color(0xFFF8FFFA)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(48.dp)
                            ) { Text(if (busy) "升级中…" else if (preparedPath.isNotBlank()) "继续安装" else "一键升级") }
                        } else {
                            Text(
                                "已是最新版本。当前 code 不低于 GitHub latest。",
                                color = IosSecondary, fontSize = 13.sp, lineHeight = 18.sp
                            )
                            latestManifest?.let { latest ->
                                Text(
                                    "latest: ${latest.versionName} · code ${latest.versionCode}",
                                    color = IosMuted, fontSize = 11.5.sp, modifier = Modifier.padding(top = 3.dp)
                                )
                            }
                            TextButton(onClick = { tick += 1 }) {
                                Text("重新检查", color = IosGreenDark, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    if (busy) {
                        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(color = IosGreenDark, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                            Text(
                                stage.ifBlank { "处理中…" }, color = IosMuted, fontSize = 12.5.sp,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                    if (message.isNotBlank()) {
                        Text(
                            message,
                            color = if (checkError.isBlank()) IosGreenDark else IosDanger,
                            fontSize = 12.5.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
            IosSettingsSectionLabel("诊断")
            Surface(
                shape = RoundedCornerShape(16.dp), color = IosBackground,
        modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onDiagnostics)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = IosActionBlue, modifier = Modifier.size(22.dp))
                    Column(Modifier.weight(1f).padding(start = 10.dp)) {
                        Text("旧版诊断与安全边界", color = IosInk, fontSize = 15.5.sp, fontWeight = FontWeight.Medium)
                        Text(
                            "桥版本、缓存、构建信息与历史诊断入口", color = IosMuted,
                            fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = IosMuted, modifier = Modifier.size(21.dp))
                }
            }
            Text(
                "一键升级 = 检查 GitHub latest → 下载 APK → SHA-256 校验 → 打开 Android 系统安装器。最终安装仍由系统确认；不会静默安装或清数据。首次需要允许本应用安装未知应用。更新源：$manifestUrl",
                color = IosMuted, fontSize = 12.sp, lineHeight = 17.sp,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 14.dp, bottom = 28.dp)
            )
        }
    }
}

@Composable
private fun IosSettingsTabScreen(
    snapshot: BridgeSnapshot?,
    loading: Boolean,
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
        linked && online -> if (snapshot?.mock == true) "QA Mock · 已关联测试桥" else "已关联 WhatsApp"
        online && !linked -> "未关联设备 · 桥在线 (${snapshot?.status.orEmpty().ifBlank { "idle" }})"
        cached -> "桥暂不可用 · 显示本地缓存"
        loading -> "正在检查本机桥…"
        else -> "本机桥未启动"
    }
    Column(Modifier.fillMaxSize().background(IosGrouped)) {
        IosCenteredTopBar("设置", background = IosGrouped, right = {
            IosCircleButton(Icons.Outlined.Refresh, "刷新桥状态", background = IosBackground, size = 38) { onRefresh() }
        })
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
        ) {
            Surface(shape = RoundedCornerShape(16.dp), color = IosBackground, modifier = Modifier.fillMaxWidth()) {
                Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onBridge).padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(60.dp).clip(CircleShape).background(IosAvatarTeal),
                        contentAlignment = Alignment.Center
                    ) { Text("WA", color = Color(0xFFF7FBF9), fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                    Column(Modifier.weight(1f).padding(start = 13.dp)) {
                        Text("WhatsApp 本机桥", color = IosInk, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                        Text(statusText, color = if (linked) IosGreenDark else IosMuted, fontSize = 14.sp, modifier = Modifier.padding(top = 2.dp))
                    }
                    Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = IosMuted, modifier = Modifier.size(22.dp))
                }
            }
            IosSettingsSectionLabel("桥接")
            Surface(shape = RoundedCornerShape(16.dp), color = IosBackground, modifier = Modifier.fillMaxWidth()) {
                Column {
                    IosSettingsRow(
                        Icons.Outlined.QrCode2, IosGreen, "关联设备",
                        if (snapshot?.hasQr == true) "二维码已生成，等待扫描" else "启动内嵌 whatsapp-rust 并查看配对二维码",
                        onClick = onBridge
                    )
                    IosSettingsDivider()
                    IosSettingsRow(
                        Icons.Outlined.Info, Color(0xFF4EA1E8), "桥状态",
                        "${if (online) "在线" else if (cached) "离线缓存" else "离线"} · linked=$linked · ${snapshot?.chats?.size ?: 0} 个会话" +
                            (if (snapshot?.mock == true) " · QA Mock" else ""),
                        onClick = onBridge
                    )
                }
            }
            IosSettingsSectionLabel("商务工具")
            Surface(shape = RoundedCornerShape(16.dp), color = IosBackground, modifier = Modifier.fillMaxWidth()) {
                IosSettingsRow(
                    Icons.Outlined.AutoAwesome, Color(0xFFAF52DE), "AI 草稿与运行回执",
                    "只起草，由你批准后才调用本机桥发送", onClick = onAi
                )
            }
            IosSettingsSectionLabel("关于")
            Surface(shape = RoundedCornerShape(16.dp), color = IosBackground, modifier = Modifier.fillMaxWidth()) {
                Column {
                    IosSettingsRow(
                        Icons.Outlined.Refresh, Color(0xFFFF9500), "更新、缓存与诊断",
                        "GitHub OTA、桥版本、构建与安全边界", onClick = onAbout
                    )
                    IosSettingsDivider()
                    IosSettingsRow(
                        Icons.Outlined.Info, IosMuted, "版本", null,
                        trailing = runCatching { PreviewUpdater.currentVersionLabel(context) }.getOrDefault("0.6.0-compose"),
                        onClick = null
                    )
                }
            }
            Text(
                "这是非官方的本地界面还原，仅用于自用测试与接入 WABridge。WhatsApp 是 Meta 的商标；本应用与 Meta 无关联。",
                color = IosMuted, fontSize = 12.5.sp, lineHeight = 18.sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 22.dp)
            )
            Spacer(Modifier.height(92.dp))
        }
    }
}

@Composable
private fun IosSettingsSectionLabel(text: String) {
    Text(
        text, color = IosMuted, fontSize = 13.sp, fontWeight = FontWeight.Normal,
        modifier = Modifier.padding(start = 16.dp, top = 22.dp, bottom = 7.dp)
    )
}

@Composable
private fun IosSettingsDivider() {
    Box(Modifier.fillMaxWidth().padding(start = 58.dp).height(0.7.dp).background(IosSeparator))
}

@Composable
private fun IosSettingsRow(
    icon: ImageVector,
    tileColor: Color,
    title: String,
    subtitle: String?,
    trailing: String? = null,
    onClick: (() -> Unit)?
) {
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(start = 13.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(shape = RoundedCornerShape(8.dp), color = tileColor, modifier = Modifier.size(30.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = Color(0xFFFBFFFC), modifier = Modifier.size(18.dp))
            }
        }
        Column(Modifier.weight(1f).padding(start = 11.dp)) {
            Text(title, color = IosInk, fontSize = 16.5.sp, fontWeight = FontWeight.Medium)
            if (subtitle != null) {
                Text(subtitle, color = IosMuted, fontSize = 12.5.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 2.dp))
            }
        }
        if (trailing != null) {
            Text(trailing, color = IosMuted, fontSize = 14.sp, modifier = Modifier.padding(start = 8.dp))
        }
        if (onClick != null) {
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = IosMuted, modifier = Modifier.padding(start = 5.dp).size(20.dp))
        }
    }
}

@Composable
private fun IosSearchScreen(snapshot: BridgeSnapshot?, onBack: () -> Unit, onOpen: (PreviewChat) -> Unit) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    val chats = if (snapshot?.online == true || snapshot?.fromCache == true) snapshot?.chats.orEmpty() else emptyList()
    val q = query.trim()
    val filtered = if (q.isEmpty()) chats else chats.filter {
        it.name.contains(q, ignoreCase = true) || it.lastText.contains(q, ignoreCase = true) || it.jid.contains(q, ignoreCase = true)
    }
    Column(Modifier.fillMaxSize().background(IosBackground).statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 2.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Outlined.ChevronLeft, contentDescription = "退出搜索", tint = IosInk, modifier = Modifier.size(31.dp))
            }
            Surface(shape = RoundedCornerShape(10.dp), color = IosControl, modifier = Modifier.weight(1f).height(38.dp)) {
                Row(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Search, contentDescription = null, tint = IosMuted, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(4.dp))
                    Box(Modifier.weight(1f)) {
                        if (query.isEmpty()) Text("搜索", color = IosMuted, fontSize = 16.sp)
                        BasicTextField(
                            value = query, onValueChange = { query = it }, singleLine = true,
                            textStyle = TextStyle(color = IosInk, fontSize = 16.5.sp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(0.7.dp).background(IosSeparator))
        if (q.isEmpty()) {
            Text(
                "搜索联系人、会话摘要或 JID", color = IosMuted, fontSize = 15.sp,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp)
            )
        } else {
            Text(
                "聊天", color = IosInk, fontSize = 21.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 5.dp)
            )
            if (filtered.isEmpty()) {
                Text("没有匹配的聊天", color = IosMuted, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp))
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(filtered, key = { it.jid }) { chat ->
                        IosChatRow(chat, WaSeenStore.unreadCount(context, chat), iosIsSeedChat(chat), onClick = { onOpen(chat) })
                    }
                }
            }
        }
    }
}

@Composable
private fun IosNewChatScreen(
    snapshot: BridgeSnapshot?,
    onBack: () -> Unit,
    onOpen: (PreviewChat) -> Unit,
    onBridge: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val chats = if (snapshot?.online == true || snapshot?.fromCache == true) snapshot?.chats.orEmpty() else emptyList()
    val filtered = chats.filter { it.name.contains(query.trim(), ignoreCase = true) }
    Column(Modifier.fillMaxSize().background(IosBackground).statusBarsPadding().navigationBarsPadding()) {
        IosNavBar("新聊天", onBack)
        Surface(
            shape = RoundedCornerShape(10.dp), color = IosControl,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp).height(38.dp)
        ) {
            Row(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Search, contentDescription = null, tint = IosMuted, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(4.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) Text("搜索姓名", color = IosMuted, fontSize = 16.sp)
                    BasicTextField(
                        value = query, onValueChange = { query = it }, singleLine = true,
                        textStyle = TextStyle(color = IosInk, fontSize = 16.5.sp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        if (chats.isEmpty()) {
            IosEmptyState(
                "没有可选的聊天",
                "当前桥没有返回会话。关联设备并完成同步后，可从已有会话开始。",
                "关联设备", onBridge
            )
        } else {
            Text(
                "最近聊天", color = IosInk, fontSize = 21.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 5.dp)
            )
            LazyColumn(Modifier.weight(1f)) {
                items(filtered, key = { it.jid }) { chat ->
                    IosChatRow(chat, unread = 0, seed = iosIsSeedChat(chat), onClick = { onOpen(chat) })
                }
                item {
                    Text(
                        "新建陌生对话需桥暴露联系人或建聊接口；当前先从已有会话选择。",
                        color = IosMuted, fontSize = 12.5.sp, lineHeight = 18.sp,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun IosBridgeSetupScreen(snapshot: BridgeSnapshot?, onBack: () -> Unit, onRefresh: () -> Unit) {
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

    Column(Modifier.fillMaxSize().background(IosBackground).statusBarsPadding().navigationBarsPadding()) {
        IosNavBar("关联设备", onBack, trailing = {
            IconButton(onClick = onRefresh, modifier = Modifier.size(42.dp)) {
                Icon(Icons.Outlined.Refresh, contentDescription = "刷新桥状态", tint = IosInk, modifier = Modifier.size(22.dp))
            }
        })
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 4.dp)) {
            Text(
                if (linked) "已关联 WhatsApp" else "关联 WhatsApp 到本机桥",
                color = IosInk, fontSize = 29.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp
            )
            Text(
                if (linked)
                    "本机 whatsapp-rust 桥返回 linked=true。聊天与发送状态以桥的 /api/session、/api/chats、/api/messages 为准。"
                else
                    "启动内嵌的 whatsapp-rust 协议桥，再用手机上的 WhatsApp → 已关联的设备 → 关联设备，扫描下面二维码。不会伪造登录状态。",
                color = IosMuted, fontSize = 15.sp, lineHeight = 22.sp,
                modifier = Modifier.padding(top = 9.dp, bottom = 15.dp)
            )
            Surface(shape = RoundedCornerShape(16.dp), color = IosGrouped, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(15.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(10.dp).clip(CircleShape).background(
                                when {
                                    online && linked -> IosGreen
                                    online -> Color(0xFFE0A13A)
                                    snapshot?.fromCache == true -> Color(0xFFE0A13A)
                                    else -> IosMuted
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
                            color = IosInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    Text(
                        "native: $nativeVersion · lib loaded: $loaded · 127.0.0.1:8788" +
                            (if (snapshot?.mock == true) " · QA Mock" else ""),
                        color = IosMuted, fontSize = 12.sp, lineHeight = 17.sp,
                        modifier = Modifier.padding(top = 7.dp)
                    )
                    if (snapshot?.fromCache == true) {
                        Text(
                            "桥暂不可用：${snapshot.error ?: "连接失败"} · 缓存同步于 ${iosClock(snapshot.cacheAt)}",
                            color = IosAmberInk, fontSize = 12.sp, lineHeight = 17.sp,
                            modifier = Modifier.padding(top = 5.dp)
                        )
                    }
                }
            }
            if (hasQr) {
                Surface(
                    shape = RoundedCornerShape(20.dp), color = IosBackground,
                    border = BorderStroke(1.dp, IosSeparator),
                    modifier = Modifier.fillMaxWidth().padding(top = 15.dp)
                ) {
                    Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("用手机 WhatsApp 扫描二维码", color = IosInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        val bitmap = remember(qrBytes) { qrBytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size) } }
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(), contentDescription = "WhatsApp 配对二维码",
                                modifier = Modifier.fillMaxWidth().aspectRatio(1f).padding(top = 10.dp)
                            )
                        } else {
                            Column(
                                Modifier.fillMaxWidth().aspectRatio(1f).padding(top = 10.dp),
                                verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Outlined.QrCode2, contentDescription = null, tint = IosMuted, modifier = Modifier.size(52.dp))
                                Text(qrError.ifBlank { "正在读取二维码…" }, color = IosMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                            }
                        }
                        Text("二维码会自动轮换；扫描前 linked 仍为 false。", color = IosMuted, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            }
            if (message.isNotBlank()) {
                Text(
                    message, color = if (message.contains("失败")) IosDanger else IosGreenDark,
                    fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 12.dp)
                )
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
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = IosGreen, contentColor = Color(0xFFF8FFFA)),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 13.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 15.dp)
            ) {
                Text(
                    when {
                        busy -> "启动中…"
                        !online -> "启动本机桥"
                        hasQr -> "刷新二维码"
                        linked -> "刷新桥状态"
                        else -> "刷新状态"
                    },
                    fontSize = 16.sp, fontWeight = FontWeight.SemiBold
                )
            }
            if (!loaded) {
                Text("glassbridge .so 未加载，无法启动本机桥。", color = IosDanger, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
            }
            Text(
                "桥接约束：QR / 会话 / 发送都来自 whatsapp-rust 0.9.0（glassbridge 0.2.0）。未扫码时 linked=false，页面中的 seed 会话是桥内回放，不是真实 WhatsApp 消息。",
                color = IosMuted, fontSize = 12.sp, lineHeight = 18.sp,
                modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)
            )
        }
    }
}

private data class IosDisplayMessage(
    val id: String,
    val fromMe: Boolean,
    val text: String,
    val ts: Long,
    val status: String,
    val outboxItem: PreviewOutboxItem? = null
)

@Composable
private fun Modifier.iosChatPattern(): Modifier {
    val palette = LocalIosPalette.current
    return Modifier.drawBehind {
    drawRect(palette.paper)
    drawRect(palette.background.copy(alpha = 0.30f))
    drawRect(
        Brush.verticalGradient(
            colors = listOf(palette.background.copy(alpha = 0.22f), Color.Transparent),
            startY = 0f,
            endY = size.height * 0.55f
        )
    )
    val cool = palette.green.copy(alpha = 0.055f)
    val coolCenter = Offset(size.width * 0.96f, size.height * 0.10f)
    val coolRadius = size.width * 0.92f
    drawCircle(
        Brush.radialGradient(
            colors = listOf(cool, cool.copy(alpha = 0f)),
            center = coolCenter, radius = coolRadius
        ),
        radius = coolRadius, center = coolCenter
    )
    val warm = palette.amberInk.copy(alpha = 0.055f)
    val warmCenter = Offset(size.width * 0.05f, size.height * 0.68f)
    val warmRadius = size.width * 0.95f
    drawCircle(
        Brush.radialGradient(
            colors = listOf(warm, warm.copy(alpha = 0f)),
            center = warmCenter, radius = warmRadius
        ),
        radius = warmRadius, center = warmCenter
    )
    val tile = 176.dp.toPx()
    val ink = palette.patternInk.copy(alpha = palette.patternInk.alpha * 0.72f)
    val width = 1.3.dp.toPx()
    val stroke = Stroke(width = width, cap = StrokeCap.Round)
    val cols = (size.width / tile).toInt() + 1
    val rows = (size.height / tile).toInt() + 1
    for (row in 0 until rows) {
        for (col in 0 until cols) {
            val ox = col * tile
            val oy = row * tile
            fun pt(x: Float, y: Float) = Offset(ox + x.dp.toPx(), oy + y.dp.toPx())
            drawLine(ink, pt(22f, 30f), pt(32f, 30f), width, StrokeCap.Round)
            drawLine(ink, pt(27f, 25f), pt(27f, 35f), width, StrokeCap.Round)
            drawCircle(ink, 6.dp.toPx(), pt(72f, 24f), style = stroke)
            val wave = Path().apply {
                val s = pt(108f, 27f); moveTo(s.x, s.y)
                val c1 = pt(114f, 18f); val c2 = pt(118f, 36f); val e = pt(124f, 27f)
                cubicTo(c1.x, c1.y, c2.x, c2.y, e.x, e.y)
                val d1 = pt(130f, 18f); val d2 = pt(134f, 36f); val f = pt(140f, 27f)
                cubicTo(d1.x, d1.y, d2.x, d2.y, f.x, f.y)
            }
            drawPath(wave, ink, style = stroke)
            val bubble = Path().apply {
                moveTo(pt(140f, 74f).x, pt(140f, 74f).y)
                lineTo(pt(164f, 74f).x, pt(164f, 74f).y)
                lineTo(pt(164f, 88f).x, pt(164f, 88f).y)
                lineTo(pt(153f, 88f).x, pt(153f, 88f).y)
                lineTo(pt(148f, 93f).x, pt(148f, 93f).y)
                lineTo(pt(148f, 88f).x, pt(148f, 88f).y)
                lineTo(pt(140f, 88f).x, pt(140f, 88f).y)
                close()
            }
            drawPath(bubble, ink, style = stroke)
            val arch = Path().apply {
                val a = pt(30f, 84f); moveTo(a.x, a.y)
                val c1 = pt(30f, 73f); val c2 = pt(45f, 73f); val e = pt(45f, 84f)
                cubicTo(c1.x, c1.y, c2.x, c2.y, e.x, e.y)
            }
            drawPath(arch, ink, style = stroke)
            drawCircle(ink, 3.dp.toPx(), pt(88f, 78f), style = stroke)
            drawLine(ink, pt(102f, 72f), pt(110f, 78f), width, StrokeCap.Round)
            drawLine(ink, pt(102f, 84f), pt(110f, 78f), width, StrokeCap.Round)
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
}

@Composable
private fun IosThreadScreen(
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
    var composerEditing by remember(chat.jid) { mutableStateOf(false) }
    var contactLocale by remember(chat.jid) { mutableStateOf<ContactLocale?>(null) }
    var clockNow by remember(chat.jid) { mutableStateOf(System.currentTimeMillis()) }
    val threadListState = rememberLazyListState()
    val threadHaze = rememberHazeState()
    val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
    val online = snapshot?.online == true
    val linked = snapshot?.linked == true
    val mock = snapshot?.mock == true
    val seedChat = iosIsSeedChat(chat)
    val autoFlush = online && linked
    val showContactTime = contactLocale != null && online && linked && !seedChat && !mock && !iosIsGroupJid(chat.jid)

    LaunchedEffect(chat.jid) {
        contactLocale = withContext(Dispatchers.IO) { ContactLocales.resolve(context, chat.jid) }
    }
    LaunchedEffect(chat.jid) {
        while (true) {
            delay(30_000)
            clockNow = System.currentTimeMillis()
        }
    }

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
        while (true) {
            try {
                val loaded = BridgeApi.loadMessages(context, chat.jid)
                messages = loaded.messages
                fromCache = loaded.fromCache
                cacheAt = loaded.cacheAt
                error = null
                val reconciled = OutboxStore.reconcile(context, chat.jid, loaded.messages)
                val expired = OutboxStore.expireUnconfirmed(context, chat.jid)
                if (reconciled || expired) {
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
        if (sending) return
        if (text.isEmpty()) {
            draft = ""
            return
        }
        // Clear the composer at tap time, not after /api/send returns. This
        // keeps the IME's final commit or a slow bridge from leaving an empty
        // two-row editor stuck open after a real send.
        draft = ""
        sending = true
        notice = ""
        scope.launch {
            val result = BridgeApi.sendMessage(chat.jid, text)
            if (result.ok) {
                OutboxStore.trackSent(context, chat.jid, text)
                refreshOutbox()
                notice = "已交给本机桥发送。等待 /api/messages 回写；20 秒无回执将标为未确认，不代表已送达。"
                reload += 1
            } else {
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
                notice = if (item.state == "unconfirmed")
                    "已再次交给本机桥；20 秒内无 /api/messages 回写仍标为未确认。"
                else
                    "待发已重试并交给本机桥。等待 /api/messages 回写。"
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

    Box(Modifier.fillMaxSize().background(IosPaper)) {
        Box(Modifier.fillMaxSize().hazeSource(threadHaze).iosChatPattern())
        Column(Modifier.fillMaxSize().statusBarsPadding().imePadding()) {
        CompositionLocalProvider(LocalIosPalette provides IosLightPalette) {
        Row(
            Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 6.dp).heightIn(min = 46.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(42.dp).iosGlass(threadHaze, CircleShape, blurEnabled = false),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.fillMaxSize().clip(CircleShape).clickable(role = Role.Button, onClick = onBack), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.ChevronLeft, contentDescription = "返回聊天列表", tint = IosInk, modifier = Modifier.size(29.dp))
                }
            }
            Spacer(Modifier.width(5.dp))
            Box(Modifier.weight(1f).heightIn(min = if (showContactTime) 50.dp else 44.dp).iosGlass(threadHaze, CircleShape, blurEnabled = false)) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 6.dp, end = if (showContactTime) 8.dp else 10.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IosAvatar(chat, if (showContactTime) 38 else 29)
                    Column(Modifier.weight(1f).padding(start = 8.dp)) {
                        Text(
                            chat.name, color = IosInk, fontSize = if (showContactTime) 16.sp else 15.5.sp,
                            fontWeight = FontWeight.SemiBold, letterSpacing = if (showContactTime) (-0.1).sp else 0.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        val locale = contactLocale
                        if (showContactTime && locale != null) {
                            Text(
                                "${locale.zoneId} · ${contactUtcLabel(locale.zoneId, clockNow)}",
                                color = IosMuted, fontSize = 9.5.sp, lineHeight = 12.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Text(
                                when {
                                    mock -> "QA Mock · 非真实账号"
                                    seedChat -> "QA seed · 非真实消息"
                                    online && linked -> if (iosIsGroupJid(chat.jid)) "群组 · 已关联设备" else "已关联设备"
                                    online -> if (iosIsGroupJid(chat.jid)) "群组 · 未登录 · 桥内数据" else "未登录 · 桥内数据"
                                    fromCache -> "本地缓存"
                                    else -> "桥离线"
                                },
                                color = IosMuted, fontSize = 10.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    val locale = contactLocale
                    if (showContactTime && locale != null) {
                        Spacer(Modifier.width(4.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                locale.country, color = IosSecondary, fontSize = 9.5.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                contactTimeText(locale.zoneId, clockNow), color = IosInk,
                                fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.width(5.dp))
            Box(Modifier.height(42.dp).iosGlass(threadHaze, CircleShape, blurEnabled = false)) {
                Row(Modifier.fillMaxHeight().padding(horizontal = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(38.dp).clip(CircleShape).clickable(role = Role.Button) { callNotice = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Videocam, contentDescription = "视频通话", tint = IosSecondary, modifier = Modifier.size(23.dp))
                    }
                    Box(
                        Modifier.size(38.dp).clip(CircleShape).clickable(role = Role.Button) { callNotice = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Call, contentDescription = "语音通话", tint = IosSecondary, modifier = Modifier.size(21.dp))
                    }
                }
            }
        }
        }
        if (fromCache) {
            IosHintStrip(
                "桥暂不可用，显示本地缓存 · 同步于 ${iosClock(cacheAt)}",
                IosAmber, IosAmberInk, "重试", { reload += 1 }
            )
        }
        if (seedChat) {
            IosHintStrip(
                "QA seed 回放 · 不是真实 WhatsApp 消息",
                IosEncryptBg, IosAmberInk, "桥接", onOpenBridge
            )
        } else if (online && !linked && !mock) {
            IosHintStrip(
                "未关联设备 · 当前为桥内测试数据，不是真实 WhatsApp 消息",
                IosEncryptBg, IosAmberInk, "关联", onOpenBridge
            )
        }
        if (mock) {
            IosHintStrip("QA Mock · 非真实账号 · 仅验证发送与回执状态机", IosAmber, IosAmberInk)
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                messages == null && error == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = IosGreen, strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
                }
                error != null && messages == null -> Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = IosDanger, modifier = Modifier.size(34.dp))
                    Text("无法读取消息", color = IosInk, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp))
                    Text(
                        "本机桥不可用或 /api/messages 失败：${error ?: "未知错误"}",
                        color = IosSecondary, fontSize = 14.sp, lineHeight = 20.sp,
                        modifier = Modifier.padding(top = 6.dp), textAlign = TextAlign.Center
                    )
                    TextButton(onClick = { reload += 1 }) { Text("重试", color = IosGreenDark) }
                }
                else -> {
                    val list = messages.orEmpty()
                    val receipts = outbox.filter { it.state != "queued" && it.state != "unconfirmed" }
                    val queued = outbox.filter { it.state == "queued" }
                    val unconfirmed = outbox.filter { it.state == "unconfirmed" }
                    val orphanReceipts = receipts.filter { item ->
                        list.none { m -> m.fromMe && m.text == item.body && m.ts >= item.createdAt - 2000L }
                    }
                    val display = buildList {
                        list.forEach { add(IosDisplayMessage(it.id.ifBlank { "${it.ts}-${it.text}" }, it.fromMe, it.text, it.ts, it.status)) }
                        orphanReceipts.forEach { item ->
                            add(IosDisplayMessage("outbox-${item.id}", true, item.body, item.createdAt, item.state, item))
                        }
                        queued.forEach { item ->
                            add(IosDisplayMessage("queued-${item.id}", true, item.body, item.createdAt, "queued", item))
                        }
                        unconfirmed.forEach { item ->
                            add(IosDisplayMessage("unconfirmed-${item.id}", true, item.body, item.createdAt, "unconfirmed", item))
                        }
                    }.sortedBy { it.ts }
                    val separatorCount = display.indices.count { i ->
                        i == 0 || iosDayKey(display[i - 1].ts) != iosDayKey(display[i].ts)
                    }
                    LaunchedEffect(chat.jid, display.size, composerEditing, imeBottom) {
                        if (display.isNotEmpty()) {
                            delay(if (composerEditing || imeBottom > 0) 220 else 90)
                            val e2eCount = if (seedChat) 0 else 1
                            threadListState.scrollToItem((e2eCount + display.size + separatorCount - 1).coerceAtLeast(0))
                        }
                    }
                    if (display.isEmpty()) {
                        Column(
                            Modifier.fillMaxSize().padding(24.dp),
                            verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(shape = RoundedCornerShape(13.dp), color = IosEncryptBg) {
                                Column(Modifier.padding(horizontal = 22.dp, vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = IosSecondary, modifier = Modifier.size(20.dp))
                                    Text("还没有消息", color = IosInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                                    Text(
                                        "发送第一条消息；消息与回执以本机桥返回为准。",
                                        color = IosMuted, fontSize = 13.sp, lineHeight = 18.sp,
                                        modifier = Modifier.padding(top = 5.dp), textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            Modifier.fillMaxSize(),
                            state = threadListState,
                            contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 9.dp, bottom = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (!seedChat) {
                                item(key = "e2e") { IosE2ENotice() }
                            }
                            display.forEachIndexed { index, message ->
                                val prev = display.getOrNull(index - 1)
                                if (prev == null || iosDayKey(prev.ts) != iosDayKey(message.ts)) {
                                    item(key = "day-${iosDayKey(message.ts)}-$index") {
                                        Box(Modifier.fillMaxWidth().padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                                            Surface(shape = RoundedCornerShape(9.dp), color = IosDateChip) {
                                                Text(
                                                    iosDayLabel(message.ts), color = IosSecondary, fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                item(key = message.id) {
                                    if ((message.status == "queued" || message.status == "unconfirmed") && message.outboxItem != null) {
                                        IosQueuedBubble(
                                            message,
                                            unconfirmed = message.status == "unconfirmed",
                                            onClick = { pendingDialog = message.outboxItem }
                                        )
                                    } else {
                                        IosMessageBubble(message)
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
                shape = RoundedCornerShape(12.dp), color = IosAmber,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp)
            ) {
                Row(Modifier.padding(start = 12.dp, end = 4.dp, top = 3.dp, bottom = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(notice, color = IosAmberInk, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = { notice = "" }, contentPadding = PaddingValues(horizontal = 8.dp)) {
                        Text("好", color = IosAmberInk, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Box(
            Modifier.fillMaxWidth().navigationBarsPadding()
                .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 6.dp)
        ) {
            CompositionLocalProvider(LocalIosPalette provides IosLightPalette) {
            IosComposerGlass(
                hazeState = threadHaze,
                draft = draft,
                onDraftChange = { draft = it },
                sending = sending,
                onSend = { sendDraft() },
                onPlus = { notice = "附件 / 相机尚未接入桥的媒体发送接口" },
                onSticker = { notice = "贴纸 / 表情尚未接入本机桥" },
                onCamera = { notice = "相机 / 照片发送尚未接入桥的媒体接口" },
                onMic = { notice = "语音消息尚未接入本机桥；可以先输入文字发送。" },
                onEditingChange = { composerEditing = it }
            )
            }
        }
    }
    }

    pendingDialog?.let { item ->
        val unconfirmed = item.state == "unconfirmed"
        AlertDialog(
            onDismissRequest = { pendingDialog = null },
            shape = RoundedCornerShape(22.dp),
            containerColor = IosBackground,
            title = { Text(if (unconfirmed) "发送未确认" else "待发送消息", color = IosInk, fontSize = 19.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                Column {
                    Text(item.body, color = IosInk, fontSize = 15.sp, lineHeight = 21.sp)
                    if (unconfirmed) {
                        Text(
                            "本机桥已接受发送请求，但 20 秒内没有在 /api/messages 看到回写，也没有 ACK。" +
                                "这不代表已送达，消息可能未发送。可以移除本地气泡，或再试一次（仍以桥回写为准）。",
                            color = IosAmberInk, fontSize = 12.5.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 10.dp)
                        )
                    } else {
                        Text(
                            "尚未发送。尝试 ${item.attempts} 次 · ${item.lastError}" +
                                if (item.nextRetryAt > System.currentTimeMillis()) " · 下次自动重试 ${iosClock(item.nextRetryAt)}" else "",
                            color = IosAmberInk, fontSize = 12.5.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { retryOutbox(item) }, enabled = !sending) {
                    Text(if (unconfirmed) "再试一次" else "立即重试", color = IosGreenDark, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        OutboxStore.remove(context, item.id)
                        pendingDialog = null
                        refreshOutbox()
                        notice = if (unconfirmed) "已移除本地未确认气泡；不改变桥接或服务器状态。" else "已从待发队列移除（未发送）。"
                    }) { Text("移除", color = IosDanger) }
                    TextButton(onClick = { pendingDialog = null }) { Text("关闭", color = IosMuted) }
                }
            }
        )
    }

    if (callNotice) {
        AlertDialog(
            onDismissRequest = { callNotice = false },
            shape = RoundedCornerShape(22.dp),
            containerColor = IosBackground,
            title = { Text("通话尚未接入", color = IosInk, fontSize = 19.sp, fontWeight = FontWeight.SemiBold) },
            text = {
                Text(
                    "当前 whatsapp-rust 接入只覆盖会话、消息、发送与回执。语音 / 视频通话的 calls 能力没有接入，本页不会伪造呼叫。",
                    color = IosSecondary, fontSize = 15.sp, lineHeight = 22.sp
                )
            },
            confirmButton = { TextButton(onClick = { callNotice = false }) { Text("知道了", color = IosGreenDark) } }
        )
    }
}

@Composable
private fun IosComposerGlass(
    hazeState: HazeState,
    draft: String,
    onDraftChange: (String) -> Unit,
    sending: Boolean,
    onSend: () -> Unit,
    onPlus: () -> Unit,
    onSticker: () -> Unit,
    onCamera: () -> Unit,
    onMic: () -> Unit,
    onEditingChange: (Boolean) -> Unit = {}
) {
    var editing by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val motionScale = LocalIosMotionScale.current
    val showEditor = editing || draft.isNotEmpty()
    LaunchedEffect(editing) {
        onEditingChange(editing)
        if (editing) {
            delay(60)
            runCatching { focusRequester.requestFocus() }
        }
    }
    fun submitComposer() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        editing = false
        focusManager.clearFocus(force = true)
        keyboard?.hide()
        onSend()
    }
    Box(
        Modifier.fillMaxWidth()
            .animateContentSize(
                animationSpec = if (motionScale == 0f) snap() else spring(dampingRatio = 0.82f, stiffness = 560f)
            )
            // Keep the top-level chrome light and opaque enough to read in both
            // themes. Haze here produced an opaque white band while editing and
            // the dark palette turned both bars near-black in dark mode.
            .iosGlass(hazeState, RoundedCornerShape(28.dp), blurEnabled = false)
    ) {
        if (!showEditor) {
            Row(
                Modifier.fillMaxWidth().clickable { editing = true }
                    .padding(start = 4.dp, end = 5.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPlus, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Outlined.Add, contentDescription = "更多输入", tint = IosSecondary, modifier = Modifier.size(27.dp))
                }
                Text(
                    "输入消息", color = IosSecondary, fontSize = 16.5.sp,
                    modifier = Modifier.weight(1f).padding(start = 2.dp)
                )
                IconButton(onClick = onSticker, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Outlined.EmojiEmotions, contentDescription = "贴纸", tint = IosSecondary, modifier = Modifier.size(23.dp))
                }
                IconButton(onClick = onCamera, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Outlined.PhotoCamera, contentDescription = "相机", tint = IosSecondary, modifier = Modifier.size(23.dp))
                }
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onMic()
                    },
                    shape = CircleShape, color = IosGreen,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Mic, contentDescription = "语音消息", tint = Color(0xFFF9FFFA), modifier = Modifier.size(21.dp))
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxWidth().padding(start = 14.dp, end = 5.dp, top = 4.dp, bottom = 4.dp)) {
                BasicTextField(
                    value = draft, onValueChange = onDraftChange, maxLines = 5,
                    textStyle = TextStyle(color = IosInk, fontSize = 16.5.sp, lineHeight = 21.sp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submitComposer() }),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, end = 10.dp, bottom = 3.dp)
                        .focusRequester(focusRequester),
                    decorationBox = { innerTextField ->
                        Box {
                            if (draft.isEmpty()) {
                                Text("输入消息", color = IosMuted, fontSize = 16.5.sp, lineHeight = 21.sp)
                            }
                            innerTextField()
                        }
                    }
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPlus, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Outlined.Add, contentDescription = "更多输入", tint = IosSecondary, modifier = Modifier.size(25.dp))
                    }
                    IconButton(onClick = onSticker, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Outlined.EmojiEmotions, contentDescription = "贴纸", tint = IosSecondary, modifier = Modifier.size(23.dp))
                    }
                    Spacer(Modifier.weight(1f))
                    if (draft.isBlank() && !sending) {
                        Surface(
                            onClick = onMic,
                            shape = CircleShape,
                            color = IosGreen,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.Mic, contentDescription = "语音消息", tint = Color(0xFFF9FFFA), modifier = Modifier.size(21.dp))
                            }
                        }
                    } else {
                        Surface(
                            onClick = { submitComposer() },
                            shape = CircleShape,
                            color = if (draft.isNotBlank()) IosGreen else IosGreen.copy(alpha = 0.38f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (sending) {
                                    CircularProgressIndicator(color = Color(0xFFF9FFFA), strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                } else {
                                    Icon(Icons.Filled.ArrowUpward, contentDescription = "发送消息", tint = Color(0xFFF9FFFA), modifier = Modifier.size(22.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IosE2ENotice() {
    Box(Modifier.fillMaxWidth().padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
        Surface(
            shape = RoundedCornerShape(10.dp), color = IosEncryptBg,
            modifier = Modifier.widthIn(max = 340.dp).padding(horizontal = 10.dp)
        ) {
            Row(Modifier.padding(horizontal = 11.dp, vertical = 10.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = IosInk, modifier = Modifier.padding(top = 2.dp).size(14.dp))
                Spacer(Modifier.width(6.dp))
                Column {
                    Text(
                        "消息和通话已进行端到端加密。该聊天以外的任何人都无法查看和收听，WhatsApp 也不例外。",
                        color = IosInk, fontSize = 12.5.sp, lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(3.dp))
                    Text("了解更多", color = IosInk, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun IosMessageBubble(message: IosDisplayMessage) {
    val bubbleShape = IosBubbleShape(message.fromMe)
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromMe) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = bubbleShape,
            color = if (message.fromMe) IosOutgoing else IosIncoming,
            border = BorderStroke(
                0.7.dp,
                if (message.fromMe) Color(0x33FFFFFF) else IosSeparator.copy(alpha = 0.55f)
            ),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier.widthIn(max = 304.dp)
        ) {
            Box(
                Modifier.background(
                    Brush.verticalGradient(
                        listOf(Color(0x16FFFFFF), Color(0x00FFFFFF), Color(0x08000000))
                    ),
                    bubbleShape
                )
            ) {
                Column(Modifier.padding(start = 12.dp, end = 10.dp, top = 7.dp, bottom = 12.dp)) {
                    Text(
                        message.text, color = if (message.fromMe) Color(0xFFF7FFFA) else IosInk,
                        fontSize = 16.5.sp, lineHeight = 22.sp
                    )
                    Row(
                        Modifier.align(Alignment.End).padding(top = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            iosClock(message.ts),
                            color = if (message.fromMe) Color(0xCCFFFFFF) else IosMuted,
                            fontSize = 11.5.sp
                        )
                        if (message.fromMe) {
                            Spacer(Modifier.width(3.dp))
                            IosTicks(message.status, onGreen = true)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IosTicks(status: String, onGreen: Boolean = false) {
    when (status.lowercase(Locale.ROOT)) {
        "read" -> Icon(
            Icons.Filled.DoneAll, contentDescription = "已读",
            tint = if (onGreen) Color(0xFFB9ECFF) else IosBlueTick, modifier = Modifier.size(18.dp)
        )
        "delivered" -> Icon(
            Icons.Filled.DoneAll, contentDescription = "已送达",
            tint = if (onGreen) Color(0xFFE8FFF1) else IosMuted, modifier = Modifier.size(18.dp)
        )
        else -> Icon(
            Icons.Filled.Check, contentDescription = "已交给桥",
            tint = if (onGreen) Color(0xFFE8FFF1) else IosMuted, modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun IosQueuedBubble(message: IosDisplayMessage, unconfirmed: Boolean = false, onClick: () -> Unit) {
    val label = if (unconfirmed) "未确认送达 · 点击查看或移除" else "等待发送 · 点击重试或移除"
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Surface(
            onClick = onClick,
            shape = IosBubbleShape(true),
            color = IosAmber,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            modifier = Modifier.widthIn(max = 304.dp)
        ) {
            Column(Modifier.padding(start = 12.dp, end = 10.dp, top = 7.dp, bottom = 12.dp)) {
                Text(message.text, color = IosInk, fontSize = 16.5.sp, lineHeight = 22.sp)
                Row(
                    Modifier.align(Alignment.End).padding(top = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = IosAmberInk, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(label, color = IosAmberInk, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.width(4.dp))
                    Text(iosClock(message.ts), color = IosAmberInk, fontSize = 11.sp)
                }
            }
        }
    }
}
