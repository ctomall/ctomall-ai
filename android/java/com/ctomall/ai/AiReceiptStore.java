package com.ctomall.ai;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Local AI run receipts (v0.3.5): what the model returned, which sources it
 * cited, and what the human decided. Draft-only; no secrets are stored here.
 */
public final class AiReceiptStore extends SQLiteOpenHelper {
    private static final String DB_NAME = "ctomall_ai.db";
    private static final int VERSION = 1;
    private static final String TABLE = "ai_receipts";
    private static AiReceiptStore instance;

    public static synchronized AiReceiptStore get(Context context) {
        if (instance == null) instance = new AiReceiptStore(context.getApplicationContext());
        return instance;
    }

    private AiReceiptStore(Context context) {
        super(context, DB_NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + "id TEXT PRIMARY KEY, "
                + "created_at INTEGER NOT NULL, "
                + "updated_at INTEGER NOT NULL, "
                + "chat_jid TEXT NOT NULL, "
                + "chat_name TEXT, "
                + "model TEXT, "
                + "endpoint_host TEXT, "
                + "source_ids TEXT, "
                + "reply TEXT, "
                + "evidence TEXT, "
                + "risk TEXT, "
                + "rejected_evidence INTEGER NOT NULL DEFAULT 0, "
                + "decision TEXT NOT NULL, "
                + "decision_at INTEGER NOT NULL DEFAULT 0, "
                + "outbox_id TEXT, "
                + "duration_ms INTEGER NOT NULL DEFAULT 0, "
                + "error TEXT)");
        db.execSQL("CREATE INDEX idx_ai_receipts_created ON " + TABLE + " (created_at)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // v1 is the first receipt schema.
    }

    public synchronized JSONObject create(String raw) throws Exception {
        JSONObject in = new JSONObject(raw == null ? "{}" : raw);
        String id = in.optString("id", "").trim();
        if (id.isEmpty()) throw new IllegalArgumentException("receipt id required");
        long now = System.currentTimeMillis();
        long createdAt = in.optLong("createdAt", now);
        String decision = in.optString("decision", "pending").trim();
        if (decision.isEmpty()) decision = "pending";
        boolean decided = !"pending".equals(decision);
        ContentValues v = new ContentValues();
        v.put("id", id);
        v.put("created_at", createdAt > 0 ? createdAt : now);
        v.put("updated_at", now);
        v.put("chat_jid", in.optString("chatJid", ""));
        v.put("chat_name", in.optString("chatName", ""));
        v.put("model", in.optString("model", ""));
        v.put("endpoint_host", in.optString("endpointHost", ""));
        JSONArray sourceIds = in.optJSONArray("sourceIds");
        v.put("source_ids", sourceIds == null ? "[]" : sourceIds.toString());
        v.put("reply", in.optString("reply", ""));
        JSONArray evidence = in.optJSONArray("evidence");
        v.put("evidence", evidence == null ? "[]" : evidence.toString());
        v.put("risk", in.optString("risk", ""));
        v.put("rejected_evidence", in.optInt("rejectedEvidence", 0));
        v.put("decision", decision);
        v.put("decision_at", in.optLong("decisionAt", decided ? now : 0L));
        v.put("outbox_id", in.optString("outboxId", ""));
        v.put("duration_ms", in.optLong("durationMs", 0L));
        v.put("error", in.optString("error", ""));
        getWritableDatabase().insertWithOnConflict(TABLE, null, v, SQLiteDatabase.CONFLICT_REPLACE);
        return get(id);
    }

    public synchronized JSONObject decide(String id, String decision, String outboxId) throws Exception {
        if (id == null || id.isEmpty()) throw new IllegalArgumentException("receipt id required");
        if (!"approved".equals(decision) && !"rejected".equals(decision)) {
            throw new IllegalArgumentException("decision must be approved or rejected");
        }
        long now = System.currentTimeMillis();
        ContentValues v = new ContentValues();
        v.put("decision", decision);
        v.put("decision_at", now);
        v.put("updated_at", now);
        if (outboxId != null && !outboxId.isEmpty()) v.put("outbox_id", outboxId);
        getWritableDatabase().update(TABLE, v, "id=?", new String[]{id});
        return get(id);
    }

    public synchronized JSONObject list(int limit) throws Exception {
        int capped = Math.max(1, Math.min(100, limit <= 0 ? 30 : limit));
        JSONArray rows = new JSONArray();
        try (Cursor c = getReadableDatabase().query(TABLE, null, null, null,
                null, null, "created_at DESC", String.valueOf(capped))) {
            while (c.moveToNext()) rows.put(fromCursor(c));
        }
        JSONObject out = new JSONObject();
        out.put("receipts", rows);
        out.put("count", rows.length());
        return out;
    }

    public synchronized JSONObject get(String id) throws Exception {
        try (Cursor c = getReadableDatabase().query(TABLE, null, "id=?",
                new String[]{id}, null, null, null, "1")) {
            if (c.moveToFirst()) return fromCursor(c);
        }
        return null;
    }

    private static JSONObject fromCursor(Cursor c) throws Exception {
        JSONObject o = new JSONObject();
        o.put("id", c.getString(c.getColumnIndexOrThrow("id")));
        o.put("createdAt", c.getLong(c.getColumnIndexOrThrow("created_at")));
        o.put("updatedAt", c.getLong(c.getColumnIndexOrThrow("updated_at")));
        o.put("chatJid", c.getString(c.getColumnIndexOrThrow("chat_jid")));
        o.put("chatName", nullable(c, "chat_name"));
        o.put("model", nullable(c, "model"));
        o.put("endpointHost", nullable(c, "endpoint_host"));
        o.put("sourceIds", new JSONArray(orEmptyArray(nullable(c, "source_ids"))));
        o.put("reply", nullable(c, "reply"));
        o.put("evidence", new JSONArray(orEmptyArray(nullable(c, "evidence"))));
        o.put("risk", nullable(c, "risk"));
        o.put("rejectedEvidence", c.getInt(c.getColumnIndexOrThrow("rejected_evidence")));
        o.put("decision", c.getString(c.getColumnIndexOrThrow("decision")));
        o.put("decisionAt", c.getLong(c.getColumnIndexOrThrow("decision_at")));
        o.put("outboxId", nullable(c, "outbox_id"));
        o.put("durationMs", c.getLong(c.getColumnIndexOrThrow("duration_ms")));
        o.put("error", nullable(c, "error"));
        return o;
    }

    private static String nullable(Cursor c, String column) {
        int index = c.getColumnIndexOrThrow(column);
        return c.isNull(index) ? "" : c.getString(index);
    }

    private static String orEmptyArray(String value) {
        return value == null || value.trim().isEmpty() ? "[]" : value;
    }
}
