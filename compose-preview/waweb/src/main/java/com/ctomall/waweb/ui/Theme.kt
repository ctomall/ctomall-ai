package com.ctomall.waweb.ui

import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

data class WaPalette(
    val isDark: Boolean,
    val appBackground: Color,
    val rail: Color,
    val railSelected: Color,
    val railIcon: Color,
    val railIconSelected: Color,
    val panel: Color,
    val header: Color,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val accentButton: Color,
    val onAccentButton: Color,
    val incomingBubble: Color,
    val outgoingBubble: Color,
    val bubbleText: Color,
    val bubbleMeta: Color,
    val tickRead: Color,
    val tickMuted: Color,
    val wallpaper: Color,
    val wallpaperInk: Color,
    val searchField: Color,
    val selectedRow: Color,
    val chipBorder: Color,
    val chipSelectedBg: Color,
    val chipSelectedBorder: Color,
    val chipSelectedText: Color,
    val unreadBadge: Color,
    val onUnreadBadge: Color,
    val composerArea: Color,
    val composerField: Color,
    val placeholder: Color,
    val demoBannerBg: Color,
    val demoBannerFg: Color,
    val dialogSurface: Color,
    val danger: Color,
    val scrim: Color,
)

val LightWaPalette = WaPalette(
    isDark = false,
    appBackground = Color(0xFFF7F9FA),
    rail = Color(0xFFF7F8FA),
    railSelected = Color(0xFFE7F6EE),
    railIcon = Color(0xFF54656F),
    railIconSelected = Color(0xFF008069),
    panel = Color(0xFFFFFFFF),
    header = Color(0xFFFFFFFF),
    divider = Color(0xFFE9EDEF),
    textPrimary = Color(0xFF111B21),
    textSecondary = Color(0xFF667781),
    textMuted = Color(0xFF8696A0),
    accent = Color(0xFF008069),
    accentButton = Color(0xFF25D366),
    onAccentButton = Color(0xFF0B141A),
    incomingBubble = Color(0xFFFFFFFF),
    outgoingBubble = Color(0xFFD9FDD3),
    bubbleText = Color(0xFF111B21),
    bubbleMeta = Color(0xFF667781),
    tickRead = Color(0xFF53BDEB),
    tickMuted = Color(0xFF8696A0),
    wallpaper = Color(0xFFEFEAE2),
    wallpaperInk = Color(0xFFD8CFC3),
    searchField = Color(0xFFF0F2F5),
    selectedRow = Color(0xFFF0F2F5),
    chipBorder = Color(0xFFD1D7DB),
    chipSelectedBg = Color(0xFFE7F6EE),
    chipSelectedBorder = Color(0xFF008069),
    chipSelectedText = Color(0xFF008069),
    unreadBadge = Color(0xFF25D366),
    onUnreadBadge = Color(0xFF0B141A),
    composerArea = Color(0xFFF0F2F5),
    composerField = Color(0xFFFFFFFF),
    placeholder = Color(0xFF8696A0),
    demoBannerBg = Color(0xFFFFF3C4),
    demoBannerFg = Color(0xFF6B4E00),
    dialogSurface = Color(0xFFFFFFFF),
    danger = Color(0xFFC62828),
    scrim = Color(0xFF0B141A),
)

val DarkWaPalette = WaPalette(
    isDark = true,
    appBackground = Color(0xFF0B141A),
    rail = Color(0xFF111B21),
    railSelected = Color(0xFF2A3942),
    railIcon = Color(0xFF8696A0),
    railIconSelected = Color(0xFFE9EDEF),
    panel = Color(0xFF111B21),
    header = Color(0xFF111B21),
    divider = Color(0xFF222D34),
    textPrimary = Color(0xFFE9EDEF),
    textSecondary = Color(0xFF8696A0),
    textMuted = Color(0xFF8696A0),
    accent = Color(0xFF21C063),
    accentButton = Color(0xFF25D366),
    onAccentButton = Color(0xFF0B141A),
    incomingBubble = Color(0xFF202C33),
    outgoingBubble = Color(0xFF005C4B),
    bubbleText = Color(0xFFE9EDEF),
    bubbleMeta = Color(0xFF8696A0),
    tickRead = Color(0xFF53BDEB),
    tickMuted = Color(0xFF8696A0),
    wallpaper = Color(0xFF0B141A),
    wallpaperInk = Color(0xFF17242D),
    searchField = Color(0xFF202C33),
    selectedRow = Color(0xFF2A3942),
    chipBorder = Color(0xFF3B4A54),
    chipSelectedBg = Color(0xFF103529),
    chipSelectedBorder = Color(0xFF21C063),
    chipSelectedText = Color(0xFF21C063),
    unreadBadge = Color(0xFF25D366),
    onUnreadBadge = Color(0xFF0B141A),
    composerArea = Color(0xFF202C33),
    composerField = Color(0xFF2A3942),
    placeholder = Color(0xFF8696A0),
    demoBannerBg = Color(0xFF2F2A18),
    demoBannerFg = Color(0xFFF5D88A),
    dialogSurface = Color(0xFF202C33),
    danger = Color(0xFFFF8A80),
    scrim = Color(0xFF000000),
)

val LocalWaPalette = staticCompositionLocalOf { LightWaPalette }
val LocalReduceMotion = staticCompositionLocalOf { false }

object WaType {
    val brand = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        letterSpacing = (-0.2).sp,
    )
    val pageTitle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        letterSpacing = (-0.3).sp,
    )
    val section = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
    )
    val chatName = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 21.sp,
    )
    val preview = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
    )
    val meta = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 11.5.sp,
        lineHeight = 15.sp,
    )
    val bubble = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.5.sp,
        lineHeight = 20.sp,
    )
    val bubbleMeta = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 10.5.sp,
        lineHeight = 13.sp,
    )
    val body = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.5.sp,
        lineHeight = 21.sp,
    )
    val bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    )
}

@Composable
fun WaWebTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkWaPalette else LightWaPalette
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccentButton,
            secondary = palette.accent,
            background = palette.appBackground,
            onBackground = palette.textPrimary,
            surface = palette.panel,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.searchField,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.divider,
            error = palette.danger,
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            secondary = palette.accent,
            background = palette.appBackground,
            onBackground = palette.textPrimary,
            surface = palette.panel,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.searchField,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.divider,
            error = palette.danger,
        )
    }
    val context = LocalContext.current
    val reduceMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        }.getOrDefault(false)
    }
    CompositionLocalProvider(
        LocalWaPalette provides palette,
        LocalReduceMotion provides reduceMotion,
    ) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
