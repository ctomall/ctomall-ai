package com.ctomall.ai;

import android.app.Activity;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.provider.Settings;

import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

/**
 * GitHub release manifest check + APK download + installer hand-off.
 *
 * Manifest format (same as the earlier Ctomall OTA manifest):
 * { versionCode, versionName, size, sha256, apkUrl, notes, publishedAt }
 */
public final class Updater {
    public static final String UPDATE_URL =
            "https://github.com/ctomall/ctomall-ai/releases/latest/download/update.json";
    public static final String USER_AGENT = "CtomallAI-Updater/0.1";

    public interface ProgressListener {
        void onProgress(long read, long total);
    }

    private Updater() {}

    private static HttpURLConnection openHttps(String endpoint, int connectTimeout, int readTimeout)
            throws Exception {
        URL current = new URL(endpoint);
        for (int hop = 0; hop < 6; hop += 1) {
            if (!"https".equalsIgnoreCase(current.getProtocol())) {
                throw new Exception("更新地址必须使用 HTTPS");
            }
            HttpURLConnection conn = (HttpURLConnection) current.openConnection();
            conn.setConnectTimeout(connectTimeout);
            conn.setReadTimeout(readTimeout);
            conn.setInstanceFollowRedirects(false);
            conn.setRequestProperty("User-Agent", USER_AGENT);
            conn.setRequestProperty("Accept", "application/json, application/octet-stream, */*");
            int code = conn.getResponseCode();
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                String location = conn.getHeaderField("Location");
                conn.disconnect();
                if (location == null || location.trim().isEmpty()) throw new Exception("重定向缺少 Location");
                current = new URL(current, location);
                continue;
            }
            if (code < 200 || code >= 300) {
                conn.disconnect();
                throw new Exception("HTTP " + code);
            }
            return conn;
        }
        throw new Exception("重定向次数过多");
    }

    public static JSONObject fetch(String endpoint) throws Exception {
        HttpURLConnection conn = openHttps(endpoint, 8000, 12000);
        try {
            StringBuilder body = new StringBuilder();
            try (InputStream in = new BufferedInputStream(conn.getInputStream())) {
                byte[] buffer = new byte[4096];
                int read;
                while ((read = in.read(buffer)) > 0) body.append(new String(buffer, 0, read, StandardCharsets.UTF_8));
            }
            JSONObject json = new JSONObject(body.toString());
            String apkUrl = json.optString("apkUrl", "");
            if (apkUrl.length() > 0 && !apkUrl.startsWith("http")) {
                json.put("apkUrl", new URL(new URL(endpoint), apkUrl).toString());
            }
            return json;
        } finally {
            conn.disconnect();
        }
    }

    public static String currentVersionName(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (Exception error) {
            return "?";
        }
    }

    public static int currentVersionCode(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionCode;
        } catch (Exception error) {
            return 0;
        }
    }

    public static File downloadDir(Context context) {
        File dir = context.getExternalFilesDir(null);
        if (dir == null) dir = context.getFilesDir();
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    public static File download(Context context, JSONObject manifest, ProgressListener listener) throws Exception {
        String url = manifest.getString("apkUrl");
        if (!url.startsWith("https://")) throw new Exception("安装包地址必须使用 HTTPS");
        String expected = manifest.optString("sha256", "").toLowerCase(Locale.ROOT);
        if (!expected.matches("[0-9a-f]{64}")) throw new Exception("更新清单缺少有效的 SHA-256");
        int versionCode = manifest.optInt("versionCode", 0);
        if (versionCode <= 0) throw new Exception("更新清单缺少 versionCode");

        File dir = downloadDir(context);
        File temp = new File(dir, "update.apk.part");
        File target = new File(dir, "update-" + versionCode + ".apk");
        if (temp.exists()) temp.delete();

        HttpURLConnection conn = openHttps(url, 12000, 30000);
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        long total = conn.getContentLengthLong();
        long readTotal = 0;
        try (InputStream in = new BufferedInputStream(conn.getInputStream());
             OutputStream out = new FileOutputStream(temp)) {
            byte[] buffer = new byte[64 * 1024];
            int read;
            long lastReport = 0;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
                digest.update(buffer, 0, read);
                readTotal += read;
                if (listener != null && (readTotal - lastReport > 131072 || readTotal == total)) {
                    lastReport = readTotal;
                    listener.onProgress(readTotal, total);
                }
            }
        } finally {
            conn.disconnect();
        }
        String actual = toHex(digest.digest());
        if (!expected.equals(actual)) {
            temp.delete();
            throw new Exception("SHA-256 校验失败，更新包可能被替换");
        }
        if (target.exists()) target.delete();
        if (!temp.renameTo(target)) throw new Exception("无法保存更新包");
        return target;
    }

    private static String toHex(byte[] bytes) {
        StringBuilder builder = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) builder.append(String.format(Locale.ROOT, "%02x", value));
        return builder.toString();
    }

    public static boolean canInstall(Activity activity) {
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            return activity.getPackageManager().canRequestPackageInstalls();
        }
        return true;
    }

    public static void openInstallPermission(Activity activity) {
        try {
            Intent intent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + activity.getPackageName()));
            activity.startActivity(intent);
        } catch (Exception ignored) {
            try {
                activity.startActivity(new Intent(Settings.ACTION_SECURITY_SETTINGS));
            } catch (Exception ignoredAgain) {}
        }
    }

    public static void install(Activity activity, File apk) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        Uri uri = ApkProvider.uriFor(apk);
        intent.setDataAndType(uri, ApkProvider.MIME);
        intent.setClipData(ClipData.newRawUri("update", uri));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        activity.startActivity(intent);
    }
}
