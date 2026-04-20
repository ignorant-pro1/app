package com.example.my_app.skill.plan;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.my_app.MainActivity;
import com.example.my_app.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class PlanActivity extends AppCompatActivity {

    TextView tvBegin,tvFinish,tvDuration;
    private int beginYear, beginMonth, beginDay, beginHour, beginMinute;
    private int finishYear, finishMonth, finishDay, finishHour, finishMinute;
    private long durationMillis;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_plan);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SkillPlanDao dao = new SkillPlanDao(this);
        EditText etTitle = findViewById(R.id.title);
        EditText etContent = findViewById(R.id.content);
        int id = getIntent().getIntExtra("id",-1);

        String originalTitle = getIntent().getStringExtra("title");
        String originalContent = getIntent().getStringExtra("content");
        etTitle.setText(originalTitle);
        etContent.setText(originalContent);

        beginYear = getIntent().getIntExtra("beginYear", 0);
        beginMonth = getIntent().getIntExtra("beginMonth", 0);
        beginDay = getIntent().getIntExtra("beginDay", 0);
        beginHour = getIntent().getIntExtra("beginHour", 0);
        beginMinute = getIntent().getIntExtra("beginMinute", 0);
        finishYear = getIntent().getIntExtra("finishYear", 0);
        finishMonth = getIntent().getIntExtra("finishMonth", 0);
        finishDay = getIntent().getIntExtra("finishDay", 0);
        finishHour = getIntent().getIntExtra("finishHour", 0);
        finishMinute = getIntent().getIntExtra("finishMinute", 0);
        durationMillis = getIntent().getLongExtra("durationMillis", 0);
        int originalBeginYear = beginYear;
        int originalBeginMonth = beginMonth;
        int originalBeginDay = beginDay;
        int originalBeginHour = beginHour;
        int originalBeginMinute = beginMinute;
        int originalFinishYear = finishYear;
        int originalFinishMonth = finishMonth;
        int originalFinishDay = finishDay;
        int originalFinishHour = finishHour;
        int originalFinishMinute = finishMinute;

        String title = getIntent().getStringExtra("title");

        etTitle.setText(title);

        Button finish = (Button) findViewById(R.id.btn_finish);
        ImageButton back = (ImageButton) findViewById(R.id.btn_back);
        tvBegin = (TextView) findViewById(R.id.begin_time);
        tvFinish = (TextView) findViewById(R.id.finish_time);
        tvDuration = (TextView) findViewById(R.id.duration);

        updateTimeDisplay();

        tvBegin.setOnClickListener(v -> showDatePicker(true));
        tvFinish.setOnClickListener(v -> showDatePicker(false));


        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newTitle = etTitle.getText().toString();
                String newContent = etContent.getText().toString();
                boolean isTitleChanged = !newTitle.equals(originalTitle);
                boolean isContentChanged = !newContent.equals(originalContent);
                boolean isTimeChanged = (beginYear != originalBeginYear) || (beginMonth != originalBeginMonth) ||
                        (beginDay != originalBeginDay) || (beginHour != originalBeginHour) ||
                        (beginMinute != originalBeginMinute) || (finishYear != originalFinishYear) ||
                        (finishMonth != originalFinishMonth) || (finishDay != originalFinishDay) ||
                        (finishHour != originalFinishHour) || (finishMinute != originalFinishMinute);

                if (!isTitleChanged || !isContentChanged || !isTimeChanged){
                    finish();
                }else {
                    AlertDialog.Builder builder = new AlertDialog.Builder(PlanActivity.this);
                    builder.setTitle("提示");
                    builder.setMessage("本页面内容已经发生改变，是否保存？");
                    builder.setPositiveButton("是", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dao.update(id, newTitle, newContent,
                                    beginYear, beginMonth, beginDay, beginHour, beginMinute,
                                    finishYear, finishMonth, finishDay, finishHour, finishMinute,
                                    durationMillis,0);
                            Toast.makeText(PlanActivity.this,"更新成功！",Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    });
                    builder.setNegativeButton("否", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            finish();
                        }
                    });
                    builder.show();
                }
                //之后在这里加个else作用是返回时提示内容已经被修改 询问是否保存 是更新数据 否直接原数据
            }
        });
        finish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newTitle = etTitle.getText().toString();
                String newContent = etContent.getText().toString();
                SharedPreferences sp = getSharedPreferences("user", MODE_PRIVATE);
                int userId = sp.getInt("userId", -1);
                if (id != -1){
                    boolean isTitleChanged = !newTitle.equals(originalTitle);
                    boolean isContentChanged = !newContent.equals(originalContent);
                    boolean isTimeChanged = (beginYear != originalBeginYear) || (beginMonth != originalBeginMonth) ||
                            (beginDay != originalBeginDay) || (beginHour != originalBeginHour) ||
                            (beginMinute != originalBeginMinute) || (finishYear != originalFinishYear) ||
                            (finishMonth != originalFinishMonth) || (finishDay != originalFinishDay) ||
                            (finishHour != originalFinishHour) || (finishMinute != originalFinishMinute);

                    if(isContentChanged || isTitleChanged || isTimeChanged){
                        dao.update(id, newTitle, newContent,
                                beginYear, beginMonth, beginDay, beginHour, beginMinute,
                                finishYear, finishMonth, finishDay, finishHour, finishMinute,
                                durationMillis,0);
                        Toast.makeText(PlanActivity.this,"更新成功！",Toast.LENGTH_SHORT).show();
                    }
                    finish();
                }else {
                    long result = dao.insert(userId, newTitle, newContent,
                            beginYear, beginMonth, beginDay, beginHour, beginMinute,
                            finishYear, finishMonth, finishDay, finishHour, finishMinute,
                            durationMillis,0);
                    Toast.makeText(PlanActivity.this,"创建成功！",Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        });
    }
    private void showDatePicker(boolean isSettingBegin) {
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
                    showTimePicker(isSettingBegin);
                }, year, month, day);
        datePickerDialog.show();
    }

    // 时间选择器
    private void showTimePicker(boolean isSettingBegin) {
        int hour = isSettingBegin ? beginHour : finishHour;
        int minute = isSettingBegin ? beginMinute : finishMinute;

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, hourOfDay, minute1) -> {
                    if (isSettingBegin) {
                        beginHour = hourOfDay;
                        beginMinute = minute1;
                    } else {
                        finishHour = hourOfDay;
                        finishMinute = minute1;
                    }
                    updateTimeDisplay();
                }, hour, minute, true);
        timePickerDialog.show();
    }

    private void updateTimeDisplay() {
        String beginTime = beginYear + "年" + (beginMonth + 1) + "月" + beginDay + "日 " +
                String.format("%02d:%02d", beginHour, beginMinute);
        String finishTime = finishYear + "年" + (finishMonth + 1) + "月" + finishDay + "日 " +
                String.format("%02d:%02d", finishHour, finishMinute);

        tvBegin.setText(beginTime);
        tvFinish.setText(finishTime);

        // 计算持续时间
        Calendar beginCal = Calendar.getInstance();
        beginCal.set(beginYear, beginMonth, beginDay, beginHour, beginMinute, 0);
        Calendar finishCal = Calendar.getInstance();
        finishCal.set(finishYear, finishMonth, finishDay, finishHour, finishMinute, 0);
        durationMillis = finishCal.getTimeInMillis() - beginCal.getTimeInMillis();

        PlanFormwork temp = new PlanFormwork();
        temp.setDuration(durationMillis);
        tvDuration.setText(temp.formatDuration());
    }
}