package com.example.clickhic;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Base64;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public class MainActivity extends BaseActivity {

    private GoogleSheetsSender googleSheetsSender;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        googleSheetsSender = new GoogleSheetsSender();
        sharedPreferences = getSharedPreferences(SettingsActivity.PREFS_NAME, MODE_PRIVATE);

        String login = getIntent().getStringExtra("USER_NAME");

        MaterialButton userNameButton = findViewById(R.id.user_name_button);
        if (login != null && !login.isEmpty()) {
            userNameButton.setText(login);
        }

        userNameButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.settings_button).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        TextInputEditText googleSheetsLink = findViewById(R.id.google_sheets_link);
        googleSheetsLink.setText(sharedPreferences.getString(SettingsActivity.KEY_DEFAULT_SHEET_URL, ""));


        Button clickMeButton = findViewById(R.id.click_me_button);

        clickMeButton.setOnClickListener(v -> {
            try {
                String sheetlink = Objects.requireNonNull(googleSheetsLink.getText()).toString().trim();

                if (!Patterns.WEB_URL.matcher(sheetlink).matches() || !sheetlink.contains("docs.google.com/spreadsheets")) {
                    googleSheetsLink.setError("Неверная ссылка на Google Sheets");
                    return;
                }

                if (login == null || login.isEmpty()) {
                    showSnackbar("Ошибка: имя пользователя не найдено. Пожалуйста, войдите снова.");
                    return;
                }

                String datetimeFormat = sharedPreferences.getString(SettingsActivity.DEFAULT_DATETIME_FORMAT, "");
                if (datetimeFormat.isEmpty()) { datetimeFormat = "dd.MM.yyyy HH:mm:ss"; }
                String datetime = new SimpleDateFormat(datetimeFormat, Locale.US).format(new Date());

                String id = generateSha256(login, datetime, sheetlink);

                JSONObject jsonData = new JSONObject();
                jsonData.put("id", id);
                jsonData.put("login", login);
                jsonData.put("datetime", datetime);
                jsonData.put("sheetlink", sheetlink);

                String webAppUrl = sharedPreferences.getString(SettingsActivity.KEY_WEB_APP_URL, "");

                googleSheetsSender.sendData(webAppUrl, jsonData, new GoogleSheetsSender.SenderCallback() {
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
        String input = generateSalt() + login + datetime + sheetlink + generateSalt();
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }

    private String generateSalt(){
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.encodeToString(salt, Base64.DEFAULT);
    }

    private void showSnackbar(String message) {
        View mainView = findViewById(R.id.main);
        Snackbar.make(mainView, message, Snackbar.LENGTH_LONG).show();
    }
}