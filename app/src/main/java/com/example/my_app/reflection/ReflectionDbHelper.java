package com.example.my_app.reflection;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.example.my_app.base.BaseDbHelper;

public class ReflectionDbHelper extends BaseDbHelper {

    public static final String CREATE_REFLECTION = "create table Reflection ("
            + "id integer primary key autoincrement,"
            + "user_id integer not null,"
            + "title text not null,"
            + "content text,"
            + "date text)";

    public ReflectionDbHelper(Context context, String name, SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version, "Reflection", CREATE_REFLECTION);
    }
}
