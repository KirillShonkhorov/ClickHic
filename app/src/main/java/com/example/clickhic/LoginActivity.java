package com.example.clickhic;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import com.google.android.material.textfield.TextInputEditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        TextInputEditText loginEditText = findViewById(R.id.login_edit_text);
        Button authorizeButton = findViewById(R.id.authorize_button);
        Button changeThemeButton = findViewById(R.id.change_theme_button);

        authorizeButton.setOnClickListener(v -> {
            String login = loginEditText.getText().toString().trim();
            if (TextUtils.isEmpty(login) || login.length() < 3) {
                loginEditText.setError("Логин должен содержать не менее 3 символов");
                return;
            }

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.putExtra("USER_NAME", login); // Pass login to MainActivity
            startActivity(intent);
            finish();
        });

        changeThemeButton.setOnClickListener(v -> {
            int currentNightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            if (currentNightMode == Configuration.UI_MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            }
            recreate();
        });
    }
}