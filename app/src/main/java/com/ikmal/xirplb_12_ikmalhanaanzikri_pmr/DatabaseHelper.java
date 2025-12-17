package com.ikmal.xirplb_12_ikmalhanaanzikri_pmr;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "pmr.db";
    private static final int DATABASE_VERSION = 1;

    // Nama tabel
    private static final String TABLE_TASKS = "tasks";

    // Kolom-kolom dalam tabel
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAMA = "nama";
    private static final String COLUMN_KELAS = "kelas";
    private static final String COLUMN_SAKIT = "sakit";
    private static final String COLUMN_OBAT = "obat";
    private static final String COLUMN_TINDAKAN = "tindakan";
    private static final String COLUMN_STATUS = "status";



    // Query untuk membuat tabel
    private static final String CREATE_TABLE_TASKS = "CREATE TABLE " + TABLE_TASKS + " ("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_NAMA + " TEXT, "
            + COLUMN_KELAS + " TEXT, "
            + COLUMN_SAKIT + " TEXT, "
            + COLUMN_OBAT + " TEXT, "
            + COLUMN_TINDAKAN + " TEXT, "
            + COLUMN_STATUS + " TEXT)";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_TASKS);
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TASKS);
        onCreate(db);
    }

    // **Tambah Data ke Database**
    public long tambahTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NAMA, task.getNama());
        values.put(COLUMN_KELAS, task.getKelas());
        values.put(COLUMN_SAKIT, task.getSakit());
        values.put(COLUMN_OBAT, task.getObat());
        values.put(COLUMN_TINDAKAN, task.getTindakan());
        values.put(COLUMN_STATUS, task.getStatus());

        // Insert data dan ambil ID yang dihasilkan
        long taskId = db.insert(TABLE_TASKS, null, values);
        db.close();

        if (taskId == -1) {
            Log.d("DatabaseHelper", "GAGAL menyimpan data!");
        } else {
            Log.d("DatabaseHelper", "Data BERHASIL disimpan dengan ID: " + taskId);
        }

        return taskId; // Kembalikan ID task
    }
    public boolean updateTask(Task task) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAMA, task.getNama());
        values.put(COLUMN_KELAS, task.getKelas());
        values.put(COLUMN_SAKIT, task.getSakit());
        values.put(COLUMN_OBAT, task.getObat());
        values.put(COLUMN_TINDAKAN, task.getTindakan());
        values.put(COLUMN_STATUS, task.getStatus());

        // Perform the update operation
        int rowsAffected = db.update(TABLE_TASKS, values, "id = ?", new String[]{String.valueOf(task.getId())});
        Log.d("DatabaseHelper", "Rows affected: " + rowsAffected);
        db.close();

        // Jika rowsAffected > 0, artinya update berhasil
        return rowsAffected > 0;
    }



    // **Ambil semua data untuk ditampilkan**
    public List<Task> getAllTasks() {
        List<Task> taskList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TASKS + " ORDER BY id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                Task task = new Task(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6)
                );
                taskList.add(task);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return taskList;
    }

    // **Ambil Data Berdasarkan ID**
    public Task getTaskById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TASKS + " WHERE " + COLUMN_ID + " = ?", new String[]{String.valueOf(id)});

        if (cursor.moveToFirst()) {
            Task task = new Task(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getString(5),
                    cursor.getString(6)
            );
            cursor.close();
            return task;
        }
        cursor.close();
        return null;
    }

    // **Update Data dengan Logika Baru**
    public int updateTaskWithLogic(String nama, String kelas, String tindakan, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        if (tindakan.isEmpty()) {
            values.put(COLUMN_STATUS, "Belum Ada Tindakan");
        } else if (status.equals("Kembali ke Kelas") || status.equals("Dipulangkan") || status.equals("Rumah Sakit")) {
            values.put(COLUMN_STATUS, "Complete");
        } else {
            values.put(COLUMN_STATUS, "In-Progress");
        }

        values.put(COLUMN_TINDAKAN, tindakan);
        int rowsAffected = db.update(TABLE_TASKS, values, COLUMN_NAMA + " = ? AND " + COLUMN_KELAS + " = ?", new String[]{nama, kelas});
        db.close();
        return rowsAffected;
    }

    // **Hapus Data**
    public boolean deleteTask(int taskId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int deletedRows = db.delete("tasks", "id = ?", new String[]{String.valueOf(taskId)});
        db.close();
        return deletedRows > 0;
    }

}
