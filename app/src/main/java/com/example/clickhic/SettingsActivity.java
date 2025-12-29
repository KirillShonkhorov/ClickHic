package com.example.clickhic;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Objects;

public class SettingsActivity extends AppCompatActivity {

    private TextInputEditText webAppUrlEditText;
    private TextInputEditText sheetsUrlEditText;
    private AutoCompleteTextView themeDropdown;
    private SharedPreferences sharedPreferences;

    public static final String PREFS_NAME = "ClickHicPrefs";
    public static final String KEY_WEB_APP_URL = "WEB_APP_URL";
    public static final String KEY_DEFAULT_SHEET_URL = "DEFAULT_SHEET_URL";
    public static final String KEY_THEME = "THEME_PREFERENCE";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        int theme = sharedPreferences.getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        AppCompatDelegate.setDefaultNightMode(theme);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Set fullscreen mode
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat windowInsetsController = new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars());
        windowInsetsController.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);


        webAppUrlEditText = findViewById(R.id.web_app_url_edit_text);
        sheetsUrlEditText = findViewById(R.id.sheets_url_edit_text);
        themeDropdown = findViewById(R.id.theme_dropdown);
        MaterialButton applyButton = findViewById(R.id.apply_settings_button);
        findViewById(R.id.back_button).setOnClickListener(v -> finish());

        setupThemeDropdown();
        loadSettings();

        applyButton.setOnClickListener(v -> saveSettings());
    }

    private void setupThemeDropdown() {
        String[] themeOptions = getResources().getStringArray(R.array.theme_options);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, themeOptions);
        themeDropdown.setAdapter(adapter);
    }

    private void loadSettings() {
        webAppUrlEditText.setText(sharedPreferences.getString(KEY_WEB_APP_URL, ""));
        sheetsUrlEditText.setText(sharedPreferences.getString(KEY_DEFAULT_SHEET_URL, ""));

        int theme = sharedPreferences.getInt(KEY_THEME, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        if (theme == AppCompatDelegate.MODE_NIGHT_NO) {
            themeDropdown.setText("Светлая", false);
        } else if (theme == AppCompatDelegate.MODE_NIGHT_YES) {
            themeDropdown.setText("Тёмная", false);
        } else {
            themeDropdown.setText("Системная", false);
        }
    }

    private void saveSettings() {
        String webAppUrl = Objects.requireNonNull(webAppUrlEditText.getText()).toString().trim();
        String sheetsUrl = Objects.requireNonNull(sheetsUrlEditText.getText()).toString().trim();

        if (!Patterns.WEB_URL.matcher(webAppUrl).matches()) {
            webAppUrlEditText.setError("Неверная ссылка");
            return;
        }
        if (!sheetsUrl.isEmpty() && !Patterns.WEB_URL.matcher(sheetsUrl).matches()) {
            sheetsUrlEditText.setError("Неверная ссылка");
            return;
        }

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_WEB_APP_URL, webAppUrl);
        editor.putString(KEY_DEFAULT_SHEET_URL, sheetsUrl);

        String selectedTheme = themeDropdown.getText().toString();
        int themeToSave;
        if (selectedTheme.equals("Светлая")) {
            themeToSave = AppCompatDelegate.MODE_NIGHT_NO;
        } else if (selectedTheme.equals("Тёмная")) {
            themeToSave = AppCompatDelegate.MODE_NIGHT_YES;
        } else {
            themeToSave = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        }

        editor.putInt(KEY_THEME, themeToSave);
        editor.apply();

        AppCompatDelegate.setDefaultNightMode(themeToSave);

        View contextView = findViewById(android.R.id.content);
        Snackbar.make(contextView, "Настройки сохранены", Snackbar.LENGTH_SHORT).show();
    }
}