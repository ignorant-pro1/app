package com.example.my_app.reflection;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

public class ReflectionDao {

    private final ReflectionDbHelper dbHelper;

    public ReflectionDao(Context context) {
        dbHelper = new ReflectionDbHelper(context, "reflection.db", null, 1);
    }

    public long insert(int userId,String title, String content, String date) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("title", title);
        values.put("content", content);
        values.put("date", date);
        long id = db.insert("Reflection", null, values);
        db.close();
        return id;
    }

    public List<ListFormwork> getAll(int userId) {
        List<ListFormwork> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM Reflection WHERE user_id = ? ORDER BY id DESC",
                new String[]{String.valueOf(userId)}
        );

        while (cursor.moveToNext()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
            String content = cursor.getString(cursor.getColumnIndexOrThrow("content"));
            String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));

            ListFormwork item = new ListFormwork(title, date);
            item.setId(id);
            item.setContent(content);
            list.add(item);
        }
        cursor.close();
        db.close();
        return list;
    }

    public int update(int id, String title, String content) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("content", content);

        int rows = db.update("Reflection", values, "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public int delete(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete("Reflection", "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }
}