package com.example.my_app.register;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.my_app.R;

public class LoginActivity extends AppCompatActivity implements View.OnClickListener{

    private UsersDao usersDao;
    private SharedPreferences sharedPreferences;
    private CheckBox remember;
    private EditText usernameInput;
    private EditText passwordInput;
    private String password;
    private String username;
    private View loading;//之前做虚拟加载的时候用的 现在用不到了


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        usersDao = new UsersDao(this);
        Button TurnToRegister = (Button) findViewById(R.id.turn_to_register);
        Button TurnToLogin = (Button) findViewById(R.id.turn_to_login);
        Button login = (Button) findViewById(R.id.login);
        remember  = (CheckBox) findViewById(R.id.remember_password);
        usernameInput = findViewById(R.id.username_input);
        passwordInput = findViewById(R.id.password_input);
        loading = findViewById(R.id.loading);

        TurnToLogin.setOnClickListener(this);
        TurnToRegister.setOnClickListener(this);
        login.setOnClickListener(this);
        sharedPreferences = getSharedPreferences("register",MODE_PRIVATE);

        loadUser();

    }

    @Override
    public void onClick(View v){
        username = usernameInput.getText().toString();
        password = passwordInput.getText().toString();
        if (v.getId() == R.id.login) {
                boolean success = usersDao.login(username,password);
                if (success){
                    saveUser(username,password);
                    Toast.makeText(LoginActivity.this,"注册成功！",Toast.LENGTH_SHORT).show();
                    finish();
                }else {
                    Toast.makeText(LoginActivity.this,"用户名已存在！",Toast.LENGTH_SHORT).show();
                }
                //后续可以考虑加自动跳转回登录页面，以及注册的相关要求。
                //已加未辜负。
        } else if (v.getId() == R.id.turn_to_register) {
            finish();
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

    @Override
    protected void onPause() {
        super.onPause();
        if (loading != null) {
            loading.setVisibility(View.GONE);
        }
    }
}