package com.ctomall.waweb.data

/**
 * Clearly-labelled local demo content. These are not real WhatsApp chats and
 * never touch the network.
 */
object DemoFixtures {
    private const val MINUTE = 60_000L
    private const val HOUR = 60 * MINUTE
    private const val DAY = 24 * HOUR

    fun chats(now: Long = System.currentTimeMillis()): List<WebChat> = listOf(
        WebChat(
            id = "maya",
            name = "Maya Chen",
            lastText = "I'll book a table for two.",
            lastTimestamp = now - 3 * MINUTE,
            unreadCount = 2,
            isPinned = true,
            isFavorite = true,
            avatarTone = AvatarTone.Blue,
        ),
        WebChat(
            id = "design",
            name = "Design Crew",
            lastText = "Aisha: The updated screens are in Figma",
            lastTimestamp = now - 32 * MINUTE,
            isGroup = true,
            isPinned = true,
            avatarTone = AvatarTone.Violet,
        ),
        WebChat(
            id = "dad",
            name = "Dad",
            lastText = "Call me when you land ✈️",
            lastTimestamp = now - 70 * MINUTE,
            isFavorite = true,
            avatarTone = AvatarTone.Teal,
        ),
        WebChat(
            id = "weekend",
            name = "Weekend Trip",
            lastText = "Luca: I found a cabin with a fireplace",
            lastTimestamp = now - 3 * HOUR,
            unreadCount = 3,
            isGroup = true,
            avatarTone = AvatarTone.Amber,
        ),
        WebChat(
            id = "aisha",
            name = "Aisha Khan",
            lastText = "Anytime! Glad it helped.",
            lastTimestamp = now - 25 * HOUR,
            lastFromMe = true,
            lastStatus = MessageStatus.Delivered,
            avatarTone = AvatarTone.Rose,
        ),
        WebChat(
            id = "elena",
            name = "Elena Rossi",
            lastText = "Grazie! That made my day.",
            lastTimestamp = now - 29 * HOUR,
            avatarTone = AvatarTone.Green,
        ),
        WebChat(
            id = "luca",
            name = "Luca Bianchi",
            lastText = "I'll send the location in a bit.",
            lastTimestamp = now - 2 * DAY - 2 * HOUR,
            lastFromMe = true,
            lastStatus = MessageStatus.Delivered,
            avatarTone = AvatarTone.Slate,
        ),
        WebChat(
            id = "book-club",
            name = "Book Club",
            lastText = "Priya: Next month: The Left Hand of Darkness",
            lastTimestamp = now - 5 * DAY,
            isGroup = true,
            isArchived = true,
            avatarTone = AvatarTone.Indigo,
        ),
        WebChat(
            id = "old-projects",
            name = "Old Projects",
            lastText = "I've moved the files to the archive.",
            lastTimestamp = now - 14 * DAY,
            isGroup = true,
            isArchived = true,
            lastFromMe = true,
            lastStatus = MessageStatus.Read,
            avatarTone = AvatarTone.Coral,
        ),
    )

    fun messages(now: Long = System.currentTimeMillis(), voicePath: String? = null): Map<String, List<WebMessage>> {
        val mayaBase = listOf(
            msg("maya-1", "maya", false, "Maya Chen", "Hey! Are we still on for dinner tonight?", now - 27 * HOUR),
            msg("maya-2", "maya", true, null, "Absolutely. Same place as last time?", now - 26 * HOUR - 50 * MINUTE, MessageStatus.Read),
            msg("maya-3", "maya", false, "Maya Chen", "Yes! The little ramen place on 5th.", now - 26 * HOUR - 40 * MINUTE),
            msg("maya-4", "maya", false, "Maya Chen", "I heard they have a new spicy miso broth 🌶️", now - 26 * HOUR - 38 * MINUTE),
            msg(
                "maya-5", "maya", true, null, "Now I'm starving. 7pm?",
                now - 3 * HOUR, MessageStatus.Read,
                replyTo = reply("maya-4", "Maya Chen", "I heard they have a new spicy miso broth 🌶️"),
            ),
            msg("maya-6", "maya", false, "Maya Chen", "Perfect — see you at 7 then!", now - 4 * MINUTE),
            msg("maya-7", "maya", false, "Maya Chen", "I'll book a table for two.", now - 3 * MINUTE),
        )
        val maya = if (voicePath != null) {
            mayaBase + WebMessage(
                id = "maya-voice-demo",
                chatId = "maya",
                fromMe = false,
                text = "",
                timestamp = now - 2 * MINUTE,
                senderName = "Maya Chen",
                status = MessageStatus.Read,
                msgType = "PTT",
                mimeType = "audio/wav",
                durationSec = 2,
                localPath = voicePath,
                mediaState = "DOWNLOADED",
            )
        } else {
            mayaBase
        }
        val design = listOf(
            msg("design-1", "design", false, "Aisha Khan", "Morning everyone ☀️", now - 6 * HOUR),
            msg("design-2", "design", false, "Luca Bianchi", "Quick check: are we still aiming for Friday?", now - 5 * HOUR - 30 * MINUTE),
            msg("design-3", "design", true, null, "Yes — Friday morning works for me.", now - 5 * HOUR - 18 * MINUTE, MessageStatus.Read),
            msg("design-4", "design", false, "Aisha Khan", "Great. I'll finish the motion pass today.", now - 4 * HOUR - 42 * MINUTE),
            msg("design-5", "design", false, "Luca Bianchi", "I'll take one more look at the thread layout.", now - 4 * HOUR - 24 * MINUTE),
            msg("design-6", "design", false, "Aisha Khan", "The updated screens are in Figma", now - 32 * MINUTE),
        )
        val dad = listOf(
            msg("dad-1", "dad", false, "Dad", "Did you book your flight?", now - 20 * HOUR),
            msg("dad-2", "dad", true, null, "Booked it this morning. Landing around 6.", now - 19 * HOUR - 48 * MINUTE, MessageStatus.Read),
            msg("dad-3", "dad", false, "Dad", "Perfect. I'll pick you up.", now - 19 * HOUR - 30 * MINUTE),
            msg("dad-4", "dad", false, "Dad", "Call me when you land ✈️", now - 70 * MINUTE),
        )
        val weekend = listOf(
            msg("weekend-1", "weekend", false, "Sofia Marino", "Who's bringing the board games?", now - DAY - 5 * HOUR),
            msg("weekend-2", "weekend", true, null, "I can bring Catan and Uno.", now - DAY - 4 * HOUR - 48 * MINUTE, MessageStatus.Read),
            msg("weekend-3", "weekend", false, "Matteo Rinaldi", "I'm in for Saturday morning.", now - 5 * HOUR),
            msg("weekend-4", "weekend", false, "Sofia Marino", "I can drive — four seats free.", now - 4 * HOUR),
            msg("weekend-5", "weekend", false, "Luca Bianchi", "I found a cabin with a fireplace", now - 3 * HOUR),
        )
        val aisha = listOf(
            msg("aisha-1", "aisha", false, "Aisha Khan", "Could you send me the notes from today's call?", now - 27 * HOUR),
            msg(
                "aisha-2", "aisha", true, null, "Sent the notes — let me know what you think.",
                now - 26 * HOUR, MessageStatus.Read,
                replyTo = reply("aisha-1", "Aisha Khan", "Could you send me the notes from today's call?"),
            ),
            msg("aisha-3", "aisha", false, "Aisha Khan", "Got them, thank you! Super clear.", now - 25 * HOUR - 20 * MINUTE),
            msg("aisha-4", "aisha", true, null, "Anytime! Glad it helped.", now - 25 * HOUR, MessageStatus.Delivered),
        )
        val elena = listOf(
            msg("elena-1", "elena", false, "Elena Rossi", "Thank you for the lovely dinner!", now - 31 * HOUR),
            msg("elena-2", "elena", true, null, "Of course. Let's do it again soon.", now - 30 * HOUR, MessageStatus.Read),
            msg("elena-3", "elena", false, "Elena Rossi", "Grazie! That made my day.", now - 29 * HOUR),
        )
        val luca = listOf(
            msg("luca-1", "luca", false, "Luca Bianchi", "Are you around later?", now - 2 * DAY - 8 * HOUR),
            msg("luca-2", "luca", true, null, "I'll be free after 6.", now - 2 * DAY - 7 * HOUR - 48 * MINUTE, MessageStatus.Read),
            msg("luca-3", "luca", false, "Luca Bianchi", "Perfect. Let's grab coffee.", now - 2 * DAY - 7 * HOUR - 30 * MINUTE),
            msg("luca-4", "luca", true, null, "I'll send the location in a bit.", now - 2 * DAY - 2 * HOUR, MessageStatus.Delivered),
        )
        val bookClub = listOf(
            msg("book-1", "book-club", false, "Priya Nair", "Next month: The Left Hand of Darkness", now - 5 * DAY),
            msg("book-2", "book-club", true, null, "Adding it to my list.", now - 5 * DAY + HOUR, MessageStatus.Read),
        )
        val oldProjects = listOf(
            msg("old-1", "old-projects", false, "Jon Bell", "Are the handoff files still on the shared drive?", now - 14 * DAY - 2 * HOUR),
            msg("old-2", "old-projects", true, null, "I've moved the files to the archive.", now - 14 * DAY, MessageStatus.Read),
        )
        return mapOf(
            "maya" to maya,
            "design" to design,
            "dad" to dad,
            "weekend" to weekend,
            "aisha" to aisha,
            "elena" to elena,
            "luca" to luca,
            "book-club" to bookClub,
            "old-projects" to oldProjects,
        )
    }

    fun incomingText(chatId: String): String = when (chatId) {
        "maya" -> "Also, should I bring dessert? 🍰"
        "design" -> "Tiny update: the new icons are exported too."
        "dad" -> "Let me know when you're boarding."
        "weekend" -> "Forecast says clear skies on Saturday ☀️"
        "aisha" -> "I left a comment on the draft."
        "elena" -> "Are you free for lunch this week?"
        "luca" -> "Coffee place is open until 8."
        else -> "Just checking in 👋"
    }

    private fun msg(
        id: String,
        chatId: String,
        fromMe: Boolean,
        senderName: String?,
        text: String,
        timestamp: Long,
        status: MessageStatus = MessageStatus.Read,
        replyTo: MessageReply? = null,
    ) = WebMessage(
        id = id,
        chatId = chatId,
        fromMe = fromMe,
        senderName = senderName,
        text = text,
        timestamp = timestamp,
        status = if (fromMe) status else MessageStatus.Read,
        replyTo = replyTo,
    )

    private fun reply(messageId: String, senderName: String, preview: String) =
        MessageReply(messageId = messageId, senderName = senderName, preview = preview)
}
