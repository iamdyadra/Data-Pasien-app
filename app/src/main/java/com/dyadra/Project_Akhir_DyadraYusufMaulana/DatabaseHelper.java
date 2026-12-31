package com.dyadra.Project_Akhir_DyadraYusufMaulana;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Pasien.db";
    private static final String TABLE_NAME = "pasien";
    private static final int DATABASE_VERSION = 1;

    // Kolom tabel pasien
    public static final String COL_ID = "id_pasien";
    public static final String COL_NAMA = "nama";
    public static final String COL_ALAMAT = "alamat";
    public static final String COL_JK = "jenis_kelamin";
    public static final String COL_TGL_LAHIR = "tanggal_lahir";
    public static final String COL_KELUHAN = "keluhan";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAMA + " TEXT, " +
                COL_ALAMAT + " TEXT, " +
                COL_JK + " TEXT, " +
                COL_TGL_LAHIR + " TEXT, " +
                COL_KELUHAN + " TEXT)";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Baru ada versi 1. Versi berikutnya cukup menambah perubahan di sini, tanpa menghapus data pasien.
    }

    // Tambah pasien
    public boolean insertPasien(String nama, String alamat, String jenisKelamin, String tanggalLahir, String keluhan) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAMA, nama);
        values.put(COL_ALAMAT, alamat);
        values.put(COL_JK, jenisKelamin);
        values.put(COL_TGL_LAHIR, tanggalLahir);
        values.put(COL_KELUHAN, keluhan);

        long result = db.insert(TABLE_NAME, null, values);
        return result != -1;
    }

    // Ambil semua data pasien
    public Cursor getAllPasien() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_ID + " DESC", null);
    }

    // Update data pasien
    public boolean updatePasien(int id, String nama, String alamat, String jenisKelamin, String tanggalLahir, String keluhan) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAMA, nama);
        values.put(COL_ALAMAT, alamat);
        values.put(COL_JK, jenisKelamin);
        values.put(COL_TGL_LAHIR, tanggalLahir);
        values.put(COL_KELUHAN, keluhan);

        int result = db.update(TABLE_NAME, values, COL_ID + "=?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    // Hapus data pasien
    public boolean deletePasien(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_NAME, COL_ID + "=?", new String[]{String.valueOf(id)});
        return result > 0;
    }
}
