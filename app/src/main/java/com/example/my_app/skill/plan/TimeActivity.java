package com.example.my_app.skill.plan;

import android.app.DatePickerDialog;

import android.app.TimePickerDialog;

import android.content.Intent;
import android.os.Bundle;

import android.util.Log;
import android.view.View;
import android.widget.Button;

import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.my_app.R;

import java.util.Calendar;

public class TimeActivity extends AppCompatActivity{

    private Button beginButton;
    private Button finishButton;
    private EditText title;
    private int beginYear, beginMonth, beginDay, beginHour, beginMinute;
    private int finishYear, finishMonth, finishDay, finishHour, finishMinute;
    private boolean isSettingBegin = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_time);

        beginButton = findViewById(R.id.begin_time);
        finishButton = findViewById(R.id.finish_time);
        title = findViewById(R.id.name_input);


        Calendar calendar = Calendar.getInstance();
        beginYear = calendar.get(Calendar.YEAR);
        beginMonth = calendar.get(Calendar.MONTH);
        beginDay = calendar.get(Calendar.DAY_OF_MONTH);
        beginHour = calendar.get(Calendar.HOUR_OF_DAY);
        beginMinute = calendar.get(Calendar.MINUTE);
        finishYear = beginYear;
        finishMonth = beginMonth;
        finishDay = beginDay;
        finishHour = beginHour;
        finishMinute = beginMinute;

        beginButton.setOnClickListener(v -> {
            isSettingBegin = true;
            showDatePicker();
        });

        finishButton.setOnClickListener(v -> {
            isSettingBegin = false;
            showDatePicker();
        });
        ImageButton btnBack = (ImageButton) findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> {
            finish();
        });

        Button btnCreate = (Button) findViewById(R.id.create);
        btnCreate.setOnClickListener(v -> {
            Intent intent = new Intent(TimeActivity.this, PlanActivity.class);
            intent.putExtra("beginYear", beginYear);
            intent.putExtra("beginMonth", beginMonth);
            intent.putExtra("beginDay", beginDay);
            intent.putExtra("beginHour", beginHour);
            intent.putExtra("beginMinute", beginMinute);
            intent.putExtra("finishYear", finishYear);
            intent.putExtra("finishMonth", finishMonth);
            intent.putExtra("finishDay", finishDay);
            intent.putExtra("finishHour", finishHour);
            intent.putExtra("finishMinute", finishMinute);
            intent.putExtra("title",title.getText().toString());

            Calendar beginCal = Calendar.getInstance();
            beginCal.set(beginYear, beginMonth, beginDay, beginHour, beginMinute);

            Calendar finishCal = Calendar.getInstance();
            finishCal.set(finishYear, finishMonth, finishDay, finishHour, finishMinute);

            long durationMillis = finishCal.getTimeInMillis() - beginCal.getTimeInMillis();
            intent.putExtra("durationMillis", durationMillis);
            startActivity(intent);
        });
    }


    // 日期选择器
    private void showDatePicker() {
        int year = isSettingBegin ? beginYear : finishYear;
        int month = isSettingBegin ? beginMonth : finishMonth;
        int day = isSettingBegin ? beginDay : finishDay;

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, month1, dayOfMonth) -> {
                    if (isSettingBegin) {
                        beginYear = year1;
                        beginMonth = month1;
                        beginDay = dayOfMonth;
                    } else {
                        finishYear = year1;
                        finishMonth = month1;
                        finishDay = dayOfMonth;
                    }
                    // 日期选完后，再弹出时间选择器
                    showTimePicker();
                }, year, month, day);
        datePickerDialog.show();
    }

    // 时间选择器
    private void showTimePicker() {
        int hour = isSettingBegin ? beginHour : finishHour;
        int minute = isSettingBegin ? beginMinute : finishMinute;

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, hourOfDay, minute1) -> {
                    if (isSettingBegin) {
                        beginHour = hourOfDay;
                        beginMinute = minute1;
                        updateBeginButton();
                    } else {
                        finishHour = hourOfDay;
                        finishMinute = minute1;
                        updateFinishButton();
                    }
                }, hour, minute, true);
        timePickerDialog.show();
    }

    private void updateBeginButton() {
        String display = String.format("开始时间：%d年%d月%d日 %02d:%02d",
                beginYear, beginMonth + 1, beginDay, beginHour, beginMinute);
        beginButton.setText(display);
    }

    // 更新结束时间按钮显示
    private void updateFinishButton() {
        String display = String.format("结束时间：%d年%d月%d日 %02d:%02d",
                finishYear, finishMonth + 1, finishDay, finishHour, finishMinute);
        finishButton.setText(display);
    }

}
