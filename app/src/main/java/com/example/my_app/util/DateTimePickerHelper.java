package com.example.my_app.util;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;

import java.util.Calendar;

public class DateTimePickerHelper {

    public interface OnDateTimeSelectedListener {
        void onDateTimeSelected(int year, int month, int dayOfMonth, int hour, int minute);
    }

    public static void showDatePicker(Activity activity, int year, int month, int day,
                                      OnDateTimeSelectedListener onDateSelected) {
        new DatePickerDialog(activity,
                (view, y, m, d) -> {
                    showTimePicker(activity, 0, 0, (hour, minute) ->
                            onDateSelected.onDateTimeSelected(y, m, d, hour, minute));
                }, year, month, day).show();
    }

    public static void showDatePicker(Activity activity, int year, int month, int day,
                                      int hour, int minute,
                                      OnDateTimeSelectedListener onDateTimeSelected) {
        new DatePickerDialog(activity,
                (view, y, m, d) -> {
                    showTimePicker(activity, hour, minute, (h, min) ->
                            onDateTimeSelected.onDateTimeSelected(y, m, d, h, min));
                }, year, month, day).show();
    }

    public static void showTimePicker(Activity activity, int hour, int minute,
                                      OnDateTimeSelectedListener onTimeSelected) {
        new TimePickerDialog(activity,
                (view, h, m) -> onTimeSelected.onDateTimeSelected(0, 0, 0, h, m),
                hour, minute, true).show();
    }

    public static String formatTimeDisplay(int year, int month, int day, int hour, int minute) {
        return year + "年" + (month + 1) + "月" + day + "日 " +
                String.format("%02d:%02d", hour, minute);
    }

    public static long calculateDuration(int beginYear, int beginMonth, int beginDay,
                                         int beginHour, int beginMinute,
                                         int finishYear, int finishMonth, int finishDay,
                                         int finishHour, int finishMinute) {
        Calendar beginCal = Calendar.getInstance();
        beginCal.set(beginYear, beginMonth, beginDay, beginHour, beginMinute, 0);
        Calendar finishCal = Calendar.getInstance();
        finishCal.set(finishYear, finishMonth, finishDay, finishHour, finishMinute, 0);
        return finishCal.getTimeInMillis() - beginCal.getTimeInMillis();
    }
}
