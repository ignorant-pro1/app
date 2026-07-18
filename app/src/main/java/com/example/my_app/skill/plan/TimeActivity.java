package com.example.my_app.skill.plan;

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
import com.example.my_app.util.DateTimePickerHelper;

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

            long durationMillis = DateTimePickerHelper.calculateDuration(
                    beginYear, beginMonth, beginDay, beginHour, beginMinute,
                    finishYear, finishMonth, finishDay, finishHour, finishMinute);
            intent.putExtra("durationMillis", durationMillis);
            startActivity(intent);
        });
    }


    private void showDatePicker() {
        int y = isSettingBegin ? beginYear : finishYear;
        int m = isSettingBegin ? beginMonth : finishMonth;
        int d = isSettingBegin ? beginDay : finishDay;
        int h = isSettingBegin ? beginHour : finishHour;
        int min = isSettingBegin ? beginMinute : finishMinute;

        DateTimePickerHelper.showDatePicker(this, y, m, d, h, min,
                (year1, month1, dayOfMonth, hourOfDay, minute1) -> {
                    if (isSettingBegin) {
                        beginYear = year1; beginMonth = month1; beginDay = dayOfMonth;
                        beginHour = hourOfDay; beginMinute = minute1;
                        updateBeginButton();
                    } else {
                        finishYear = year1; finishMonth = month1; finishDay = dayOfMonth;
                        finishHour = hourOfDay; finishMinute = minute1;
                        updateFinishButton();
                    }
                });
    }

    private void updateBeginButton() {
        beginButton.setText("开始时间：" + DateTimePickerHelper.formatTimeDisplay(
                beginYear, beginMonth, beginDay, beginHour, beginMinute));
    }

    private void updateFinishButton() {
        finishButton.setText("结束时间：" + DateTimePickerHelper.formatTimeDisplay(
                finishYear, finishMonth, finishDay, finishHour, finishMinute));
    }

}
