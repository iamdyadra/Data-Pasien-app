package com.ahmdrv.project_akhir_rivaldi;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Buku.db";
    private static final String TABLE_NAME = "books";
    private static final int DATABASE_VERSION = 1;

    // Kolom
    public static final String COL_ID = "book_code";
    public static final String COL_AUTHOR = "author";
    public static final String COL_TITLE = "title";
    public static final String COL_PUBLISH_DATE = "publish_date";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_AUTHOR + " TEXT, " +
                COL_TITLE + " TEXT, " +
                COL_PUBLISH_DATE + " TEXT)";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Optional: Drop & recreate table
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // ✅ Tambah buku
    public boolean insertBook(String author, String title, String publishDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_AUTHOR, author);
        values.put(COL_TITLE, title);
        values.put(COL_PUBLISH_DATE, publishDate);

        long result = db.insert(TABLE_NAME, null, values);
        return result != -1;
    }

    // ✅ Ambil semua buku
    public Cursor getAllBooks() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_ID + " DESC", null);
    }

    // ✅ Update buku
    public boolean updateBook(int id, String author, String title, String publishDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_AUTHOR, author);
        values.put(COL_TITLE, title);
        values.put(COL_PUBLISH_DATE, publishDate);

        int result = db.update(TABLE_NAME, values, COL_ID + "=?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    // ✅ Hapus buku
    public boolean deleteBook(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_NAME, COL_ID + "=?", new String[]{String.valueOf(id)});
        return result > 0;
    }
}
