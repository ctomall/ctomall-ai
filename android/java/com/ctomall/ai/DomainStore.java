package com.ctomall.ai;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.UUID;

/**
 * Small on-device Domain Store for the v0.4 groundwork.
 *
 * v0.3 read the bridge live each time. This store keeps a local projection of
 * bridge chats/messages (used when the bridge is not reachable) and a durable
 * outbox for sends that failed. It is deliberately small and dependency-free
 * (no Room, no AndroidX).
 */
public final class DomainStore extends SQLiteOpenHelper {
    private static final String DB_NAME = "ctomall_domain.db";
    private static final int DB_VERSION = 1;
    private static DomainStore instance;

    private static final String T_CHATS = "chats";
    private static final String T_MESSAGES = "messages";
    private static final String T_OUTBOX = "outbox";

    public static synchronized DomainStore get(Context context) {
        if (instance == null) {
            instance = new DomainStore(context.getApplicationContext());
        }
        return instance;
    }

    private DomainStore(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE chats ("
                + "jid TEXT PRIMARY KEY, "
                + "name TEXT, "
                + "last_text TEXT, "
                + "last_at INTEGER NOT NULL DEFAULT 0, "
                + "msg_count INTEGER NOT NULL DEFAULT 0, "
                + "synced_at INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE TABLE messages ("
                + "id TEXT PRIMARY KEY, "
                + "chat_jid TEXT NOT NULL, "
                + "from_me INTEGER NOT NULL DEFAULT 0, "
                + "text TEXT, "
                + "ts INTEGER NOT NULL DEFAULT 0, "
                + "status TEXT, "
                + "media INTEGER NOT NULL DEFAULT 0, "
                + "synced_at INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE INDEX idx_messages_chat_ts ON messages (chat_jid, ts)");
        db.execSQL("CREATE TABLE outbox ("
                + "id TEXT PRIMARY KEY, "
                + "jid TEXT NOT NULL, "
                + "body TEXT NOT NULL, "
                + "created_at INTEGER NOT NULL, "
                + "state TEXT NOT NULL, "
                + "attempts INTEGER NOT NULL DEFAULT 0, "
                + "last_error TEXT, "
                + "updated_at INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX idx_outbox_chat_state ON outbox (jid, state, created_at)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // v0.4 starts at schema 1; future upgrades get explicit migrations here.
        android.util.Log.w("CtomallAI", "DomainStore upgrade " + oldVersion + " -> " + newVersion);
    }

    /* --------------------------------------------------------- bridge cache */

    /** Replaces the chat snapshot with the latest successful /api/chats result. */
    public synchronized void saveChats(JSONArray chats) {
        if (chats == null) return;
        long now = System.currentTimeMillis();
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(T_CHATS, null, null);
            for (int i = 0; i < chats.length(); i++) {
                JSONObject c = chats.optJSONObject(i);
                if (c == null) continue;
                String jid = c.optString("jid", "");
                if (jid.isEmpty()) continue;
                ContentValues v = new ContentValues();
                v.put("jid", jid);
                v.put("name", c.optString("name", ""));
                v.put("last_text", c.optString("lastText", ""));
                v.put("last_at", c.optLong("lastAt", 0L));
                v.put("msg_count", c.optInt("count", 0));
                v.put("synced_at", now);
                db.insertWithOnConflict(T_CHATS, null, v, SQLiteDatabase.CONFLICT_REPLACE);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /** Replaces the message snapshot for one chat. */
    public synchronized void saveMessages(String chatJid, JSONArray messages) {
        if (chatJid == null || chatJid.isEmpty() || messages == null) return;
        long now = System.currentTimeMillis();
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(T_MESSAGES, "chat_jid=?", new String[]{chatJid});
            for (int i = 0; i < messages.length(); i++) {
                JSONObject m = messages.optJSONObject(i);
                if (m == null) continue;
                String id = m.optString("id", "");
                if (id.isEmpty()) continue;
                ContentValues v = new ContentValues();
                v.put("id", id);
                v.put("chat_jid", chatJid);
                v.put("from_me", m.optBoolean("fromMe", false) ? 1 : 0);
                v.put("text", m.optString("text", ""));
                v.put("ts", m.optLong("ts", 0L));
                v.put("status", m.optString("status", ""));
                v.put("media", m.isNull("media") ? 0 : 1);
                v.put("synced_at", now);
                db.insertWithOnConflict(T_MESSAGES, null, v, SQLiteDatabase.CONFLICT_REPLACE);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /** Returns {chats:[...], cached:true, syncedAt:...} from the local snapshot. */
    public synchronized JSONObject getChatsJson() throws Exception {
        JSONArray chats = new JSONArray();
        long syncedAt = 0L;
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(T_CHATS,
                new String[]{"jid", "name", "last_text", "last_at", "msg_count", "synced_at"},
                null, null, null, null, "last_at DESC")) {
            while (c.moveToNext()) {
                JSONObject o = new JSONObject();
                o.put("jid", c.getString(0));
                o.put("name", c.isNull(1) ? JSONObject.NULL : c.getString(1));
                o.put("lastText", c.isNull(2) ? "" : c.getString(2));
                o.put("lastAt", c.getLong(3));
                o.put("count", c.getInt(4));
                chats.put(o);
                syncedAt = Math.max(syncedAt, c.getLong(5));
            }
        }
        JSONObject root = new JSONObject();
        root.put("chats", chats);
        root.put("cached", true);
        root.put("syncedAt", syncedAt);
        return root;
    }

    /** Returns {chat, messages:[...], cached:true, syncedAt:...} from the local snapshot. */
    public synchronized JSONObject getMessagesJson(String chatJid) throws Exception {
        JSONArray messages = new JSONArray();
        long syncedAt = 0L;
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(T_MESSAGES,
                new String[]{"id", "chat_jid", "from_me", "text", "ts", "status", "media", "synced_at"},
                "chat_jid=?", new String[]{chatJid}, null, null, "ts ASC")) {
            while (c.moveToNext()) {
                JSONObject o = new JSONObject();
                o.put("id", c.getString(0));
                o.put("chat", c.getString(1));
                o.put("fromMe", c.getInt(2) != 0);
                o.put("text", c.isNull(3) ? "" : c.getString(3));
                o.put("ts", c.getLong(4));
                o.put("status", c.isNull(5) ? "" : c.getString(5));
                o.put("media", c.getInt(6) != 0);
                messages.put(o);
                syncedAt = Math.max(syncedAt, c.getLong(7));
            }
        }
        JSONObject root = new JSONObject();
        root.put("chat", chatJid);
        root.put("messages", messages);
        root.put("cached", true);
        root.put("syncedAt", syncedAt);
        return root;
    }

    /* ------------------------------------------------------------- outbox */

    /**
     * Enqueues one message after a failed /api/send. If the same jid + body is
     * already queued, returns that row instead of inserting a duplicate
     * (idempotent enqueue).
     */
    public synchronized JSONObject addOutbox(String jid, String text, String lastError) throws Exception {
        if (jid == null || jid.isEmpty()) throw new IllegalArgumentException("jid required");
        if (text == null || text.trim().isEmpty()) throw new IllegalArgumentException("text required");
        SQLiteDatabase db = getWritableDatabase();
        try (Cursor existing = db.query(T_OUTBOX,
                new String[]{"id"}, "jid=? AND body=? AND state='queued'",
                new String[]{jid, text}, null, null, "created_at ASC", "1")) {
            if (existing.moveToFirst()) {
                JSONObject row = getOutboxItem(existing.getString(0));
                if (row != null) return row;
            }
        }
        long now = System.currentTimeMillis();
        String id = UUID.randomUUID().toString();
        ContentValues v = new ContentValues();
        v.put("id", id);
        v.put("jid", jid);
        v.put("body", text);
        v.put("created_at", now);
        v.put("state", "queued");
        v.put("attempts", 0);
        v.put("last_error", lastError == null ? "" : lastError);
        v.put("updated_at", now);
        db.insertOrThrow(T_OUTBOX, null, v);
        return getOutboxItem(id);
    }

    /** Queued (not yet sent) outbox rows for one chat, oldest first. */
    public synchronized JSONObject listOutbox(String jid) throws Exception {
        JSONArray outbox = new JSONArray();
        SQLiteDatabase db = getReadableDatabase();
        String where = jid == null || jid.isEmpty() ? "state='queued'" : "state='queued' AND jid=?";
        String[] args = jid == null || jid.isEmpty() ? null : new String[]{jid};
        try (Cursor c = db.query(T_OUTBOX,
                new String[]{"id", "jid", "body", "created_at", "state", "attempts", "last_error", "updated_at"},
                where, args, null, null, "created_at ASC")) {
            while (c.moveToNext()) outbox.put(outboxFromCursor(c));
        }
        JSONObject root = new JSONObject();
        root.put("outbox", outbox);
        root.put("count", outbox.length());
        return root;
    }

    public synchronized JSONObject getOutboxItem(String id) throws Exception {
        if (id == null || id.isEmpty()) return null;
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(T_OUTBOX,
                new String[]{"id", "jid", "body", "created_at", "state", "attempts", "last_error", "updated_at"},
                "id=?", new String[]{id}, null, null, null, "1")) {
            if (c.moveToFirst()) return outboxFromCursor(c);
        }
        return null;
    }

    /** Records one real /api/send attempt; success marks the row sent. */
    public synchronized JSONObject markOutboxAttempt(String id, boolean ok, String error) throws Exception {
        JSONObject prev = getOutboxItem(id);
        if (prev == null) return null;
        ContentValues v = new ContentValues();
        v.put("attempts", prev.optInt("attempts", 0) + 1);
        v.put("state", ok ? "sent" : "queued");
        if (ok) v.putNull("last_error");
        else v.put("last_error", error == null ? "" : error);
        v.put("updated_at", System.currentTimeMillis());
        getWritableDatabase().update(T_OUTBOX, v, "id=?", new String[]{id});
        return getOutboxItem(id);
    }

    private static JSONObject outboxFromCursor(Cursor c) throws Exception {
        JSONObject o = new JSONObject();
        o.put("id", c.getString(0));
        o.put("jid", c.getString(1));
        o.put("text", c.getString(2));
        o.put("createdAt", c.getLong(3));
        o.put("state", c.getString(4));
        o.put("attempts", c.getInt(5));
        o.put("lastError", c.isNull(6) ? "" : c.getString(6));
        o.put("updatedAt", c.getLong(7));
        return o;
    }
}
