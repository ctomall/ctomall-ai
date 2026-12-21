package com.ctomall.waweb.ui

import androidx.compose.foundation.background
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Done
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SystemUpdateAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ctomall.waweb.R
import com.ctomall.waweb.data.AvatarTone
import com.ctomall.waweb.data.MessageStatus
import com.ctomall.waweb.data.WebChat

fun initialsFor(name: String): String {
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        words.isEmpty() -> "?"
        words.size == 1 -> words[0].take(1).uppercase()
        else -> (words[0].take(1) + words[1].take(1)).uppercase()
    }
}

fun toneColor(tone: AvatarTone): Color = when (tone) {
    AvatarTone.Green -> Color(0xFF0C7C66)
    AvatarTone.Blue -> Color(0xFF2F6FA8)
    AvatarTone.Violet -> Color(0xFF7353B5)
    AvatarTone.Amber -> Color(0xFF9C6200)
    AvatarTone.Rose -> Color(0xFFB34870)
    AvatarTone.Teal -> Color(0xFF0F777C)
    AvatarTone.Indigo -> Color(0xFF4856A6)
    AvatarTone.Slate -> Color(0xFF5E6B75)
    AvatarTone.Coral -> Color(0xFFA95743)
}

@Composable
fun WaAvatar(
    name: String,
    tone: AvatarTone,
    isGroup: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 49.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(toneColor(tone)),
        contentAlignment = Alignment.Center,
    ) {
        if (isGroup) {
            Icon(
                imageVector = Icons.Outlined.Groups,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.54f),
            )
        } else {
            Text(
                text = initialsFor(name),
                color = Color.White,
                fontSize = (size.value * 0.35f).sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun WaIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = LocalWaPalette.current.textSecondary,
    enabled: Boolean = true,
    iconSize: Dp = 24.dp,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else tint.copy(alpha = 0.38f),
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun WaFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWaPalette.current
    val shape = RoundedCornerShape(50)
    Box(
        modifier = modifier
            .heightIn(min = 32.dp)
            .clip(shape)
            .background(if (selected) palette.chipSelectedBg else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (selected) palette.chipSelectedBorder else palette.chipBorder,
                shape = shape,
            )
            .semantics { this.selected = selected }
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) palette.chipSelectedText else palette.textSecondary,
            fontSize = 13.sp,
            lineHeight = 16.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
fun DemoBanner(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWaPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.demoBannerBg)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 14.dp, end = 10.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = palette.demoBannerFg,
            modifier = Modifier.size(17.dp),
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = stringResource(R.string.demo_data),
            style = WaType.bodySmall.copy(
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = palette.demoBannerFg,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = palette.demoBannerFg,
            modifier = Modifier.size(19.dp),
        )
    }
}

@Composable
fun UpdateAvailableBanner(
    versionName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWaPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(palette.demoBannerBg)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = palette.demoBannerFg,
            modifier = Modifier.size(17.dp),
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = "发现新版本 $versionName · 查看更新",
            style = WaType.bodySmall.copy(
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = palette.demoBannerFg,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = palette.demoBannerFg,
            modifier = Modifier.size(19.dp),
        )
    }
}

/** Bottom navigation tabs (real destinations: chats, updates, settings). */
enum class HomeTab(val label: String) { Chats("聊天"), Updates("更新"), Settings("设置") }

/**
 * UI Motion (derived, not original prompt): selected-tab pop.
 * Only scale/alpha animate; reduced motion snaps to the final state.
 */
@Composable
fun WaBottomNav(
    selected: HomeTab,
    onSelect: (HomeTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWaPalette.current
    val reduceMotion = LocalReduceMotion.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.panel)
            .navigationBarsPadding()
            .padding(top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HomeTab.entries.forEach { tab ->
            val isSelected = tab == selected
            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1f else MotionTokens.NAV_ICON_SCALE_FROM,
                animationSpec = if (reduceMotion) {
                    tween(durationMillis = 0)
                } else {
                    spring(
                        dampingRatio = MotionTokens.NAV_DAMPING,
                        stiffness = MotionTokens.NAV_STIFFNESS,
                    )
                },
                label = "bottomTabScale",
            )
            val indicatorAlpha by animateFloatAsState(
                targetValue = if (isSelected) 1f else 0f,
                animationSpec = tween(if (reduceMotion) 0 else MotionTokens.NAV_FADE_MS),
                label = "bottomTabIndicator",
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(role = Role.Tab, onClick = { onSelect(tab) })
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(RoundedCornerShape(50))
                        .background(palette.accent.copy(alpha = 0.14f * indicatorAlpha))
                        .padding(horizontal = 16.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = when (tab) {
                            HomeTab.Chats -> Icons.Outlined.ChatBubbleOutline
                            HomeTab.Updates -> Icons.Outlined.SystemUpdateAlt
                            HomeTab.Settings -> Icons.Outlined.Settings
                        },
                        contentDescription = tab.label,
                        tint = if (isSelected) palette.accent else palette.textSecondary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.size(2.dp))
                Text(
                    text = tab.label,
                    style = WaType.bodySmall.copy(
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    color = if (isSelected) palette.accent else palette.textSecondary,
                )
            }
        }
    }
}

@Composable
fun StatusTicks(
    status: MessageStatus,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWaPalette.current
    val label = stringResource(
        when (status) {
            MessageStatus.Sending -> R.string.message_sending
            MessageStatus.Sent -> R.string.message_sent
            MessageStatus.Delivered -> R.string.message_delivered
            MessageStatus.Read -> R.string.message_read
            MessageStatus.Failed -> R.string.message_failed
        },
    )
    val (icon, tint) = when (status) {
        MessageStatus.Sending -> Icons.Outlined.Schedule to palette.tickMuted
        MessageStatus.Sent -> Icons.Outlined.Done to palette.tickMuted
        MessageStatus.Delivered -> Icons.Outlined.DoneAll to palette.tickMuted
        MessageStatus.Read -> Icons.Outlined.DoneAll to palette.tickRead
        MessageStatus.Failed -> Icons.Outlined.ErrorOutline to palette.danger
    }
    Icon(
        imageVector = icon,
        contentDescription = label,
        tint = tint,
        modifier = modifier.size(15.dp),
    )
}

@Composable
fun AvatarPreviewForChat(chat: WebChat, size: Dp = 49.dp) {
    WaAvatar(
        name = chat.name,
        tone = chat.avatarTone,
        isGroup = chat.isGroup,
        size = size,
    )
}

@Composable
fun UnreadBadge(count: Int, modifier: Modifier = Modifier) {
    val palette = LocalWaPalette.current
    val text = if (count > 99) "99+" else count.toString()
    Box(
        modifier = modifier
            .heightIn(min = 20.dp)
            .clip(RoundedCornerShape(50))
            .background(palette.unreadBadge)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = palette.onUnreadBadge,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

@Composable
fun PillBadge(text: String, modifier: Modifier = Modifier) {
    val palette = LocalWaPalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(palette.demoBannerBg)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = palette.demoBannerFg,
            fontSize = 10.5.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
