package com.ctomall.waweb

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ctomall.waweb.data.DemoWhatsAppBridge
import com.ctomall.waweb.data.WebClientStore
import com.ctomall.waweb.data.WuppWhatsAppBridge
import com.ctomall.waweb.data.WhatsAppBridge
import java.io.File

class WebViewModel(application: Application) : AndroidViewModel(application) {
    private val bridge: WhatsAppBridge =
        if (!BuildConfig.PROTO_BUILD ||
            File(application.filesDir, "wa_rust.db").exists() ||
            File(application.filesDir, "wa_mobile.db").exists()
        ) {
            WuppWhatsAppBridge(application)
        } else {
            DemoWhatsAppBridge(viewModelScope, File(application.cacheDir, "demo_voice_note.wav"))
        }
    val store = WebClientStore(bridge, viewModelScope)

    init {
        store.start()
    }
}
