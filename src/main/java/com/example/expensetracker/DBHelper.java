package com.example.expensetracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.*;

public class DBHelper extends SQLiteOpenHelper {
    public DBHelper(Context context) {
        super(context, "ExpenseDB", null, 2);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE transactions(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "amount TEXT," +
                "category TEXT," +
                "date TEXT," +
                "note TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS transactions");
        onCreate(db);
    }

    public boolean insertData(String amount, String category, String date, String note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("amount", amount);
        cv.put("category", category);
        cv.put("date", date);
        cv.put("note", note);

        return db.insert("transactions", null, cv) != -1;
    }
    public Cursor getAllData() {
        return getReadableDatabase().rawQuery("SELECT * FROM transactions", null);
    }
    public void deleteData(String id) {

        getWritableDatabase().delete("transactions", "id=?", new String[]{id});
    }

    public void updateData(String id, String amount, String category, String date, String note) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("amount", amount);
        values.put("category", category);
        values.put("date", date);
        values.put("note", note);

        db.update("transactions", values, "id=?", new String[]{id});
    }
}