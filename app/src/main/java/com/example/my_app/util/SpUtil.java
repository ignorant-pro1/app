package com.example.my_app.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.CheckBox;
import android.widget.EditText;

public class SpUtil {

    public static void loadSavedCredentials(SharedPreferences sp, CheckBox remember,
                                            EditText usernameInput, EditText passwordInput) {
        boolean isRemember = sp.getBoolean("remember", false);
        remember.setChecked(isRemember);
        if (isRemember) {
            usernameInput.setText(sp.getString("username", ""));
            passwordInput.setText(sp.getString("password", ""));
        }
    }

    public static void saveCredentials(SharedPreferences sp, CheckBox remember,
                                       String username, String password) {
        SharedPreferences.Editor editor = sp.edit();
        if (remember.isChecked()) {
            editor.putBoolean("remember", true);
            editor.putString("username", username);
            editor.putString("password", password);
        } else {
            editor.remove("username");
            editor.remove("password");
            editor.putBoolean("remember", false);
        }
        editor.apply();
    }
}
