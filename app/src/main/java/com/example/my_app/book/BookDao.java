package com.example.my_app.book;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

public class BookDao {

    private final BookDbHelper dbHelper;

    public BookDao(Context context) {
        dbHelper = new BookDbHelper(context, "book.db", null, 1);
    }

    public long insert(Book book) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("title", book.getTitle());
            values.put("author", book.getAuthor());
            values.put("isbn", book.getIsbn());
            values.put("publishYear", book.getPublishYear());
            values.put("borrowerId", book.getBorrowerId());
            return db.insert("Book", null, values);
        } finally {
            db.close();
        }
    }

    public List<Book> getAll() {
        List<Book> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try {
            Cursor cursor = db.rawQuery(
                    "SELECT * FROM Book ORDER BY id DESC",
                    null
            );

            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                String author = cursor.getString(cursor.getColumnIndexOrThrow("author"));
                String isbn = cursor.getString(cursor.getColumnIndexOrThrow("isbn"));
                int publishYear = cursor.getInt(cursor.getColumnIndexOrThrow("publishYear"));
                Integer borrowerId = cursor.isNull(cursor.getColumnIndexOrThrow("borrowerId")) ? 
                        null : cursor.getInt(cursor.getColumnIndexOrThrow("borrowerId"));

                Book item = new Book();
                item.setId(id);
                item.setTitle(title);
                item.setAuthor(author);
                item.setIsbn(isbn);
                item.setPublishYear(publishYear);
                item.setBorrowerId(borrowerId);
                list.add(item);
            }
            cursor.close();
        } finally {
            db.close();
        }
        return list;
    }

    public int update(Book book) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            ContentValues values = new ContentValues();
            values.put("title", book.getTitle());
            values.put("author", book.getAuthor());
            values.put("isbn", book.getIsbn());
            values.put("publishYear", book.getPublishYear());
            values.put("borrowerId", book.getBorrowerId());

            return db.update("Book", values, "id = ?", new String[]{String.valueOf(book.getId())});
        } finally {
            db.close();
        }
    }

    public int delete(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        try {
            return db.delete("Book", "id = ?", new String[]{String.valueOf(id)});
        } finally {
            db.close();
        }
    }

    public List<Book> searchByTitleOrAuthor(String keyword) {
        List<Book> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try {
            // 使用 LIKE 进行模糊查询，同时匹配标题和作者字段
            String query = "SELECT * FROM Book WHERE title LIKE ? OR author LIKE ? ORDER BY id DESC";
            Cursor cursor = db.rawQuery(query, new String[]{"%" + keyword + "%", "%" + keyword + "%"});

            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                String author = cursor.getString(cursor.getColumnIndexOrThrow("author"));
                String isbn = cursor.getString(cursor.getColumnIndexOrThrow("isbn"));
                int publishYear = cursor.getInt(cursor.getColumnIndexOrThrow("publishYear"));
                Integer borrowerId = cursor.isNull(cursor.getColumnIndexOrThrow("borrowerId")) ? 
                        null : cursor.getInt(cursor.getColumnIndexOrThrow("borrowerId"));

                Book item = new Book();
                item.setId(id);
                item.setTitle(title);
                item.setAuthor(author);
                item.setIsbn(isbn);
                item.setPublishYear(publishYear);
                item.setBorrowerId(borrowerId);
                list.add(item);
            }
            cursor.close();
        } finally {
            db.close();
        }
        return list;
    }
}