package com.example.clickhic;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import org.json.JSONObject;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private GoogleSheetsSender googleSheetsSender;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        googleSheetsSender = new GoogleSheetsSender();

        String userName = getIntent().getStringExtra("USER_NAME");

        MaterialButton userNameButton = findViewById(R.id.user_name_button);
        if (userName != null && !userName.isEmpty()) {
            userNameButton.setText(userName);
        }

        userNameButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });

        Button changeThemeButton = findViewById(R.id.change_theme_button);
        changeThemeButton.setOnClickListener(v -> {
            int currentNightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            if (currentNightMode == Configuration.UI_MODE_NIGHT_YES) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            }
            recreate();
        });

        Button clickMeButton = findViewById(R.id.click_me_button);
        TextInputEditText googleSheetsLink = findViewById(R.id.google_sheets_link);

        clickMeButton.setOnClickListener(v -> {
            try {
                String url = googleSheetsLink.getText().toString().trim();
                if (!Patterns.WEB_URL.matcher(url).matches() || !url.contains("docs.google.com/spreadsheets")) {
                    googleSheetsLink.setError("Неверная ссылка на Google Sheets");
                    return;
                }

                String login = userName;
                if (login == null || login.isEmpty()) {
                    showSnackbar("Ошибка: имя пользователя не найдено. Пожалуйста, войдите снова.");
                    return;
                }

                String datetime = new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.US).format(new Date());
                String sheetlink = url;

                String id = generateSha256(login, datetime, sheetlink);

                JSONObject jsonData = new JSONObject();
                jsonData.put("id", id);
                jsonData.put("login", login);
                jsonData.put("datetime", datetime);
                jsonData.put("sheetlink", sheetlink);

                googleSheetsSender.sendData(jsonData, new GoogleSheetsSender.SenderCallback() {
                    @Override
                    public void onSuccess() {
                        runOnUiThread(() -> showSnackbar("Данные успешно отправлены!"));
                    }

                    @Override
                    public void onFailure(Exception e) {
                        runOnUiThread(() -> showSnackbar("Ошибка отправки: " + e.getMessage()));
                    }
                });

            } catch (Exception e) {
                showSnackbar("Ошибка: " + e.getMessage());
            }
        });
    }

    private String generateSha256(String login, String datetime, String sheetlink) throws Exception {
        String input = login + datetime + sheetlink;
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(input.getBytes("UTF-8"));
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }

    private void showSnackbar(String message) {
        View mainView = findViewById(R.id.main);
        Snackbar.make(mainView, message, Snackbar.LENGTH_LONG).show();
    }
}