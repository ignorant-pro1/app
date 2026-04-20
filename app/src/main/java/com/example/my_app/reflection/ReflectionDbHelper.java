package com.example.my_app.reflection;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class ReflectionDbHelper extends SQLiteOpenHelper {

    public static final String CREATE_REFLECTION = "create table Reflection ("
            + "id integer primary key autoincrement,"
            + "user_id integer not null,"
            + "title text not null,"
            + "content text,"
            + "date text)";

    private Context Context;

    public ReflectionDbHelper(Context context, String name, SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
        Context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_REFLECTION);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("drop table if exists Reflection");
        onCreate(db);
    }
}