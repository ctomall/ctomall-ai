package com.ctomall.waweb

import android.content.Context
import android.util.Log
import com.ctomall.ai.compose.PreviewOtaConfig
import com.ctomall.ai.compose.PreviewUpdateCheck
import com.ctomall.ai.compose.PreviewUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Pure throttle rule: no previous check (<=0) or interval elapsed. */
internal fun shouldAutoCheck(nowMs: Long, lastMs: Long, minIntervalMs: Long): Boolean =
    lastMs <= 0L || nowMs - lastMs >= minIntervalMs

/**
 * v1.4.0 automatic update check: called when the foreground service starts and when
 * MainActivity is opened. Throttled by SharedPreferences (default 6h); a newer GitHub
 * latest manifest stores its version and posts an "app_updates" notification.
 * Manual "检查更新 → 下载并安装" remains unchanged.
 */
object AutoUpdateScheduler {
    private const val TAG = "AutoUpdate"
    private const val PREFS = "ctomall_auto_update"
    private const val KEY_LAST_CHECK = "lastCheckAt"
    const val KEY_AVAILABLE_NAME = "availableVersionName"
    const val KEY_AVAILABLE_CODE = "availableVersionCode"
    const val MIN_INTERVAL_MS = 6L * 60L * 60L * 1000L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _availableVersion = MutableStateFlow<String?>(null)
    val availableVersion: StateFlow<String?> = _availableVersion.asStateFlow()

    /** Restores the in-app update banner from persisted auto-check state. */
    fun refreshAvailable(context: Context) {
        val app = context.applicationContext
        _availableVersion.value = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_AVAILABLE_NAME, null)
    }

    fun maybeCheck(context: Context, nowMs: Long = System.currentTimeMillis()) {
        val app = context.applicationContext
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        refreshAvailable(app)
        val last = prefs.getLong(KEY_LAST_CHECK, 0L)
        if (!shouldAutoCheck(nowMs, last, MIN_INTERVAL_MS)) return
        prefs.edit().putLong(KEY_LAST_CHECK, nowMs).apply()
        scope.launch {
            val result = runCatching {
                PreviewUpdater.check(app, PreviewOtaConfig.manifestUrl(app))
            }.getOrNull() ?: return@launch
            Log.d(TAG, "auto check result=${result::class.simpleName}")
            when (result) {
                is PreviewUpdateCheck.Available -> {
                    prefs.edit()
                        .putString(KEY_AVAILABLE_NAME, result.manifest.versionName)
                        .putInt(KEY_AVAILABLE_CODE, result.manifest.versionCode)
                        .apply()
                    _availableVersion.value = result.manifest.versionName
                    BridgeNotifier.notifyUpdateAvailable(app, result.manifest.versionName)
                }
                is PreviewUpdateCheck.Latest -> {
                    prefs.edit().remove(KEY_AVAILABLE_NAME).remove(KEY_AVAILABLE_CODE).apply()
                    _availableVersion.value = null
                }
                is PreviewUpdateCheck.Failed -> Log.w(TAG, "auto check failed: ${result.error}")
            }
        }
    }
}
