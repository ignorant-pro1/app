package com.example.my_app.skill.plan;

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
import com.example.my_app.util.DateTimePickerHelper;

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
                    } else {
                        finishYear = year1; finishMonth = month1; finishDay = dayOfMonth;
                        finishHour = hourOfDay; finishMinute = minute1;
                    }
                    updateTimeDisplay();
                });
    }

    private void updateTimeDisplay() {
        tvBegin.setText(DateTimePickerHelper.formatTimeDisplay(beginYear, beginMonth, beginDay, beginHour, beginMinute));
        tvFinish.setText(DateTimePickerHelper.formatTimeDisplay(finishYear, finishMonth, finishDay, finishHour, finishMinute));

        durationMillis = DateTimePickerHelper.calculateDuration(
                beginYear, beginMonth, beginDay, beginHour, beginMinute,
                finishYear, finishMonth, finishDay, finishHour, finishMinute);

        PlanFormwork temp = new PlanFormwork();
        temp.setDuration(durationMillis);
        tvDuration.setText(temp.formatDuration());
    }
}