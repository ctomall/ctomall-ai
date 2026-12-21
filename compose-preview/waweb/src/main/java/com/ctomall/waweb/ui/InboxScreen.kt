package com.ctomall.waweb.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ctomall.waweb.R
import com.ctomall.waweb.data.AvatarTone
import com.ctomall.waweb.data.ChatFilter
import com.ctomall.waweb.data.ConnectionState
import com.ctomall.waweb.data.WebChat
import com.ctomall.waweb.data.WebUiState
import com.ctomall.waweb.data.inboxOrder
import com.ctomall.waweb.data.matches

enum class RailDestination {
    Chats,
    Status,
    Calls,
    Communities,
    Channels,
}

@Composable
fun WaRail(
    selected: RailDestination,
    onSelect: (RailDestination) -> Unit,
    onOpenAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWaPalette.current
    val profileLabel = stringResource(R.string.rail_profile)
    Column(
        modifier = modifier
            .width(64.dp)
            .fillMaxHeight()
            .background(palette.rail)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        RailItem(
            destination = RailDestination.Chats,
            selected = selected == RailDestination.Chats,
            icon = Icons.Filled.ChatBubble,
            idleIcon = Icons.Outlined.ChatBubbleOutline,
            label = stringResource(R.string.rail_chats),
            onClick = onSelect,
        )
        RailItem(
            destination = RailDestination.Status,
            selected = selected == RailDestination.Status,
            icon = Icons.Outlined.RadioButtonUnchecked,
            idleIcon = Icons.Outlined.RadioButtonUnchecked,
            label = stringResource(R.string.rail_status),
            onClick = onSelect,
        )
        RailItem(
            destination = RailDestination.Calls,
            selected = selected == RailDestination.Calls,
            icon = Icons.Outlined.Call,
            idleIcon = Icons.Outlined.Call,
            label = stringResource(R.string.rail_calls),
            onClick = onSelect,
        )
        Spacer(Modifier.height(8.dp))
        RailItem(
            destination = RailDestination.Communities,
            selected = selected == RailDestination.Communities,
            icon = Icons.Outlined.Groups,
            idleIcon = Icons.Outlined.Groups,
            label = stringResource(R.string.rail_communities),
            onClick = onSelect,
        )
        RailItem(
            destination = RailDestination.Channels,
            selected = selected == RailDestination.Channels,
            icon = Icons.Outlined.Campaign,
            idleIcon = Icons.Outlined.Campaign,
            label = stringResource(R.string.rail_channels),
            onClick = onSelect,
        )
        Spacer(Modifier.weight(1f))
        RailItem(
            destination = RailDestination.Chats,
            selected = false,
            icon = Icons.Outlined.Settings,
            idleIcon = Icons.Outlined.Settings,
            label = stringResource(R.string.rail_settings),
            onClick = { onOpenAccount() },
        )
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onOpenAccount)
                .semantics { contentDescription = profileLabel },
            contentAlignment = Alignment.Center,
        ) {
            WaAvatar(
                name = "You",
                tone = AvatarTone.Slate,
                isGroup = false,
                size = 32.dp,
            )
        }
    }
}

@Composable
private fun RailItem(
    destination: RailDestination,
    selected: Boolean,
    icon: ImageVector,
    idleIcon: ImageVector,
    label: String,
    onClick: (RailDestination) -> Unit,
) {
    val palette = LocalWaPalette.current
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) palette.railSelected else Color.Transparent)
            .semantics {
                this.selected = selected
                contentDescription = label
            }
            .clickable(role = Role.Tab) {
                onClick(destination)
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (selected) icon else idleIcon,
            contentDescription = null,
            tint = if (selected) palette.railIconSelected else palette.railIcon,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
fun ChatListPane(
    state: WebUiState,
    query: String,
    onQueryChange: (String) -> Unit,
    filter: ChatFilter,
    onFilterChange: (ChatFilter) -> Unit,
    showArchived: Boolean,
    onShowArchived: (Boolean) -> Unit,
    onOpenChat: (String) -> Unit,
    onNewChat: () -> Unit,
    onOpenDemoControls: () -> Unit,
    updateAvailableVersion: String? = null,
    onOpenUpdates: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWaPalette.current
    val archived = state.archivedChats
    val visible = remember(state.chats, state.archivedChats, query, filter, showArchived) {
        state.chats
            .filter { it.isArchived == showArchived }
            .filter { it.matches(query, filter) }
            .inboxOrder()
    }
    Column(modifier = modifier.background(palette.panel)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.app_header),
                style = WaType.brand.copy(fontSize = 22.sp),
                color = palette.textPrimary,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
            WaIconButton(
                icon = Icons.Outlined.AddComment,
                contentDescription = stringResource(R.string.new_chat),
                onClick = onNewChat,
                tint = palette.textSecondary,
            )
            WaIconButton(
                icon = Icons.Outlined.MoreVert,
                contentDescription = stringResource(R.string.more_options),
                onClick = onOpenDemoControls,
                tint = palette.textSecondary,
            )
        }
        ChatSearchField(
            query = query,
            onQueryChange = onQueryChange,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        if (!updateAvailableVersion.isNullOrBlank() && onOpenUpdates != null) {
            Spacer(Modifier.height(8.dp))
            UpdateAvailableBanner(
                versionName = updateAvailableVersion,
                onClick = onOpenUpdates,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ChatFilter.values().forEach { option ->
                WaFilterChip(
                    label = stringResource(
                        when (option) {
                            ChatFilter.All -> R.string.filter_all
                            ChatFilter.Unread -> R.string.filter_unread
                            ChatFilter.Favorites -> R.string.filter_favorites
                            ChatFilter.Groups -> R.string.filter_groups
                        },
                    ),
                    selected = filter == option,
                    onClick = { onFilterChange(option) },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        if (state.isDemoTransport) {
            DemoBanner(
                onClick = onOpenDemoControls,
            )
        }
        HorizontalDivider(color = palette.divider, thickness = 1.dp)
        if (showArchived) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { onShowArchived(false) }
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.ArrowBack,
                    contentDescription = null,
                    tint = palette.textSecondary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.back_to_chats),
                    style = WaType.section,
                    color = palette.accent,
                )
            }
            HorizontalDivider(color = palette.divider, thickness = 1.dp)
        } else if (archived.isNotEmpty()) {
            ArchivedRow(
                count = archived.size,
                onClick = { onShowArchived(true) },
            )
            HorizontalDivider(color = palette.divider, thickness = 1.dp)
        }

        if (visible.isEmpty()) {
            EmptyChatList(
                hasQuery = query.isNotBlank(),
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(
                    items = visible,
                    key = { it.id },
                ) { chat ->
                    ChatRow(
                        chat = chat,
                        typingName = state.typingByChat[chat.id],
                        selected = state.activeChatId == chat.id,
                        onClick = { onOpenChat(chat.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWaPalette.current
    val searchPlaceholder = stringResource(R.string.search_chats)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(palette.searchField)
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = null,
            tint = palette.textMuted,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(
                    text = searchPlaceholder,
                    color = palette.placeholder,
                    style = WaType.body.copy(fontSize = 14.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = WaType.body.copy(fontSize = 14.sp, color = palette.textPrimary),
                cursorBrush = SolidColor(palette.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = searchPlaceholder },
            )
        }
        if (query.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { onQueryChange("") },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = stringResource(R.string.clear_search),
                    tint = palette.textMuted,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun ArchivedRow(
    count: Int,
    onClick: () -> Unit,
) {
    val palette = LocalWaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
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
                imageVector = Icons.Outlined.Archive,
                contentDescription = null,
                tint = palette.railIconSelected,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(13.dp))
        Text(
            text = stringResource(R.string.archived),
            style = WaType.section,
            color = palette.textPrimary,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = stringResource(R.string.archived_count, count),
            style = WaType.meta.copy(fontSize = 12.sp),
            color = palette.textSecondary,
        )
    }
}

@Composable
private fun ChatRow(
    chat: WebChat,
    typingName: String?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalWaPalette.current
    val typing = typingName != null
    val foreground = if (selected) palette.selectedRow else Color.Transparent
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(foreground)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 73.dp)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AvatarPreviewForChat(chat, size = 49.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = chat.name,
                    style = WaType.chatName,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (chat.isMuted) {
                    Icon(
                        imageVector = Icons.Outlined.VolumeOff,
                        contentDescription = null,
                        tint = palette.textMuted,
                        modifier = Modifier
                            .padding(start = 4.dp)
                            .size(14.dp),
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = chatTimeLabel(chat.lastTimestamp),
                    style = WaType.meta.copy(fontSize = 11.5.sp),
                    color = if (chat.unreadCount > 0) palette.accent else palette.textSecondary,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (chat.lastFromMe && chat.lastStatus != null) {
                    StatusTicks(chat.lastStatus)
                    Spacer(Modifier.width(3.dp))
                }
                Text(
                    text = if (typing) stringResource(R.string.typing) else chat.lastText,
                    style = WaType.preview,
                    color = if (typing) palette.accent else palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (chat.isMuted && chat.unreadCount > 0) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Outlined.VolumeOff,
                        contentDescription = null,
                        tint = palette.textMuted,
                        modifier = Modifier.size(16.dp),
                    )
                } else if (chat.unreadCount > 0) {
                    Spacer(Modifier.width(6.dp))
                    UnreadBadge(chat.unreadCount)
                }
            }
        }
    }
}

@Composable
private fun EmptyChatList(
    hasQuery: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalWaPalette.current
    Column(
        modifier = modifier.padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.SearchOff,
            contentDescription = null,
            tint = palette.textMuted,
            modifier = Modifier.size(38.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(if (hasQuery) R.string.no_results else R.string.no_chats_title),
            style = WaType.section.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(if (hasQuery) R.string.no_results_body else R.string.no_chats_body),
            style = WaType.bodySmall,
            color = palette.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun ConversationPlaceholder(modifier: Modifier = Modifier) {
    val palette = LocalWaPalette.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.appBackground)
            .padding(horizontal = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(palette.accentButton.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.ChatBubbleOutline,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(40.dp),
            )
        }
        Spacer(Modifier.height(22.dp))
        Text(
            text = stringResource(R.string.empty_chat_title),
            style = WaType.pageTitle.copy(fontSize = 26.sp),
            color = palette.textPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.empty_chat_body),
            style = WaType.body,
            color = palette.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 360.dp),
        )
        Spacer(Modifier.height(34.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = palette.textMuted,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.empty_chat_encrypted),
                style = WaType.bodySmall.copy(fontSize = 12.sp),
                color = palette.textMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}
