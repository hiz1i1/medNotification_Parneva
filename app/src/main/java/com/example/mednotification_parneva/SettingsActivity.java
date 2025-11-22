package com.example.mednotification_parneva;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class SettingsActivity extends AppCompatActivity {

    private static final String PREFS = "med_settings";
    private static final String KEY_NOTIFICATIONS = "notifications_enabled";
    private static final String KEY_DARK_THEME = "dark_theme";

    private Switch switchNotifications;
    private Switch switchDarkTheme;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        // Тему лучше применять до super.onCreate, но для простоты оставим так
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        switchNotifications = findViewById(R.id.switchNotifications);
        switchDarkTheme = findViewById(R.id.switchDarkTheme);

        Button btnSave = findViewById(R.id.btnSaveSettings);
        Button btnBack = findViewById(R.id.btnBackSettings);
        Button btnLogout = findViewById(R.id.btnLogout);

        btnSave.setOnClickListener(v -> {
            finish();
        });


        btnLogout.setOnClickListener(v -> {
            // Удаляем реальный токен
            AuthStorage.clearToken();

            // Переходим на экран логина
            Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);

            finish();
        });


        btnBack.setOnClickListener(v -> finish());


        boolean notificationsEnabled = prefs.getBoolean(KEY_NOTIFICATIONS, true);
        boolean darkThemeEnabled = prefs.getBoolean(KEY_DARK_THEME, false);

        switchNotifications.setChecked(notificationsEnabled);
        switchDarkTheme.setChecked(darkThemeEnabled);

        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_NOTIFICATIONS, isChecked).apply();
        });

        switchDarkTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_DARK_THEME, isChecked).apply();

            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });

    }

    public static boolean areNotificationsEnabled(SharedPreferences prefs) {
        return prefs.getBoolean(KEY_NOTIFICATIONS, true);
    }
}
