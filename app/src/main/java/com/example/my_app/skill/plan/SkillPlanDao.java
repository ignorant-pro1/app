package com.example.my_app.skill.plan;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class SkillPlanDao {

    private final SkillPlanDbHelper dbHelper;

    public SkillPlanDao(Context context) {
        dbHelper = new SkillPlanDbHelper(context, "SkillPlan.db", null, 2);
    }

    public long insert(int userId, String title, String content,
                       int beginYear, int beginMonth, int beginDay,
                       int beginHour, int beginMinute,
                       int finishYear, int finishMonth, int finishDay,
                       int finishHour, int finishMinute,
                       long duration,int status) {
        //新建的时候 用户可以选择年月日时分 思考是选择还是要直接填写
        //还要有一条学习持续时间
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("title", title);
        values.put("content", content);
        values.put("begin_year", beginYear);
        values.put("begin_month", beginMonth);
        values.put("begin_day", beginDay);
        values.put("begin_hour", beginHour);
        values.put("begin_minute", beginMinute);

        values.put("finish_year", finishYear);
        values.put("finish_month", finishMonth);
        values.put("finish_day", finishDay);
        values.put("finish_hour", finishHour);
        values.put("finish_minute", finishMinute);
        values.put("duration", duration);
        values.put("status",status);
        long id = db.insert("SkillPlan", null, values);
        db.close();
        return id;
    }

    public List<PlanFormwork> getAll(int userId) {
        List<PlanFormwork> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM SkillPlan WHERE user_id = ? ORDER BY id DESC",
                new String[]{String.valueOf(userId)}
        );

        while (cursor.moveToNext()) {
            list.add(cursorToPlan(cursor));
        }
        cursor.close();
        db.close();
        return list;
    }

    public int update(int id, String title, String content,
                      int beginYear, int beginMonth, int beginDay,
                      int beginHour, int beginMinute,
                      int finishYear, int finishMonth, int finishDay,
                      int finishHour, int finishMinute,
                      long duration,int status) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("content", content);
        values.put("status",status);

        int rows = db.update("SkillPlan", values, "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public int delete(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete("SkillPlan", "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    public List<PlanFormwork> getByDate(int userId, int year, int month, int day) {
        List<PlanFormwork> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT * FROM SkillPlan WHERE user_id = ? AND " +
                "begin_year = ? AND begin_month = ? AND begin_day = ? " +
                "ORDER BY begin_year DESC, begin_month DESC, begin_day DESC";

        Cursor cursor = db.rawQuery(sql, new String[]{
                String.valueOf(userId),
                String.valueOf(year),
                String.valueOf(month - 1),  // 月份需要减1，因为数据库存的是0-11
                String.valueOf(day)
        });

        while (cursor.moveToNext()) {
            list.add(cursorToPlan(cursor));
        }
        cursor.close();
        db.close();
        return list;
    }


    public List<PlanFormwork> getByMonth(int userId, int year, int month) {
        List<PlanFormwork> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String sql = "SELECT * FROM SkillPlan WHERE user_id = ? AND " +
                "begin_year = ? AND begin_month = ? " +
                "ORDER BY begin_day ASC";

        Cursor cursor = db.rawQuery(sql, new String[]{
                String.valueOf(userId),
                String.valueOf(year),
                String.valueOf(month - 1)   // 月份减1
        });

        while (cursor.moveToNext()) {
            list.add(cursorToPlan(cursor));
        }
        cursor.close();
        db.close();
        return list;
    }

    private PlanFormwork cursorToPlan(Cursor cursor) {
        PlanFormwork item = new PlanFormwork();
        item.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        item.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
        item.setContent(cursor.getString(cursor.getColumnIndexOrThrow("content")));

        item.setBeginYear(cursor.getInt(cursor.getColumnIndexOrThrow("begin_year")));
        item.setBeginMonth(cursor.getInt(cursor.getColumnIndexOrThrow("begin_month")));
        item.setBeginDay(cursor.getInt(cursor.getColumnIndexOrThrow("begin_day")));
        item.setBeginHour(cursor.getInt(cursor.getColumnIndexOrThrow("begin_hour")));
        item.setBeginMinute(cursor.getInt(cursor.getColumnIndexOrThrow("begin_minute")));

        item.setFinishYear(cursor.getInt(cursor.getColumnIndexOrThrow("finish_year")));
        item.setFinishMonth(cursor.getInt(cursor.getColumnIndexOrThrow("finish_month")));
        item.setFinishDay(cursor.getInt(cursor.getColumnIndexOrThrow("finish_day")));
        item.setFinishHour(cursor.getInt(cursor.getColumnIndexOrThrow("finish_hour")));
        item.setFinishMinute(cursor.getInt(cursor.getColumnIndexOrThrow("finish_minute")));

        item.setDuration(cursor.getLong(cursor.getColumnIndexOrThrow("duration")));
        item.setStatus(cursor.getInt(cursor.getColumnIndexOrThrow("status")));

        return item;
    }

    public List<Long> getTimeByWeek(int userId) {
        // 初始化7天，默认0
        List<Long> dailyTotals = new ArrayList<>(7);
        for (int i = 0; i < 7; i++) {
            dailyTotals.add(0L);
        }

        // 获取本周一到周日的日期列表
        List<String> dateList = getWeekDateList();
        Log.d("WeekDebug", "本周日期列表: " + dateList);

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // 查询所有已完成计划
        String sql = "SELECT begin_year, begin_month, begin_day, duration FROM SkillPlan " +
                "WHERE user_id = ? AND status = 1";

        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(userId)});
        Log.d("WeekDebug", "查询到 " + cursor.getCount() + " 条已完成记录");
        while (cursor.moveToNext()) {
            int year = cursor.getInt(0);
            int month = cursor.getInt(1);  // 0-11
            int day = cursor.getInt(2);
            long duration = cursor.getLong(3);
            //获得日期字符串 分别判断两种情况
            String dateStr = year + "-" +
                    (month < 9 ? "0" + (month + 1) : (month + 1)) + "-" +
                    (day < 10 ? "0" + day : day);
            Log.d("WeekDebug", "数据库记录: " + dateStr + ", 时长=" + duration);
            int index = dateList.indexOf(dateStr);
            if (index != -1) {
                dailyTotals.set(index, dailyTotals.get(index) + duration);
                Log.d("WeekDebug", "匹配到索引 " + index);
            }
        }
        cursor.close();
        db.close();

        Log.d("WeekDebug", "最终结果: " + dailyTotals);
        return dailyTotals;
    }

    public List<Long> getTimeByMonth(int userId) {
        // 获取本月有多少天
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);

        // 初始化
        List<Long> dailyTotals = new ArrayList<>(daysInMonth);
        for (int i = 0; i < daysInMonth; i++) {
            dailyTotals.add(0L);
        }

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // 查询所有已完成计划（不限制月份，用日期字符串匹配）
        String sql = "SELECT begin_year, begin_month, begin_day, duration FROM SkillPlan " +
                "WHERE user_id = ? AND status = 1";

        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(userId)});

        while (cursor.moveToNext()) {
            int beginYear = cursor.getInt(0);
            int beginMonth = cursor.getInt(1);
            int beginDay = cursor.getInt(2);
            long duration = cursor.getLong(3);

            // 只统计本月的记录
            if (beginYear == year && beginMonth == month) {
                // day 从1开始，索引从0开始
                dailyTotals.set(beginDay - 1, dailyTotals.get(beginDay - 1) + duration);
            }
        }
        cursor.close();
        db.close();

        return dailyTotals;
    }
    private List<String> getWeekDateList() {
        List<String> dates = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        calendar.setFirstDayOfWeek(Calendar.MONDAY);
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);//表示星期几 星期一

        //循环把一周七天都加到dates里返回，相当于把一周的打包
        for (int i = 0; i < 7; i++) {
            dates.add(getDateString(calendar));
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }
        return dates;
    }

    private String getDateString(Calendar calendar) {
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        return year + "-" + (month < 10 ? "0" + month : month) +
                "-" + (day < 10 ? "0" + day : day);
    }
}