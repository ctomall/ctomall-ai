package com.ctomall.ai;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;

import com.glass.chat.StoreKey;
import com.glass.chat.WaNative;

/**
 * Foreground service around the real embedded whatsapp-rust bridge
 * (the existing Ctomall glassbridge .so, v0.7.x baseline).
 *
 * v0.2 uses it for real pairing / QR / connection status. The H5 chat and AI
 * content remain clearly-labelled demo data until they are wired to the
 * bridge's chat API in the next iteration.
 */
public class BridgeService extends Service {
    private static final String CHANNEL_ID = "bridge";
    private static final int NOTIFICATION_ID = 41;

    public static void start(Context context) {
        Intent intent = new Intent(context, BridgeService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent);
        } else {
            context.startService(intent);
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        createChannel();

        Intent open = new Intent(this, com.ctomall.ai.compose.MainActivity.class);
        PendingIntent pending = PendingIntent.getActivity(
                this,
                0,
                open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);
        Notification notification = builder
                .setContentTitle("Ctomall AI")
                .setContentText("真实 WhatsApp 桥接保持连接中")
                .setSmallIcon(android.R.drawable.stat_notify_sync)
                .setContentIntent(pending)
                .setOngoing(true)
                .build();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }

        if (WaNative.isLoaded()) {
            final String dir = getFilesDir().getAbsolutePath();
            new Thread(() -> {
                WaNative.setStoreKey(StoreKey.hex(getApplicationContext()));
                android.util.Log.i("CtomallAI", "embedded bridge version: " + WaNative.version());
                android.util.Log.i("CtomallAI", "embedded bridge start: " + WaNative.start(dir, 8788));
            }, "ctomall-bridge-start").start();
        } else {
            android.util.Log.w("CtomallAI", "glassbridge native library is not loadable");
        }
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager == null) return;
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "真实桥接",
                NotificationManager.IMPORTANCE_LOW);
        channel.setDescription("保持 whatsapp-rust 内嵌桥连接，避免息屏掉线");
        channel.setShowBadge(false);
        manager.createNotificationChannel(channel);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
