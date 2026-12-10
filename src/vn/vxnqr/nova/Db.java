package vn.vxnqr.nova;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/** SQLite co san: dau trang + lich su. */
public class Db extends SQLiteOpenHelper {
    private static final String NAME = "nova.db";
    private static final int VER = 1;

    public Db(Context ctx) {
        super(ctx, NAME, null, VER);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE bookmarks(_id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, url TEXT UNIQUE, ts INTEGER)");
        db.execSQL("CREATE TABLE history(_id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, url TEXT, ts INTEGER)");
        db.execSQL("CREATE INDEX idx_hist_ts ON history(ts)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {}

    public static class Row {
        public long id; public String title; public String url; public long ts; // 1.0.6: ts de nhom lich su theo ngay + hien gio
        public Row(long id, String t, String u) { this(id, t, u, 0); }
        public Row(long id, String t, String u, long ts) { this.id = id; title = t; url = u; this.ts = ts; }
    }

    public void addBookmark(String title, String url) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("title", title == null ? url : title);
        v.put("url", url);
        v.put("ts", System.currentTimeMillis());
        db.insertWithOnConflict("bookmarks", null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void delBookmark(String url) {
        getWritableDatabase().delete("bookmarks", "url=?", new String[]{url});
    }

    public boolean isBookmarked(String url) {
        Cursor c = getReadableDatabase().rawQuery("SELECT 1 FROM bookmarks WHERE url=?", new String[]{url});
        boolean r = c.moveToFirst();
        c.close();
        return r;
    }

    public List<Row> listBookmarks() {
        List<Row> out = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT _id,title,url,ts FROM bookmarks ORDER BY ts DESC", null);
        while (c.moveToNext()) out.add(new Row(c.getLong(0), c.getString(1), c.getString(2), c.getLong(3)));
        c.close();
        return out;
    }

    public void addHistory(String title, String url) {
        if (url == null || url.startsWith("about:") || url.startsWith("data:")) return;
        SQLiteDatabase db = getWritableDatabase();
        // Bug #9 (v1.0.0): onPageFinished goi ham nay moi lan tai xong (ca reload, Back,
        // Forward) nen cung URL luu nhieu dong trung lap. Xoa dong cu truoc khi them.
        db.delete("history", "url=?", new String[]{url});
        ContentValues v = new ContentValues();
        v.put("title", title == null ? url : title);
        v.put("url", url);
        v.put("ts", System.currentTimeMillis());
        db.insert("history", null, v);
        db.execSQL("DELETE FROM history WHERE _id NOT IN (SELECT _id FROM history ORDER BY ts DESC LIMIT 500)");
    }

    public List<Row> listHistory() {
        List<Row> out = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery("SELECT _id,title,url,ts FROM history ORDER BY ts DESC LIMIT 200", null);
        while (c.moveToNext()) out.add(new Row(c.getLong(0), c.getString(1), c.getString(2), c.getLong(3)));
        c.close();
        return out;
    }

    // 1.0.6: xoa 1 muc lich su (bam giu tren man Lich su) — truoc day chi co
    // clearHistory() xoa het, khong xoa le duoc.
    public void delHistory(long id) {
        getWritableDatabase().delete("history", "_id=?", new String[]{String.valueOf(id)});
    }

    public void clearHistory() {
        getWritableDatabase().delete("history", null, null);
    }
}
