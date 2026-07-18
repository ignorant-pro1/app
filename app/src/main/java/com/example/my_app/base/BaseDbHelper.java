package com.example.my_app.base;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public abstract class BaseDbHelper extends SQLiteOpenHelper {

    private final String tableName;
    private final String createSql;

    public BaseDbHelper(Context context, String name, SQLiteDatabase.CursorFactory factory,
                        int version, String tableName, String createSql) {
        super(context, name, factory, version);
        this.tableName = tableName;
        this.createSql = createSql;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(createSql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("drop table if exists " + tableName);
        onCreate(db);
    }
}
