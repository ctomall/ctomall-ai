package com.ctomall.waweb

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat

/** Tracks whether the main Activity is visible; notifications only fire in background. */
object AppVisibility {
    @Volatile
    var isForeground: Boolean = false
}

object BridgeNotifier {
    const val CHANNEL_KEEPALIVE = "bridge_keepalive"
    const val CHANNEL_INCOMING = "incoming_messages"
    const val CHANNEL_READ = "read_receipts"
    const val CHANNEL_UPDATES = "app_updates"
    private const val KEEPALIVE_ID = 41
    private const val TAG = "BridgeNotifier"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < 26) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_KEEPALIVE, "连接保活", NotificationManager.IMPORTANCE_LOW).apply {
                description = "保持真实 WhatsApp 桥接连接"
                setShowBadge(false)
            },
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_INCOMING, "新消息通知", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "真实入站消息提醒"
            },
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_READ, "已读回执通知", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "对方已读提醒"
            },
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_UPDATES, "应用更新", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "自动检查到新版本时提醒"
            },
        )
    }

    private fun contentIntent(
        context: Context,
        requestCode: Int,
        chatId: String? = null,
        openUpdates: Boolean = false,
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (!chatId.isNullOrBlank()) putExtra(AppIntents.EXTRA_OPEN_CHAT, chatId)
            if (openUpdates) putExtra(AppIntents.EXTRA_OPEN_UPDATES, true)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun buildKeepAlive(context: Context): Notification =
        NotificationCompat.Builder(context, CHANNEL_KEEPALIVE)
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setContentTitle("Ctomall AI")
            .setContentText("正在保持 WhatsApp 连接")
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(contentIntent(context, 41))
            .build()

    /** Generic redacted notification shown on a secure lock screen instead of message content. */
    private fun publicVersion(context: Context, text: String): Notification =
        NotificationCompat.Builder(context, CHANNEL_KEEPALIVE)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle("Ctomall AI")
            .setContentText(text)
            .setOnlyAlertOnce(true)
            .build()

    fun startForeground(service: Service) {
        ensureChannels(service)
        val notification = buildKeepAlive(service)
        if (Build.VERSION.SDK_INT >= 29) {
            service.startForeground(KEEPALIVE_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            service.startForeground(KEEPALIVE_ID, notification)
        }
    }

    /** Called by the bridge for a live incoming text message while the app is in background. */
    fun notifyIncoming(
        context: Context,
        chatId: String,
        chatName: String,
        messageId: String,
        senderName: String?,
        text: String,
    ) {
        if (AppVisibility.isForeground) return
        if (text.isBlank()) return
        runCatching {
            ensureChannels(context)
            val title = chatName.ifBlank { "新消息" }
            val body = if (senderName.isNullOrBlank()) text else "$senderName: $text"
            val notification = NotificationCompat.Builder(context, CHANNEL_INCOMING)
                .setSmallIcon(android.R.drawable.stat_notify_chat)
                .setContentTitle(title)
                .setContentText(body.take(160))
                .setStyle(NotificationCompat.BigTextStyle().bigText(body.take(600)))
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                .setPublicVersion(publicVersion(context, "有新消息"))
                .setContentIntent(contentIntent(context, 1001, chatId = chatId))
                .build()
            context.getSystemService(NotificationManager::class.java)
                ?.notify(("msg:$chatId:$messageId").hashCode(), notification)
        }.onFailure { Log.w(TAG, "notifyIncoming failed: ${it.message}") }
    }

    /** Called when a peer READ receipt actually advances an outgoing message while in background. */
    fun notifyRead(context: Context, chatId: String, chatName: String) {
        if (AppVisibility.isForeground) return
        runCatching {
            ensureChannels(context)
            val notification = NotificationCompat.Builder(context, CHANNEL_READ)
                .setSmallIcon(android.R.drawable.stat_notify_chat)
                .setContentTitle("Ctomall AI")
                .setContentText("对方已读你在「${chatName.ifBlank { "会话" }}」发送的消息")
                .setAutoCancel(true)
                .setSilent(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                .setPublicVersion(publicVersion(context, "有新的已读回执"))
                .setContentIntent(contentIntent(context, 1002, chatId = chatId))
                .build()
            context.getSystemService(NotificationManager::class.java)
                ?.notify(("read:$chatId").hashCode(), notification)
        }.onFailure { Log.w(TAG, "notifyRead failed: ${it.message}") }
    }

    /** Automatic update checker found a newer release; always notify (manual check stays available). */
    fun notifyUpdateAvailable(context: Context, versionName: String) {
        runCatching {
            ensureChannels(context)
            val notification = NotificationCompat.Builder(context, CHANNEL_UPDATES)
                .setSmallIcon(android.R.drawable.stat_notify_sync)
                .setContentTitle("Ctomall AI 更新")
                .setContentText("发现新版本 $versionName，点击检查更新")
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                .setPublicVersion(publicVersion(context, "有新版本可用"))
                .setContentIntent(contentIntent(context, 1003, openUpdates = true))
                .build()
            context.getSystemService(NotificationManager::class.java)?.notify(9001, notification)
        }.onFailure { Log.w(TAG, "notifyUpdateAvailable failed: ${it.message}") }
    }
}

/** Foreground service keeping the process (and therefore the native bridge) alive in background. */
class BridgeKeepAliveService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        BridgeNotifier.ensureChannels(this)
        AutoUpdateScheduler.maybeCheck(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        runCatching { BridgeNotifier.startForeground(this) }
            .onFailure { Log.w("BridgeKeepAlive", "startForeground failed: ${it.message}") }
        return START_STICKY
    }

    companion object {
        fun start(context: Context) {
            runCatching {
                context.startForegroundService(Intent(context, BridgeKeepAliveService::class.java))
            }.onFailure { Log.w("BridgeKeepAlive", "start failed: ${it.message}") }
        }
    }
}
