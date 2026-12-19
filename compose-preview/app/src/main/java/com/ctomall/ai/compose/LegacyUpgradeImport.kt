package com.ctomall.ai.compose

import android.content.Context
import android.content.SharedPreferences
import android.database.sqlite.SQLiteDatabase
import android.util.Base64
import android.util.Log
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * One-time data migration for installing the Compose main client over the
 * v0.3.6 WebView app (same applicationId com.ctomall.ai).
 *
 * Sources are read-only old main stores:
 *  - SharedPreferences ai_gateway (endpoint/model + Keystore AES-GCM key)
 *  - SQLite ctomall_domain.db (chats / messages / outbox)
 * Destinations are Compose's own prefs (compose_preview_ai / cache / outbox).
 */
object LegacyUpgradeImport {
    private const val MIGRATION_PREFS = "compose_preview_migration"
    private const val DONE = "legacy_main_v1"
    private const val TAG = "CtomallCompose"
    private const val OLD_AI_ALIAS = "ctomall_ai_gateway_aes_v1"
    private const val OLD_AI_AAD = "ctomall-ai-gateway"

    fun runIfNeeded(context: Context) {
        if (context.packageName != "com.ctomall.ai") return
        val pref = context.getSharedPreferences(MIGRATION_PREFS, Context.MODE_PRIVATE)
        if (pref.getBoolean(DONE, false)) return
        try {
            migrateAi(context)
        } catch (error: Throwable) {
            Log.w(TAG, "legacy AI migration failed: ${error.javaClass.simpleName}")
        }
        try {
            migrateDomain(context)
        } catch (error: Throwable) {
            Log.w(TAG, "legacy DomainStore migration failed: ${error.javaClass.simpleName}")
        }
        pref.edit().putBoolean(DONE, true).putLong("migratedAt", System.currentTimeMillis()).apply()
    }

    private fun migrateAi(context: Context) {
        val newPrefs = context.getSharedPreferences("compose_preview_ai", Context.MODE_PRIVATE)
        if (newPrefs.all.isNotEmpty()) return
        val old = context.getSharedPreferences("ai_gateway", Context.MODE_PRIVATE)
        val endpoint = old.getString("endpoint", null) ?: return
        val model = old.getString("model", "deepseek-chat") ?: "deepseek-chat"
        val key = readLegacyKey(old)
        PreviewAiConfigStore.save(context, endpoint, model, key)
        Log.i(TAG, "legacy ai_gateway imported; key=${key.isNotBlank()}")
    }

    private fun readLegacyKey(old: SharedPreferences): String {
        val cipherText = old.getString("apiKeyCipher", "") ?: ""
        val iv = old.getString("apiKeyIv", "") ?: ""
        if (cipherText.isNotEmpty() && iv.isNotEmpty()) {
            val store = KeyStore.getInstance("AndroidKeyStore")
            store.load(null)
            val key = store.getKey(OLD_AI_ALIAS, null) as? SecretKey ?: return ""
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(
                Cipher.DECRYPT_MODE, key,
                GCMParameterSpec(128, Base64.decode(iv, Base64.NO_WRAP))
            )
            cipher.updateAAD(OLD_AI_AAD.toByteArray(Charsets.UTF_8))
            return String(cipher.doFinal(Base64.decode(cipherText, Base64.NO_WRAP)), Charsets.UTF_8)
        }
        return old.getString("apiKey", "") ?: ""
    }

    private fun migrateDomain(context: Context) {
        val file = context.getDatabasePath("ctomall_domain.db")
        if (!file.exists()) return
        val db = SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY)
        try {
            migrateCache(context, db)
            migrateOutbox(context, db)
        } finally {
            db.close()
        }
    }

    private fun migrateCache(context: Context, db: SQLiteDatabase) {
        if (PreviewCache.loadChats(context) != null) return
        val chats = ArrayList<PreviewChat>()
        var at = 0L
        db.rawQuery(
            "select jid,name,last_text,last_at,msg_count,synced_at from chats order by last_at desc",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val jid = cursor.getString(0) ?: continue
                val name = (cursor.getString(1) ?: "").ifBlank { jid }
                chats += PreviewChat(
                    jid = jid,
                    name = name,
                    lastText = cursor.getString(2) ?: "",
                    lastAt = cursor.getLong(3),
                    count = cursor.getInt(4)
                )
                at = maxOf(at, cursor.getLong(5))
            }
        }
        if (chats.isEmpty()) return
        PreviewCache.saveChats(context, chats, false, false, at)
        for (chat in chats) {
            val messages = ArrayList<PreviewMessage>()
            db.rawQuery(
                "select id,from_me,text,ts,status from messages where chat_jid=? order by ts asc",
                arrayOf(chat.jid)
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    messages += PreviewMessage(
                        id = cursor.getString(0) ?: "",
                        fromMe = cursor.getInt(1) != 0,
                        text = cursor.getString(2) ?: "",
                        ts = cursor.getLong(3),
                        status = cursor.getString(4) ?: ""
                    )
                }
            }
            if (messages.isNotEmpty()) PreviewCache.saveMessages(context, chat.jid, messages, at)
        }
        Log.i(TAG, "legacy DomainStore cache imported: ${chats.size} chats")
    }

    private fun migrateOutbox(context: Context, db: SQLiteDatabase) {
        val legacy = ArrayList<PreviewOutboxItem>()
        db.rawQuery(
            "select id,jid,body,created_at,state,attempts,last_error,next_retry_at,bridge_msg_id from outbox order by created_at asc",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getString(0) ?: continue
                legacy += PreviewOutboxItem(
                    id = id,
                    jid = cursor.getString(1) ?: "",
                    body = cursor.getString(2) ?: "",
                    createdAt = cursor.getLong(3),
                    attempts = cursor.getInt(5),
                    lastError = if (cursor.isNull(6)) "" else cursor.getString(6),
                    nextRetryAt = cursor.getLong(7),
                    state = cursor.getString(4) ?: "queued",
                    bridgeMsgId = cursor.getString(8) ?: ""
                )
            }
        }
        val added = OutboxStore.importLegacy(context, legacy)
        Log.i(TAG, "legacy DomainStore outbox imported: $added")
    }
}
