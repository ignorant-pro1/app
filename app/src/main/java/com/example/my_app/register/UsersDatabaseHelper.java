package com.example.my_app.register;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.example.my_app.base.BaseDbHelper;

public class UsersDatabaseHelper extends BaseDbHelper {

    public static final String CREATE_USER = "create table User ("
            + "id integer primary key autoincrement,"
            + "username text unique not null,"
            + "password text not null,"
            + "email text)";

    public UsersDatabaseHelper(Context context, String name, SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version, "User", CREATE_USER);
    }
}
