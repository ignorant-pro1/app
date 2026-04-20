package com.example.my_app.skill.plan;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class SkillPlanDbHelper extends SQLiteOpenHelper {

    public static final String CREATE_SKILL = "create table SkillPlan ("
            + "id integer primary key autoincrement,"
            + "user_id integer not null,"
            + "title text not null,"
            + "content text,"
            + "begin_year integer,"
            + "begin_month integer,"
            + "begin_day integer,"
            + "begin_hour integer,"
            + "begin_minute integer,"
            + "finish_year integer,"
            + "finish_month integer,"
            + "finish_day integer,"
            + "finish_hour integer,"
            + "finish_minute integer,"
            + "duration long,"
            + "status integer default 0)";

    private Context Context;

    public SkillPlanDbHelper(Context context, String name, SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
        Context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_SKILL);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("drop table if exists SkillPlan");
        onCreate(db);
    }
}