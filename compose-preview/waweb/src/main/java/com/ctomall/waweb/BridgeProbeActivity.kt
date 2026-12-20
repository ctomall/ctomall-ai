package com.ctomall.waweb

import android.app.Activity
import android.os.Bundle
import android.util.Log
import com.wa.bridge.whatsbridge.Whatsbridge

/**
 * Temporary local-only probe for the MIT whatsbridge JNI library.
 * It initializes the bridge in the app's filesDir and logs bridge events.
 * Not part of the normal demo UI launch path.
 */
class BridgeProbeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tag = "MITPROBE"
        Log.i(tag, "START filesDir=${filesDir.absolutePath}")
        try {
            Whatsbridge.initClient(filesDir.absolutePath) { eventType, payloadJson ->
                Log.i(tag, "EVENT type=$eventType payload=${payloadJson.take(1800)}")
            }
            Log.i(
                tag,
                "INIT_RETURNED loaded=${Whatsbridge.isNativeLoaded} loggedIn=${Whatsbridge.isLoggedIn()} " +
                    "connected=${Whatsbridge.isConnected()} own=${Whatsbridge.getOwnJID()} " +
                    "loadError=${Whatsbridge.nativeLoadError?.message}"
            )
            val sendJid = intent?.getStringExtra("sendJid")
            val sendText = intent?.getStringExtra("sendText")
            if (!sendJid.isNullOrBlank() && !sendText.isNullOrBlank()) {
                Thread {
                    try {
                        val deadline = System.currentTimeMillis() + 30_000
                        while (!Whatsbridge.isConnected() && System.currentTimeMillis() < deadline) {
                            Thread.sleep(500)
                        }
                        val clientId = Whatsbridge.generateMessageId()
                        Log.i(tag, "SEND_START jid=$sendJid clientId=$clientId connected=${Whatsbridge.isConnected()}")
                        val sentId = Whatsbridge.sendTextMessage(
                            sendJid, sendText, "", "", "", "", false, "", clientId, 0
                        )
                        Log.i(tag, "SEND_RESULT returned=$sentId")
                    } catch (t: Throwable) {
                        Log.e(tag, "SEND_FAILED", t)
                    }
                }.start()
            }
        } catch (t: Throwable) {
            Log.e(tag, "INIT_FAILED", t)
        }
    }
}
