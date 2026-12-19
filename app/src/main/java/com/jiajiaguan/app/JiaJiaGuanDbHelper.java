package com.jiajiaguan.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * 家家罐原生 SQLite 数据库（jiajiaguan.db）
 * 结构化分表存储：元数据、家庭四罐、心愿罐、协作任务、成员状态、动态日志
 */
public class JiaJiaGuanDbHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "jiajiaguan.db";
    public static final int DB_VERSION = 2;

    public JiaJiaGuanDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS app_meta (" +
                "key TEXT PRIMARY KEY, " +
                "value TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS jars (" +
                "id TEXT PRIMARY KEY, " +
                "sort_order INTEGER, " +
                "name TEXT, " +
                "tag TEXT, " +
                "ratio REAL, " +
                "balance REAL, " +
                "budget REAL, " +
                "spent REAL, " +
                "color TEXT, " +
                "light_bg TEXT, " +
                "border_color TEXT, " +
                "text_dark TEXT, " +
                "desc_text TEXT, " +
                "icon TEXT, " +
                "mode TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS wishes (" +
                "id TEXT PRIMARY KEY, " +
                "sort_order INTEGER, " +
                "title TEXT, " +
                "emoji TEXT, " +
                "current_amount REAL, " +
                "target_amount REAL, " +
                "contributors_json TEXT, " +
                "due TEXT, " +
                "category TEXT, " +
                "accent TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS tasks (" +
                "id TEXT PRIMARY KEY, " +
                "sort_order INTEGER, " +
                "title TEXT, " +
                "owner TEXT, " +
                "owner_name TEXT, " +
                "reward REAL, " +
                "reward_type TEXT, " +
                "reward_label TEXT, " +
                "done INTEGER, " +
                "approved INTEGER, " +
                "emoji TEXT, " +
                "category TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS member_state (" +
                "member_key TEXT PRIMARY KEY, " +
                "payload_json TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS activities (" +
                "id TEXT PRIMARY KEY, " +
                "sort_order INTEGER, " +
                "emoji TEXT, " +
                "text TEXT, " +
                "time_label TEXT)");

        db.execSQL("CREATE TABLE IF NOT EXISTS portfolio_holdings (" +
                "id TEXT PRIMARY KEY, " +
                "sort_order INTEGER, " +
                "code TEXT, " +
                "name TEXT, " +
                "asset_type TEXT, " +
                "risk_label TEXT, " +
                "emoji TEXT, " +
                "price REAL, " +
                "change_pct REAL, " +
                "shares REAL, " +
                "avg_cost REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("CREATE TABLE IF NOT EXISTS portfolio_holdings (" +
                    "id TEXT PRIMARY KEY, " +
                    "sort_order INTEGER, " +
                    "code TEXT, " +
                    "name TEXT, " +
                    "asset_type TEXT, " +
                    "risk_label TEXT, " +
                    "emoji TEXT, " +
                    "price REAL, " +
                    "change_pct REAL, " +
                    "shares REAL, " +
                    "avg_cost REAL)");
        }
    }

    public synchronized void clearAll() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("app_meta", null, null);
            db.delete("jars", null, null);
            db.delete("wishes", null, null);
            db.delete("tasks", null, null);
            db.delete("member_state", null, null);
            db.delete("activities", null, null);
            db.delete("portfolio_holdings", null, null);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public synchronized boolean saveFullState(String json) {
        SQLiteDatabase db = getWritableDatabase();
        try {
            JSONObject root = new JSONObject(json);
            db.beginTransaction();

            // 1. app_meta
            db.delete("app_meta", null, null);
            String[] metaKeys = {"role", "parentTab", "familyName", "paydayCount", "monthlyIncome", "freeJarReserved", "taskFilter", "marketDay"};
            for (String key : metaKeys) {
                if (root.has(key) && !root.isNull(key)) {
                    ContentValues cv = new ContentValues();
                    cv.put("key", key);
                    cv.put("value", String.valueOf(root.get(key)));
                    db.insertWithOnConflict("app_meta", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
                }
            }

            // 2. jars
            if (root.has("jars")) {
                JSONArray jars = root.getJSONArray("jars");
                db.delete("jars", null, null);
                for (int i = 0; i < jars.length(); i++) {
                    JSONObject j = jars.getJSONObject(i);
                    ContentValues cv = new ContentValues();
                    cv.put("id", j.optString("id"));
                    cv.put("sort_order", i);
                    cv.put("name", j.optString("name"));
                    cv.put("tag", j.optString("tag"));
                    cv.put("ratio", j.optDouble("ratio", 0));
                    cv.put("balance", j.optDouble("balance", 0));
                    cv.put("budget", j.optDouble("budget", 0));
                    cv.put("spent", j.optDouble("spent", 0));
                    cv.put("color", j.optString("color"));
                    cv.put("light_bg", j.optString("lightBg"));
                    cv.put("border_color", j.optString("border"));
                    cv.put("text_dark", j.optString("textDark"));
                    cv.put("desc_text", j.optString("desc"));
                    cv.put("icon", j.optString("icon"));
                    cv.put("mode", j.optString("mode"));
                    db.insertWithOnConflict("jars", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
                }
            }

            // 3. wishes
            if (root.has("wishes")) {
                JSONArray wishes = root.getJSONArray("wishes");
                db.delete("wishes", null, null);
                for (int i = 0; i < wishes.length(); i++) {
                    JSONObject w = wishes.getJSONObject(i);
                    ContentValues cv = new ContentValues();
                    cv.put("id", w.optString("id"));
                    cv.put("sort_order", i);
                    cv.put("title", w.optString("title"));
                    cv.put("emoji", w.optString("emoji"));
                    cv.put("current_amount", w.optDouble("current", 0));
                    cv.put("target_amount", w.optDouble("target", 0));
                    cv.put("contributors_json", w.has("contributors") ? w.getJSONArray("contributors").toString() : "[]");
                    cv.put("due", w.optString("due"));
                    cv.put("category", w.optString("category"));
                    cv.put("accent", w.optString("accent"));
                    db.insertWithOnConflict("wishes", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
                }
            }

            // 4. tasks
            if (root.has("tasks")) {
                JSONArray tasks = root.getJSONArray("tasks");
                db.delete("tasks", null, null);
                for (int i = 0; i < tasks.length(); i++) {
                    JSONObject t = tasks.getJSONObject(i);
                    ContentValues cv = new ContentValues();
                    cv.put("id", t.optString("id"));
                    cv.put("sort_order", i);
                    cv.put("title", t.optString("title"));
                    cv.put("owner", t.optString("owner"));
                    cv.put("owner_name", t.optString("ownerName"));
                    cv.put("reward", t.optDouble("reward", 0));
                    cv.put("reward_type", t.optString("rewardType"));
                    cv.put("reward_label", t.optString("rewardLabel"));
                    cv.put("done", t.optBoolean("done", false) ? 1 : 0);
                    cv.put("approved", t.optBoolean("approved", false) ? 1 : 0);
                    cv.put("emoji", t.optString("emoji"));
                    cv.put("category", t.optString("category"));
                    db.insertWithOnConflict("tasks", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
                }
            }

            // 5. member_state (kid / elder)
            db.delete("member_state", null, null);
            String[] members = {"kid", "elder"};
            for (String mk : members) {
                if (root.has(mk) && !root.isNull(mk)) {
                    ContentValues cv = new ContentValues();
                    cv.put("member_key", mk);
                    cv.put("payload_json", root.getJSONObject(mk).toString());
                    db.insertWithOnConflict("member_state", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
                }
            }

            // 6. activities
            if (root.has("activities")) {
                JSONArray acts = root.getJSONArray("activities");
                db.delete("activities", null, null);
                for (int i = 0; i < acts.length(); i++) {
                    JSONObject a = acts.getJSONObject(i);
                    ContentValues cv = new ContentValues();
                    cv.put("id", a.optString("id"));
                    cv.put("sort_order", i);
                    cv.put("emoji", a.optString("emoji"));
                    cv.put("text", a.optString("text"));
                    cv.put("time_label", a.optString("time"));
                    db.insertWithOnConflict("activities", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
                }
            }

            // 7. portfolio_holdings
            if (root.has("portfolio")) {
                JSONArray pf = root.getJSONArray("portfolio");
                db.delete("portfolio_holdings", null, null);
                for (int i = 0; i < pf.length(); i++) {
                    JSONObject p = pf.getJSONObject(i);
                    ContentValues cv = new ContentValues();
                    cv.put("id", p.optString("id"));
                    cv.put("sort_order", i);
                    cv.put("code", p.optString("code"));
                    cv.put("name", p.optString("name"));
                    cv.put("asset_type", p.optString("type"));
                    cv.put("risk_label", p.optString("risk"));
                    cv.put("emoji", p.optString("emoji"));
                    cv.put("price", p.optDouble("price", 0));
                    cv.put("change_pct", p.optDouble("changePct", 0));
                    cv.put("shares", p.optDouble("shares", 0));
                    cv.put("avg_cost", p.optDouble("avgCost", 0));
                    db.insertWithOnConflict("portfolio_holdings", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
                }
            }

            db.setTransactionSuccessful();
            return true;
        } catch (JSONException e) {
            return false;
        } finally {
            if (db.inTransaction()) {
                db.endTransaction();
            }
        }
    }

    public synchronized String loadFullState() {
        SQLiteDatabase db = getReadableDatabase();
        try {
            Cursor check = db.rawQuery("SELECT COUNT(*) FROM jars", null);
            int jarCount = 0;
            if (check.moveToFirst()) jarCount = check.getInt(0);
            check.close();
            if (jarCount == 0) {
                return "";
            }

            JSONObject root = new JSONObject();

            // 1. app_meta
            Cursor cMeta = db.rawQuery("SELECT key, value FROM app_meta", null);
            while (cMeta.moveToNext()) {
                String k = cMeta.getString(0);
                String v = cMeta.getString(1);
                if ("paydayCount".equals(k) || "monthlyIncome".equals(k) || "freeJarReserved".equals(k) || "marketDay".equals(k)) {
                    try {
                        root.put(k, Double.parseDouble(v));
                    } catch (NumberFormatException ignored) {
                        root.put(k, v);
                    }
                } else {
                    root.put(k, v);
                }
            }
            cMeta.close();

            // 2. jars
            JSONArray jars = new JSONArray();
            Cursor cJars = db.rawQuery("SELECT id, name, tag, ratio, balance, budget, spent, color, light_bg, border_color, text_dark, desc_text, icon, mode FROM jars ORDER BY sort_order ASC", null);
            while (cJars.moveToNext()) {
                JSONObject j = new JSONObject();
                j.put("id", cJars.getString(0));
                j.put("name", cJars.getString(1));
                j.put("tag", cJars.getString(2));
                j.put("ratio", cJars.getDouble(3));
                j.put("balance", cJars.getDouble(4));
                j.put("budget", cJars.getDouble(5));
                j.put("spent", cJars.getDouble(6));
                j.put("color", cJars.getString(7));
                j.put("lightBg", cJars.getString(8));
                j.put("border", cJars.getString(9));
                j.put("textDark", cJars.getString(10));
                j.put("desc", cJars.getString(11));
                j.put("icon", cJars.getString(12));
                j.put("mode", cJars.getString(13));
                jars.put(j);
            }
            cJars.close();
            root.put("jars", jars);

            // 3. wishes
            JSONArray wishes = new JSONArray();
            Cursor cWishes = db.rawQuery("SELECT id, title, emoji, current_amount, target_amount, contributors_json, due, category, accent FROM wishes ORDER BY sort_order ASC", null);
            while (cWishes.moveToNext()) {
                JSONObject w = new JSONObject();
                w.put("id", cWishes.getString(0));
                w.put("title", cWishes.getString(1));
                w.put("emoji", cWishes.getString(2));
                w.put("current", cWishes.getDouble(3));
                w.put("target", cWishes.getDouble(4));
                w.put("contributors", new JSONArray(cWishes.getString(5)));
                w.put("due", cWishes.getString(6));
                w.put("category", cWishes.getString(7));
                w.put("accent", cWishes.getString(8));
                wishes.put(w);
            }
            cWishes.close();
            root.put("wishes", wishes);

            // 4. tasks
            JSONArray tasks = new JSONArray();
            Cursor cTasks = db.rawQuery("SELECT id, title, owner, owner_name, reward, reward_type, reward_label, done, approved, emoji, category FROM tasks ORDER BY sort_order ASC", null);
            while (cTasks.moveToNext()) {
                JSONObject t = new JSONObject();
                t.put("id", cTasks.getString(0));
                t.put("title", cTasks.getString(1));
                t.put("owner", cTasks.getString(2));
                t.put("ownerName", cTasks.getString(3));
                t.put("reward", cTasks.getDouble(4));
                t.put("rewardType", cTasks.getString(5));
                t.put("rewardLabel", cTasks.getString(6));
                t.put("done", cTasks.getInt(7) == 1);
                t.put("approved", cTasks.getInt(8) == 1);
                t.put("emoji", cTasks.getString(9));
                t.put("category", cTasks.getString(10));
                tasks.put(t);
            }
            cTasks.close();
            root.put("tasks", tasks);

            // 5. member_state
            Cursor cMembers = db.rawQuery("SELECT member_key, payload_json FROM member_state", null);
            while (cMembers.moveToNext()) {
                root.put(cMembers.getString(0), new JSONObject(cMembers.getString(1)));
            }
            cMembers.close();

            // 6. activities
            JSONArray acts = new JSONArray();
            Cursor cActs = db.rawQuery("SELECT id, emoji, text, time_label FROM activities ORDER BY sort_order ASC", null);
            while (cActs.moveToNext()) {
                JSONObject a = new JSONObject();
                a.put("id", cActs.getString(0));
                a.put("emoji", cActs.getString(1));
                a.put("text", cActs.getString(2));
                a.put("time", cActs.getString(3));
                acts.put(a);
            }
            cActs.close();
            root.put("activities", acts);

            // 7. portfolio_holdings
            JSONArray pfArr = new JSONArray();
            Cursor cPf = db.rawQuery("SELECT id, code, name, asset_type, risk_label, emoji, price, change_pct, shares, avg_cost FROM portfolio_holdings ORDER BY sort_order ASC", null);
            while (cPf.moveToNext()) {
                JSONObject p = new JSONObject();
                p.put("id", cPf.getString(0));
                p.put("code", cPf.getString(1));
                p.put("name", cPf.getString(2));
                p.put("type", cPf.getString(3));
                p.put("risk", cPf.getString(4));
                p.put("emoji", cPf.getString(5));
                p.put("price", cPf.getDouble(6));
                p.put("changePct", cPf.getDouble(7));
                p.put("shares", cPf.getDouble(8));
                p.put("avgCost", cPf.getDouble(9));
                pfArr.put(p);
            }
            cPf.close();
            if (pfArr.length() > 0) {
                root.put("portfolio", pfArr);
            }

            return root.toString();
        } catch (JSONException e) {
            return "";
        }
    }
}
