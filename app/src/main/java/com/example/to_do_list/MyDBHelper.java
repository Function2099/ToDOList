package com.example.to_do_list;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.util.ArrayList;

// 繼承SQLiteOpenHelper建立自己的資料庫幫助類別
public class MyDBHelper extends SQLiteOpenHelper {
    public MyDBHelper(@Nullable Context context,
                      @Nullable String dbname,
                      @Nullable SQLiteDatabase.CursorFactory cursor_factory,
                      int db_version) {
        super(context, dbname, cursor_factory, db_version);
    }
    @Override
    public void onCreate(SQLiteDatabase db) {

    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS TodoList");
        onCreate(db);
    }
}