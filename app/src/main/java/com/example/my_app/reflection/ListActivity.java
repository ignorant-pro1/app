package com.example.my_app.reflection;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.my_app.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ListActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        ReflectionDao dao = new ReflectionDao(this);
        EditText etTitle = findViewById(R.id.title);
        EditText etContent = findViewById(R.id.content);
        int id = getIntent().getIntExtra("id",-1);
        String titleText = getIntent().getStringExtra("title");
        String contentText = getIntent().getStringExtra("content");
        etTitle.setText(titleText);
        etContent.setText(contentText);
        Button finish = (Button) findViewById(R.id.btn_finish);
        ImageButton back = (ImageButton) findViewById(R.id.btn_back);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        finish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newTitle = etTitle.getText().toString();
                String newcontent = etContent.getText().toString();
                SharedPreferences sp = getSharedPreferences("user", MODE_PRIVATE);
                int userId = sp.getInt("userId", -1);
                // simpledateformat 可以把时间转换成年月日的形式
                String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                if (id != -1){
                    dao.update(id,newTitle,newcontent);
                }else {
                    dao.insert(userId,newTitle,newcontent,date);
                }
                Toast.makeText(ListActivity.this,"保存成功！",Toast.LENGTH_SHORT).show();
                sp = getSharedPreferences("reflection",MODE_PRIVATE);
                String latestTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
                sp.edit().putString("lastest_time",latestTime).apply();
                finish();
            }
        });
    }
}