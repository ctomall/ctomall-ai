package com.ctomall.waweb

import android.content.Intent
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * One-shot in-app navigation requests from notification taps / explicit intents.
 * MainActivity feeds Intent extras in; Compose consumes the StateFlow values.
 */
object AppIntents {
    const val EXTRA_OPEN_CHAT = "com.ctomall.waweb.OPEN_CHAT"
    const val EXTRA_OPEN_UPDATES = "com.ctomall.waweb.OPEN_UPDATES"

    val openChat = MutableStateFlow<String?>(null)
    val openUpdates = MutableStateFlow(false)

    fun handle(intent: Intent?) {
        if (intent == null) return
        val chatId = intent.getStringExtra(EXTRA_OPEN_CHAT)
        if (!chatId.isNullOrBlank()) {
            openChat.value = chatId
            intent.removeExtra(EXTRA_OPEN_CHAT)
        }
        if (intent.getBooleanExtra(EXTRA_OPEN_UPDATES, false)) {
            openUpdates.value = true
            intent.removeExtra(EXTRA_OPEN_UPDATES)
        }
    }

    fun consumeChat(chatId: String) {
        if (openChat.value == chatId) openChat.value = null
    }

    fun consumeUpdates() {
        openUpdates.value = false
    }
}
