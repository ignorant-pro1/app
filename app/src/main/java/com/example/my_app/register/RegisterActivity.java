package com.example.my_app.register;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.my_app.MainActivity;
import com.example.my_app.R;

public class RegisterActivity extends AppCompatActivity implements View.OnClickListener {

    private UsersDao usersDao;
    private SharedPreferences sharedPreferences;
    private EditText usernameInput;
    private CheckBox remember;
    private EditText passwordInput;
    private String password;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        usersDao = new UsersDao(this);

        Button TurnToRegister = (Button) findViewById(R.id.turn_to_register);
        Button TurnToLogin = (Button) findViewById(R.id.turn_to_login);
        Button Register = (Button) findViewById(R.id.register);
        Button forget = (Button) findViewById(R.id.forget_password);
        remember = (CheckBox) findViewById(R.id.remember_password);
        usernameInput = findViewById(R.id.username_input);
        passwordInput = findViewById(R.id.password_input);


        TurnToLogin.setOnClickListener(this);
        TurnToRegister.setOnClickListener(this);
        Register.setOnClickListener(this);
        forget.setOnClickListener(this);
        sharedPreferences = getSharedPreferences("reg_and_log",MODE_PRIVATE);

        loadUser();
    }

    @Override
    public void onClick(View v){
        //效率比较低，但是switch case后面不能用R.id.XXX,后续根据运行情况观察是否有解决方法
        username = usernameInput.getText().toString();
        password = passwordInput.getText().toString();
        if (v.getId() == R.id.register){
            //后续要加用户名和密码的校对，不同情况下的不同Toast，忘记密码功能。
            //明天再完善
                boolean success = usersDao.register(username,password);
                if (success){
                    int userId = usersDao.getUserId(username);
                    SharedPreferences sp = getSharedPreferences("user", MODE_PRIVATE);
                    sp.edit().putInt("userId", userId).apply();
                    Toast.makeText(RegisterActivity.this,"登录成功！",Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                    startActivity(intent);
                    saveUser(username,password);
                    finish();//关闭登录页 这样用户点击返回不会退出到登录页面
                }else if(username.isEmpty()){
                    Toast.makeText(RegisterActivity.this,"用户名不能为空！",Toast.LENGTH_SHORT).show();
                }else if (password.isEmpty()){
                    Toast.makeText(RegisterActivity.this,"密码不能为空！",Toast.LENGTH_SHORT).show();
                }else {
                    Toast.makeText(RegisterActivity.this,"用户名或密码错误！",Toast.LENGTH_SHORT).show();
                }
        }else if (v.getId() == R.id.turn_to_login){
                Intent intent = new Intent(RegisterActivity .this, LoginActivity.class);
                startActivity(intent);
        }else if (v.getId() == R.id.forget_password){
            showResetPasswordDialog();
        }
    }

    private void loadUser(){
        boolean isRemember = sharedPreferences.getBoolean("remember",false);
        remember.setChecked(isRemember);
        if (isRemember){
            String savedUsername = sharedPreferences.getString("username","");
            String savedPassword = sharedPreferences.getString("password","");
            usernameInput.setText(savedUsername);
            passwordInput.setText(savedPassword);
        }
    }

    private void saveUser(String username,String password){
        SharedPreferences.Editor editor = sharedPreferences.edit();
        if (remember.isChecked()){
            editor.putBoolean("remember",true);
            editor.putString("username",username);
            editor.putString("password",password);
        }else {
            editor.remove("username");
            editor.remove("password");
            editor.putBoolean("remember",false);
        }
        editor.apply();
    }

    private void showResetPasswordDialog() {
        // 创建一个输入框
        EditText etUsername = new EditText(this);
        etUsername.setHint("请输入用户名");
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("重置密码");
        builder.setMessage("重置后密码为: 123456");
        builder.setView(etUsername);
        builder.setPositiveButton("重置", (dialog, which) -> {
            String username = etUsername.getText().toString().trim();
            if (username.isEmpty()) {
                Toast.makeText(this, "请输入用户名", Toast.LENGTH_SHORT).show();
                return;
            }
            // 检查用户是否存在
            if (usersDao.isUsernameExists(username)) {
                boolean success = usersDao.resetPassword(username, "123456");
                if (success) {
                    Toast.makeText(this, "密码已重置为: 123456", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "重置失败", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "用户名不存在", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("取消", null);
        builder.show();
    }
}