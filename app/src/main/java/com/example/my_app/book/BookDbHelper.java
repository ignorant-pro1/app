package com.example.my_app.book;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;

import com.example.my_app.base.BaseDbHelper;

public class BookDbHelper extends BaseDbHelper {

    public static final String CREATE_BOOK = "create table Book ("
            + "id integer primary key autoincrement,"
            + "title text not null,"
            + "author text not null,"
            + "isbn text,"
            + "publishYear integer not null,"
            + "borrowerId integer)";

    public BookDbHelper(Context context, String name, SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version, "Book", CREATE_BOOK);
    }
}