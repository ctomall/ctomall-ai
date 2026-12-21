package com.ctomall.ai.compose

import android.content.Context
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.Locale

data class PreviewUpdateManifest(
    val versionCode: Int,
    val versionName: String,
    val size: Long,
    val sha256: String,
    val apkUrl: String,
    val notes: String,
    val publishedAt: String
)

sealed class PreviewUpdateCheck {
    data class Available(val manifest: PreviewUpdateManifest) : PreviewUpdateCheck()
    data class Latest(val manifest: PreviewUpdateManifest) : PreviewUpdateCheck()
    data class Failed(val error: String) : PreviewUpdateCheck()
}

data class PreviewDownloadResult(
    val ok: Boolean,
    val path: String = "",
    val error: String = "",
    val bytes: Long = 0
)

object PreviewOtaConfig {
    const val DEFAULT_URL =
        "https://github.com/ctomall/ctomall-ai/releases/latest/download/update.json"
    private const val PREFS = "compose_preview_ota"

    fun manifestUrl(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("manifestUrl", DEFAULT_URL) ?: DEFAULT_URL

    fun setManifestUrl(context: Context, url: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("manifestUrl", url).apply()
    }
}

object PreviewUpdater {
    private const val USER_AGENT = "CtomallAI-Compose-Updater/0.1"
    private const val MAX_MANIFEST = 256 * 1024

    private fun currentVersionCode(context: Context): Int {
        return try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            if (Build.VERSION.SDK_INT >= 28) info.longVersionCode.toInt() else @Suppress("DEPRECATION") info.versionCode
        } catch (error: Exception) {
            0
        }
    }

    private fun currentVersionName(context: Context): String {
        return try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "?"
        } catch (error: Exception) {
            "?"
        }
    }

    private fun open(url: String, connectTimeout: Int, readTimeout: Int): HttpURLConnection {
        var current = URL(url)
        for (hop in 0 until 6) {
            val protocol = current.protocol.lowercase(Locale.ROOT)
            val local = current.host == "127.0.0.1" || current.host == "localhost"
            if (protocol != "https" && !(protocol == "http" && local)) {
                throw Exception("更新地址必须使用 HTTPS（仅 QA localhost 允许 HTTP）")
            }
            val conn = current.openConnection() as HttpURLConnection
            conn.connectTimeout = connectTimeout
            conn.readTimeout = readTimeout
            conn.instanceFollowRedirects = false
            conn.setRequestProperty("User-Agent", USER_AGENT)
            conn.setRequestProperty("Accept", "application/json, application/octet-stream, */*")
            val code = conn.responseCode
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) throw Exception("重定向缺少 Location")
                current = URL(current, location)
                continue
            }
            if (code !in 200..299) {
                conn.disconnect()
                throw Exception("HTTP $code")
            }
            return conn
        }
        throw Exception("重定向次数过多")
    }

    private fun parseManifest(json: JSONObject, manifestUrl: String): PreviewUpdateManifest {
        val versionCode = json.optInt("versionCode", 0)
        if (versionCode <= 0) throw Exception("更新清单缺少 versionCode")
        val versionName = json.optString("versionName", "?")
        val sha = json.optString("sha256", "").lowercase(Locale.ROOT)
        if (!Regex("^[0-9a-f]{64}$").matches(sha)) throw Exception("更新清单缺少有效的 SHA-256")
        val rawApk = json.optString("apkUrl", "")
        if (rawApk.isBlank()) throw Exception("更新清单缺少 apkUrl")
        val resolved = URL(URL(manifestUrl), rawApk).toString()
        return PreviewUpdateManifest(
            versionCode = versionCode,
            versionName = versionName,
            size = json.optLong("size", 0L),
            sha256 = sha,
            apkUrl = resolved,
            notes = json.optString("notes", ""),
            publishedAt = json.optString("publishedAt", "")
        )
    }

    suspend fun check(context: Context, manifestUrl: String): PreviewUpdateCheck = withContext(Dispatchers.IO) {
        try {
            // Bypass the brief CDN cache of releases/latest/download after a publish.
            val requestUrl = withManifestCacheBust(manifestUrl, System.currentTimeMillis())
            val conn = open(requestUrl, 8000, 12000)
            val text: String
            try {
                conn.inputStream.use { input ->
                    val out = ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        out.write(buffer, 0, read)
                        if (out.size() > MAX_MANIFEST) throw Exception("更新清单过大")
                    }
                    text = String(out.toByteArray(), Charsets.UTF_8)
                }
            } finally {
                conn.disconnect()
            }
            val manifest = parseManifest(JSONObject(text), manifestUrl)
            if (manifest.versionCode <= currentVersionCode(context)) PreviewUpdateCheck.Latest(manifest)
            else PreviewUpdateCheck.Available(manifest)
        } catch (error: Throwable) {
            PreviewUpdateCheck.Failed(error.message ?: error.javaClass.simpleName)
        }
    }

    private fun downloadDir(context: Context): File {
        val dir = File(context.filesDir, "ota")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    suspend fun download(context: Context, manifest: PreviewUpdateManifest): PreviewDownloadResult =
        withContext(Dispatchers.IO) {
            var temp: File? = null
            try {
                val dir = downloadDir(context)
                temp = File(dir, "update.apk.part")
                val target = File(dir, "update-${manifest.versionCode}.apk")
                if (temp.exists()) temp.delete()
                val conn = open(manifest.apkUrl, 12000, 30000)
                val digest = MessageDigest.getInstance("SHA-256")
                var total = 0L
                try {
                    conn.inputStream.use { raw ->
                        BufferedInputStream(raw).use { input ->
                            FileOutputStream(temp).use { output ->
                                val buffer = ByteArray(64 * 1024)
                                while (true) {
                                    val read = input.read(buffer)
                                    if (read < 0) break
                                    output.write(buffer, 0, read)
                                    digest.update(buffer, 0, read)
                                    total += read
                                }
                            }
                        }
                    }
                } finally {
                    conn.disconnect()
                }
                val actual = digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
                if (actual != manifest.sha256) {
                    temp.delete()
                    return@withContext PreviewDownloadResult(false, error = "SHA-256 校验失败，更新包可能被替换")
                }
                if (manifest.size > 0 && total != manifest.size) {
                    temp.delete()
                    return@withContext PreviewDownloadResult(false, error = "大小不符：${total} != ${manifest.size}")
                }
                if (target.exists()) target.delete()
                if (!temp.renameTo(target)) throw Exception("无法保存更新包")
                PreviewDownloadResult(true, path = target.absolutePath, bytes = total)
            } catch (error: Throwable) {
                temp?.delete()
                PreviewDownloadResult(false, error = error.message ?: error.javaClass.simpleName)
            }
        }

    fun canInstall(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= 26) context.packageManager.canRequestPackageInstalls() else true

    fun openInstallPermission(context: Context) {
        try {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:" + context.packageName)
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (ignored: Exception) {
        }
    }

    fun install(context: Context, file: File) {
        val uri = PreviewApkProvider.uriFor(context, file)
        val intent = Intent(Intent.ACTION_VIEW)
        intent.setDataAndType(uri, PreviewApkProvider.MIME)
        intent.setClipData(ClipData.newRawUri("update", uri))
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun downloadDirPath(context: Context): String = downloadDir(context).absolutePath
    fun currentVersionLabel(context: Context): String = "${currentVersionName(context)} · code ${currentVersionCode(context)}"
}
