package com.ctomall.waweb.data

enum class ConnectionState {
    Starting,
    QrReady,
    Connected,
    Disconnected,
    Error,
}

enum class MessageStatus(val rank: Int) {
    Sending(0),
    Sent(1),
    Delivered(2),
    Read(3),
    Failed(4),
}

enum class MessageKind {
    Text,
    System,
}

enum class ChatFilter {
    All,
    Unread,
    Favorites,
    Groups,
}

enum class AvatarTone {
    Green,
    Blue,
    Violet,
    Amber,
    Rose,
    Teal,
    Indigo,
    Slate,
    Coral,
}

/**
 * A conversation row. The text fields mirror the latest message so the list can
 * be rendered before the full message history is loaded.
 */
data class WebChat(
    val id: String,
    val name: String,
    val lastText: String = "",
    val lastTimestamp: Long = 0L,
    val unreadCount: Int = 0,
    val isGroup: Boolean = false,
    val isPinned: Boolean = false,
    val isMuted: Boolean = false,
    val isFavorite: Boolean = false,
    val isArchived: Boolean = false,
    val lastFromMe: Boolean = false,
    val lastStatus: MessageStatus? = null,
    val avatarTone: AvatarTone = AvatarTone.Slate,
)

data class MessageReply(
    val messageId: String,
    val senderName: String?,
    val preview: String,
)

data class MessageReaction(
    val emoji: String,
    val senderKey: String,
    val senderName: String? = null,
    val fromMe: Boolean = false,
)

data class WebMessage(
    val id: String,
    val chatId: String,
    val fromMe: Boolean,
    val text: String,
    val timestamp: Long,
    val senderName: String? = null,
    val status: MessageStatus = MessageStatus.Sent,
    val replyTo: MessageReply? = null,
    val kind: MessageKind = MessageKind.Text,
    val edited: Boolean = false,
    val isRevoked: Boolean = false,
    val reactions: List<MessageReaction> = emptyList(),
    val msgType: String = "TEXT",
    val mimeType: String? = null,
    val fileName: String? = null,
    val durationSec: Int = 0,
    val localPath: String? = null,
    val mediaState: String? = null,
    val mediaError: String? = null,
)

fun WebChat.matches(query: String, filter: ChatFilter): Boolean {
    if (filter == ChatFilter.Unread && unreadCount <= 0) return false
    if (filter == ChatFilter.Favorites && !isFavorite) return false
    if (filter == ChatFilter.Groups && !isGroup) return false
    val needle = query.trim()
    if (needle.isEmpty()) return true
    return name.contains(needle, ignoreCase = true) ||
        lastText.contains(needle, ignoreCase = true)
}

/** Pinned chats first, then newest activity first. */
fun List<WebChat>.inboxOrder(): List<WebChat> =
    sortedWith(
        compareByDescending<WebChat> { it.isPinned }
            .thenByDescending { it.lastTimestamp }
            .thenBy { it.name.lowercase() },
    )
