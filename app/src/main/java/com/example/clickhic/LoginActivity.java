package com.example.clickhic;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Objects;

public class LoginActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        TextInputEditText loginEditText = findViewById(R.id.login_edit_text);
        Button authorizeButton = findViewById(R.id.authorize_button);

        authorizeButton.setOnClickListener(v -> {
            String login = Objects.requireNonNull(loginEditText.getText()).toString().trim();
            if (TextUtils.isEmpty(login) || login.length() < 3) {
                loginEditText.setError("Логин должен содержать не менее 3 символов");
                return;
            }

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.putExtra("USER_NAME", login);
            startActivity(intent);
            finish();
        });
    }
}