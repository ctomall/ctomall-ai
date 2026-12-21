package com.ctomall.ai.compose

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import java.io.File
import java.io.FileNotFoundException

/** Serves only downloaded OTA APKs from filesDir/ota to the system installer. */
class PreviewApkProvider : ContentProvider() {
    companion object {
        const val MIME = "application/vnd.android.package-archive"

        fun uriFor(context: Context, file: File): Uri =
            Uri.parse("content://${context.packageName}.apk/${Uri.encode(file.name)}")
    }

    override fun onCreate(): Boolean = true

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        val ctx = context ?: throw FileNotFoundException("no context")
        val name = uri.lastPathSegment ?: throw FileNotFoundException("empty name")
        if (!name.matches(Regex("^update(-[0-9]+\\.apk|\\.apk)$"))) {
            throw FileNotFoundException("not an update APK")
        }
        val dir = File(ctx.filesDir, "ota")
        val file = File(dir, name)
        try {
            if (file.canonicalFile.parentFile != dir.canonicalFile) {
                throw FileNotFoundException("outside update directory")
            }
        } catch (error: java.io.IOException) {
            throw FileNotFoundException("cannot resolve file")
        }
        if (!file.exists()) throw FileNotFoundException("update file missing")
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    }

    override fun getType(uri: Uri): String = MIME

    override fun query(
        uri: Uri, projection: Array<out String>?, selection: String?,
        selectionArgs: Array<out String>?, sortOrder: String?
    ): Cursor? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(
        uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?
    ): Int = 0
}
