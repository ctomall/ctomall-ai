package com.ctomall.ai;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import com.glass.chat.WaNative;
import com.glass.chat.ui.BridgeApi;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.util.Locale;

/**
 * Ctomall AI v0.2 shell.
 *
 * The product design is shipped as the bundled H5 prototype in assets/www. This
 * Activity owns the immersive window, back-handling, URL policy, GitHub OTA and
 * the real embedded whatsapp-rust bridge (via WaNative / BridgeService).
 * v0.2 makes pairing / QR / bridge status real; chat and AI data shown in the
 * H5 pages are still demo data and the page says so.
 */
public class MainActivity extends Activity {
    private static final String START_URL = "file:///android_asset/www/index.html";
    private WebView webView;
    private File pendingApk;
    private volatile boolean checking = false;
    private boolean autoChecked = false;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.parseColor("#F5F8F2"));
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        webView.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setTextZoom(100);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleUri(request.getUrl());
            }

            @Override
            @SuppressWarnings("deprecation")
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUri(Uri.parse(url));
            }
        });
        webView.setWebChromeClient(new WebChromeClient());
        webView.addJavascriptInterface(new NativeBridge(), "CtomallNative");
        setContentView(webView);
        // DecorView exists only after setContentView; calling getInsetsController()
        // before that throws on some Android builds.
        enterImmersive();
        webView.loadUrl(START_URL);

        // Silent automatic check on launch. Manual checks via 我的 → 检查更新.
        uiHandler.postDelayed(() -> {
            if (!autoChecked) {
                autoChecked = true;
                checkForUpdates(false);
            }
        }, 2200);
    }

    private boolean handleUri(Uri uri) {
        if (uri == null) return false;
        String scheme = uri.getScheme();
        String value = uri.toString();
        if ("file".equalsIgnoreCase(scheme) && value.startsWith("file:///android_asset/")) {
            return false;
        }
        if ("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme)) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, uri));
            } catch (ActivityNotFoundException ignored) {
                Toast.makeText(this, "没有可打开该链接的应用", Toast.LENGTH_SHORT).show();
            }
            return true;
        }
        // Never let bundled content navigate to arbitrary custom schemes.
        return true;
    }

    @SuppressWarnings("deprecation")
    private void enterImmersive() {
        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false);
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) enterImmersive();
    }

    @Override
    protected void onResume() {
        super.onResume();
        enterImmersive();
        // Returning from the "install unknown apps" settings screen: continue the
        // already downloaded update without making the user tap check again.
        if (pendingApk != null && pendingApk.exists() && Updater.canInstall(this)) {
            File apk = pendingApk;
            pendingApk = null;
            Updater.install(this, apk);
        }
    }

    private final class NativeBridge {
        @JavascriptInterface
        public String getVersionName() {
            return Updater.currentVersionName(MainActivity.this);
        }

        @JavascriptInterface
        public int getVersionCode() {
            return Updater.currentVersionCode(MainActivity.this);
        }

        @JavascriptInterface
        public void checkForUpdate() {
            runOnUiThread(() -> checkForUpdates(true));
        }

        /* — real whatsapp-rust bridge (v0.2 vertical slice) — */

        @JavascriptInterface
        public String getBridgeVersion() {
            return WaNative.version();
        }

        @JavascriptInterface
        public void startRealBridge() {
            runOnUiThread(() -> requestBridgeStart());
        }

        @JavascriptInterface
        public String realBridgeStatus() {
            return WaNative.status();
        }

        @JavascriptInterface
        public String realBridgeSession() {
            try {
                return BridgeApi.get("/api/session").toString();
            } catch (Exception error) {
                return jsonError(error);
            }
        }

        @JavascriptInterface
        public String realBridgeQr() {
            try {
                byte[] png = BridgeApi.getBytes("/api/qr.png");
                if (png == null || png.length == 0) return "";
                return "data:image/png;base64," + Base64.encodeToString(png, Base64.NO_WRAP);
            } catch (Exception error) {
                return "";
            }
        }

        /* — real bridge data: chats / messages / send (v0.3) — */

        @JavascriptInterface
        public String realBridgeChats() {
            try {
                JSONObject live = BridgeApi.get("/api/chats");
                JSONArray chats = live.optJSONArray("chats");
                if (chats != null) DomainStore.get(MainActivity.this).saveChats(chats);
                live.put("cached", false);
                return live.toString();
            } catch (Exception error) {
                try {
                    DomainStore store = DomainStore.get(MainActivity.this);
                    JSONObject cached = store.getChatsJson();
                    JSONArray chats = cached.optJSONArray("chats");
                    if (chats != null && chats.length() > 0) {
                        cached.put("cached", true);
                        cached.put("cacheError", safeMessage(error));
                        return cached.toString();
                    }
                } catch (Exception ignored) {
                }
                return jsonError(error);
            }
        }

        @JavascriptInterface
        public String realBridgeMessages(String chat) {
            final String jid = chat == null ? "" : chat;
            try {
                String encoded = java.net.URLEncoder.encode(jid, "UTF-8");
                JSONObject live = BridgeApi.get("/api/messages?chat=" + encoded);
                JSONArray messages = live.optJSONArray("messages");
                if (messages != null) DomainStore.get(MainActivity.this).saveMessages(jid, messages);
                live.put("cached", false);
                return live.toString();
            } catch (Exception error) {
                try {
                    DomainStore store = DomainStore.get(MainActivity.this);
                    JSONObject cached = store.getMessagesJson(jid);
                    JSONArray messages = cached.optJSONArray("messages");
                    if (cached.optLong("syncedAt", 0L) > 0L) {
                        cached.put("cached", true);
                        cached.put("cacheError", safeMessage(error));
                        return cached.toString();
                    }
                } catch (Exception ignored) {
                }
                return jsonError(error);
            }
        }

        @JavascriptInterface
        public String realBridgeSend(String to, String text) {
            try {
                JSONObject body = new JSONObject();
                body.put("to", to == null ? "" : to);
                body.put("text", text == null ? "" : text);
                return BridgeApi.post("/api/send", body).toString();
            } catch (Exception error) {
                return jsonError(error);
            }
        }

        /* — durable outbox (v0.3.1 groundwork for real account sending) — */

        @JavascriptInterface
        public String realOutboxAdd(String jid, String text, String lastError) {
            try {
                return DomainStore.get(MainActivity.this).addOutbox(jid, text, lastError).toString();
            } catch (Exception error) {
                return jsonError(error);
            }
        }

        @JavascriptInterface
        public String realOutboxList(String jid) {
            try {
                return DomainStore.get(MainActivity.this).listOutbox(jid).toString();
            } catch (Exception error) {
                return jsonError(error);
            }
        }

        @JavascriptInterface
        public String realOutboxRetry(String id) {
            try {
                DomainStore store = DomainStore.get(MainActivity.this);
                JSONObject item = store.getOutboxItem(id);
                if (item == null) {
                    return new JSONObject().put("error", "outbox item not found").toString();
                }
                JSONObject body = new JSONObject();
                body.put("to", item.optString("jid", ""));
                body.put("text", item.optString("text", ""));
                try {
                    BridgeApi.post("/api/send", body);
                    JSONObject updated = store.markOutboxAttempt(id, true, null);
                    if (updated == null) return new JSONObject().put("error", "outbox item not found").toString();
                    updated.put("ok", true);
                    return updated.toString();
                } catch (Exception sendError) {
                    JSONObject updated = store.markOutboxAttempt(id, false, safeMessage(sendError));
                    if (updated == null) return jsonError(sendError);
                    updated.put("ok", false);
                    updated.put("error", safeMessage(sendError));
                    return updated.toString();
                }
            } catch (Exception error) {
                return jsonError(error);
            }
        }

        @JavascriptInterface
        public String realOutboxTrackSent(String jid, String text) {
            try {
                return DomainStore.get(MainActivity.this).trackSent(jid, text).toString();
            } catch (Exception error) {
                return jsonError(error);
            }
        }

        @JavascriptInterface
        public String realOutboxAutoFlush() {
            try {
                DomainStore store = DomainStore.get(MainActivity.this);
                JSONArray due = store.dueOutbox(System.currentTimeMillis(), DomainStore.MAX_AUTO_ATTEMPTS);
                int attempted = 0;
                int succeeded = 0;
                for (int i = 0; i < due.length(); i++) {
                    JSONObject item = due.optJSONObject(i);
                    if (item == null) continue;
                    attempted++;
                    String id = item.optString("id", "");
                    JSONObject body = new JSONObject();
                    body.put("to", item.optString("jid", ""));
                    body.put("text", item.optString("text", ""));
                    try {
                        BridgeApi.post("/api/send", body);
                        JSONObject updated = store.markOutboxAttempt(id, true, null);
                        if (updated != null && "sent".equals(updated.optString("state"))) succeeded++;
                    } catch (Exception sendError) {
                        store.markOutboxAttempt(id, false, safeMessage(sendError));
                    }
                }
                return new JSONObject().put("attempted", attempted).put("succeeded", succeeded).toString();
            } catch (Exception error) {
                return jsonError(error);
            }
        }

        @JavascriptInterface
        public String realOutboxCancel(String id) {
            try {
                return DomainStore.get(MainActivity.this).cancelOutbox(id).toString();
            } catch (Exception error) {
                return jsonError(error);
            }
        }

        /* — OpenAI-compatible model gateway (v0.3.4), draft only — */

        @JavascriptInterface
        public String aiConfigGet() {
            try {
                return ModelGateway.getConfig(MainActivity.this).toString();
            } catch (Exception error) {
                return jsonError(error);
            }
        }

        @JavascriptInterface
        public String aiConfigSave(String configJson) {
            try {
                return ModelGateway.saveConfig(MainActivity.this, configJson).toString();
            } catch (Exception error) {
                return jsonError(error);
            }
        }

        @JavascriptInterface
        public void aiDraft(final String requestJson) {
            new Thread(() -> {
                String requestId = "";
                try {
                    requestId = new JSONObject(requestJson == null ? "{}" : requestJson).optString("requestId", "");
                } catch (Exception ignored) {
                }
                String output;
                try {
                    output = ModelGateway.chat(MainActivity.this, requestJson);
                } catch (Exception error) {
                    try {
                        output = new JSONObject().put("ok", false).put("requestId", requestId)
                                .put("error", safeMessage(error)).toString();
                    } catch (Exception impossible) {
                        output = "{\"ok\":false,\"error\":\"ai gateway error\"}";
                    }
                }
                final String result = output;
                runOnUiThread(() -> webView.evaluateJavascript(
                        "window.CTOMALL && window.CTOMALL.onAiDraftResult && window.CTOMALL.onAiDraftResult("
                                + JSONObject.quote(result) + ");",
                        null));
            }, "ctomall-model-gateway").start();
        }

        /* — local AI run receipts (v0.3.5) — */

        @JavascriptInterface
        public String aiReceiptCreate(String receiptJson) {
            try {
                return AiReceiptStore.get(MainActivity.this).create(receiptJson).toString();
            } catch (Exception error) {
                return jsonError(error);
            }
        }

        @JavascriptInterface
        public String aiReceiptDecide(String id, String decision, String outboxId) {
            try {
                JSONObject item = AiReceiptStore.get(MainActivity.this).decide(id, decision, outboxId);
                return item == null ? jsonError(new Exception("receipt not found")) : item.toString();
            } catch (Exception error) {
                return jsonError(error);
            }
        }

        @JavascriptInterface
        public String aiReceiptList(int limit) {
            try {
                return AiReceiptStore.get(MainActivity.this).list(limit).toString();
            } catch (Exception error) {
                return jsonError(error);
            }
        }
    }

    private static String jsonError(Exception error) {
        try {
            return new JSONObject().put("error", safeMessage(error)).toString();
        } catch (Exception ignored) {
            return "{\"error\":\"unknown\"}";
        }
    }

    private void requestBridgeStart() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7101);
        }
        try {
            BridgeService.start(getApplicationContext());
        } catch (Exception error) {
            Toast.makeText(this, "启动真实桥接服务失败：" + safeMessage(error), Toast.LENGTH_LONG).show();
        }
    }

    private void checkForUpdates(final boolean manual) {
        if (checking) {
            if (manual) Toast.makeText(this, "正在检查更新…", Toast.LENGTH_SHORT).show();
            return;
        }
        checking = true;
        new Thread(() -> {
            try {
                JSONObject manifest = Updater.fetch(Updater.UPDATE_URL);
                final int latest = manifest.optInt("versionCode", 0);
                final int current = Updater.currentVersionCode(this);
                runOnUiThread(() -> {
                    checking = false;
                    if (latest > current) {
                        showUpdateDialog(manifest);
                    } else if (manual) {
                        Toast.makeText(this, "已是最新版本 v" + Updater.currentVersionName(this), Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (final Exception error) {
                runOnUiThread(() -> {
                    checking = false;
                    if (manual) {
                        new AlertDialog.Builder(this)
                                .setTitle("检查更新失败")
                                .setMessage("无法连接 GitHub 更新服务：\n" + safeMessage(error) + "\n\n请确认网络可以访问 github.com 后重试。")
                                .setPositiveButton("知道了", null)
                                .show();
                    }
                });
            }
        }, "ctomall-update-check").start();
    }

    private static String safeMessage(Exception error) {
        String message = error.getMessage();
        return message == null ? error.getClass().getSimpleName() : message;
    }

    private void showUpdateDialog(JSONObject manifest) {
        String versionName = manifest.optString("versionName", "?");
        long size = manifest.optLong("size", 0);
        String notes = manifest.optString("notes", "发现新版本");
        String message = notes
                + "\n\n当前版本 v" + Updater.currentVersionName(this) + "  →  最新版本 v" + versionName
                + (size > 0 ? "\n安装包大小：" + String.format(Locale.ROOT, "%.2f MB", size / 1048576.0) : "")
                + "\n下载后会校验 SHA-256，再交给 Android 系统安装器。";
        new AlertDialog.Builder(this)
                .setTitle("发现新版本 v" + versionName)
                .setMessage(message)
                .setPositiveButton("立即更新", (dialog, which) -> downloadUpdate(manifest))
                .setNegativeButton("稍后", null)
                .show();
    }

    @SuppressWarnings("deprecation")
    private void downloadUpdate(JSONObject manifest) {
        final String label = manifest.optString("versionName", "更新");
        final ProgressDialog progress = new ProgressDialog(this);
        progress.setTitle("正在下载更新 v" + label);
        progress.setMessage("准备下载…");
        progress.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progress.setMax(100);
        progress.setProgress(0);
        progress.setCancelable(false);
        progress.setCanceledOnTouchOutside(false);
        progress.show();

        new Thread(() -> {
            try {
                File apk = Updater.download(this, manifest, (read, total) -> {
                    final int percent = total > 0 ? (int) Math.min(100, Math.round(read * 100.0 / total)) : -1;
                    runOnUiThread(() -> {
                        if (!progress.isShowing()) return;
                        progress.setMessage(percent >= 0 ? percent + "%" : "正在下载…");
                        if (percent >= 0) progress.setProgress(percent);
                    });
                });
                runOnUiThread(() -> {
                    try { progress.dismiss(); } catch (Exception ignored) {}
                    pendingApk = apk;
                    if (Updater.canInstall(this)) {
                        pendingApk = null;
                        Updater.install(this, apk);
                    } else {
                        Toast.makeText(this, "更新已下载。请允许本应用安装未知应用，返回后会自动安装。", Toast.LENGTH_LONG).show();
                        Updater.openInstallPermission(this);
                    }
                });
            } catch (final Exception error) {
                runOnUiThread(() -> {
                    try { progress.dismiss(); } catch (Exception ignored) {}
                    new AlertDialog.Builder(this)
                            .setTitle("更新失败")
                            .setMessage("下载或校验更新包失败：\n" + safeMessage(error))
                            .setPositiveButton("知道了", null)
                            .show();
                });
            }
        }, "ctomall-update-download").start();
    }

    @Override
    public void onBackPressed() {
        if (webView == null) {
            super.onBackPressed();
            return;
        }
        // Let the H5 state machine close its top sheet/screen first. If it has
        // nothing left to close, leave the app.
        webView.evaluateJavascript(
                "(function(){try{return (window.CTOMALL && CTOMALL.handleBack) ? String(CTOMALL.handleBack()) : 'false';}catch(e){return 'false';}})()",
                value -> {
                    boolean handled = value != null && value.contains("true");
                    if (!handled) MainActivity.super.onBackPressed();
                });
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.removeJavascriptInterface("CtomallNative");
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
