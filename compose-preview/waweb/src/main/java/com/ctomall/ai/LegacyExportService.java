package com.ctomall.ai;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.IBinder;
import android.os.Process;
import android.util.Log;

import com.glass.chat.StoreKey;
import com.glass.chat.WaNative;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * One-time export from the previous glassbridge's own decrypted local API.
 * Runs in its own process (:legacyexport) so the old native bridge can be
 * stopped by killing just this process before the MIT whatsbridge starts.
 */
public class LegacyExportService extends Service {
    private static final String TAG = "LegacyExport";
    private static final String CHANNEL_ID = "legacy_export";
    private static final int NOTIF_ID = 43;
    private static final int PORT = 8791;
    private volatile boolean running = false;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        createChannel();
    }

    private void createChannel() {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager == null) return;
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "历史迁移", NotificationManager.IMPORTANCE_LOW);
        channel.setDescription("一次性迁移旧聊天记录");
        channel.setShowBadge(false);
        manager.createNotificationChannel(channel);
    }

    private Notification buildNotification() {
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);
        return builder.setContentTitle("Ctomall AI")
                .setContentText("正在迁移旧聊天记录…")
                .setSmallIcon(android.R.drawable.stat_notify_sync)
                .setOngoing(true)
                .build();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (running) return START_NOT_STICKY;
        running = true;
        try {
            Notification n = buildNotification();
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
            } else {
                startForeground(NOTIF_ID, n);
            }
        } catch (Throwable t) {
            Log.w(TAG, "startForeground failed: " + t.getMessage());
        }
        new Thread(() -> {
            try {
                exportSeed();
            } catch (Throwable t) {
                Log.e(TAG, "legacy export failed", t);
            } finally {
                try { stopForeground(true); } catch (Throwable ignored) {}
                try { stopSelf(); } catch (Throwable ignored) {}
                Process.killProcess(Process.myPid());
            }
        }, "legacy-export").start();
        return START_NOT_STICKY;
    }

    private void exportSeed() throws Exception {
        File dir = getFilesDir();
        File seed = new File(dir, "ctomall_seed_v1.json");
        File cache = new File(dir, "ctomall_cache_v1.json");
        File glass = new File(dir, "glass.db");
        if ((seed.exists() && seed.length() > 0) || (cache.exists() && cache.length() > 0) || !glass.exists()) {
            Log.i(TAG, "skip: already has seed/cache or no legacy glass.db");
            return;
        }
        String key = StoreKey.hex(getApplicationContext());
        if (key == null || key.isEmpty()) {
            Log.w(TAG, "skip: store key unavailable");
            return;
        }
        WaNative.setStoreKey(key);
        Log.i(TAG, "starting legacy native bridge on port " + PORT);
        String start = WaNative.start(dir.getAbsolutePath(), PORT);
        Log.i(TAG, "legacy start=" + start);

        JSONObject chatsObj = null;
        JSONObject msgsObj = null;
        long deadline = System.currentTimeMillis() + 15_000L;
        while (System.currentTimeMillis() < deadline) {
            String c = httpGet("http://127.0.0.1:" + PORT + "/api/chats", 3000);
            String m = httpGet("http://127.0.0.1:" + PORT + "/api/messages", 8000);
            if (c != null && m != null) {
                try {
                    JSONObject co = new JSONObject(c);
                    JSONObject mo = new JSONObject(m);
                    if (co.optJSONArray("chats") != null && mo.optJSONArray("messages") != null) {
                        chatsObj = co;
                        msgsObj = mo;
                        break;
                    }
                } catch (Throwable ignored) {}
            }
            Thread.sleep(400);
        }
        if (chatsObj == null || msgsObj == null) {
            Log.w(TAG, "legacy API not ready on port " + PORT);
            return;
        }

        JSONArray oldChats = chatsObj.optJSONArray("chats");
        JSONArray oldMsgs = msgsObj.optJSONArray("messages");
        JSONObject names = new JSONObject();
        try {
            SharedPreferences sp = getApplicationContext()
                    .getSharedPreferences("compose_chat_names", MODE_PRIVATE);
            String raw = sp.getString("names", "");
            if (raw != null && raw.startsWith("{")) names = new JSONObject(raw);
        } catch (Throwable ignored) {}

        JSONArray chats = new JSONArray();
        for (int i = 0; i < oldChats.length(); i++) {
            JSONObject o = oldChats.optJSONObject(i);
            if (o == null) continue;
            String jid = o.optString("jid");
            if (jid.isEmpty()) continue;
            String name = o.optString("name", "");
            if (name.isEmpty() || "null".equals(name)) name = names.optString(jid, "");
            if (name.isEmpty()) {
                String u = jid.contains("@") ? jid.substring(0, jid.indexOf('@')) : jid;
                int cut = Math.max(0, u.length() - 6);
                name = "…" + u.substring(cut);
            }
            JSONObject c = new JSONObject();
            c.put("id", jid);
            c.put("name", name);
            c.put("lastText", o.optString("lastText", ""));
            c.put("lastTimestamp", o.optLong("lastAt", 0L));
            c.put("isGroup", jid.endsWith("@g.us"));
            chats.put(c);
        }

        JSONArray messages = new JSONArray();
        for (int i = 0; i < oldMsgs.length(); i++) {
            JSONObject o = oldMsgs.optJSONObject(i);
            if (o == null) continue;
            String id = o.optString("id");
            String chat = o.optString("chat");
            if (id.isEmpty() || chat.isEmpty()) continue;
            boolean fromMe = o.optBoolean("fromMe", false);
            String st = o.optString("status", "").toLowerCase();
            String status = "sent";
            if (fromMe) {
                if ("read".equals(st)) status = "read";
                else if ("delivered".equals(st)) status = "delivered";
                else if ("failed".equals(st) || "unconfirmed".equals(st)) status = "failed";
            }
            JSONObject m = new JSONObject();
            m.put("id", id);
            m.put("chatId", chat);
            m.put("fromMe", fromMe);
            m.put("text", o.optString("text", ""));
            m.put("timestamp", o.optLong("ts", 0L));
            m.put("status", status);
            String nm = o.optString("name", "");
            if (!nm.isEmpty() && !"null".equals(nm)) m.put("senderName", nm);
            messages.put(m);
        }

        JSONObject root = new JSONObject();
        root.put("version", 1);
        root.put("source", "legacy-auto-export");
        root.put("exportedAt", System.currentTimeMillis());
        root.put("chats", chats);
        root.put("messages", messages);
        File tmp = new File(dir, "ctomall_seed_v1.json.tmp");
        FileOutputStream fos = new FileOutputStream(tmp);
        fos.write(root.toString().getBytes(StandardCharsets.UTF_8));
        fos.close();
        if (seed.exists()) seed.delete();
        if (!tmp.renameTo(seed)) throw new java.io.IOException("seed rename failed");
        Log.i(TAG, "legacy export OK chats=" + chats.length() + " messages=" + messages.length());
    }

    private String httpGet(String url, int readMs) {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(1500);
            c.setReadTimeout(readMs);
            c.setUseCaches(false);
            int code = c.getResponseCode();
            if (code != 200) {
                Log.d(TAG, "GET " + url + " code=" + code);
                return null;
            }
            InputStream in = c.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            in.close();
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (Throwable t) {
            Log.d(TAG, "http error " + url + ": " + t.getMessage());
            return null;
        } finally {
            if (c != null) c.disconnect();
        }
    }
}
