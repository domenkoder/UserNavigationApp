package com.domenkoder.usernavigationapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.materialswitch.MaterialSwitch;

public class SettingsActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "app_settings";
    public static final String KEY_DARK_MODE = "dark_mode";
    public static final String KEY_VIEW_MODE = "view_mode"; // "list" or "grid"
    public static final String KEY_FONT_SIZE = "font_size"; // "normal" or "large"

    private MaterialSwitch switchDarkMode;
    private RadioGroup rgViewMode, rgFontSize;
    private RadioButton rbModeList, rbModeGrid, rbFontNormal, rbFontLarge;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.toolbar_settings);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_settings);
        }

        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        switchDarkMode = findViewById(R.id.switch_dark_mode);
        rgViewMode = findViewById(R.id.rg_view_mode);
        rgFontSize = findViewById(R.id.rg_font_size);
        rbModeList = findViewById(R.id.rb_mode_list);
        rbModeGrid = findViewById(R.id.rb_mode_grid);
        rbFontNormal = findViewById(R.id.rb_font_normal);
        rbFontLarge = findViewById(R.id.rb_font_large);

        boolean isDarkMode = prefs.getBoolean(KEY_DARK_MODE, false);
        switchDarkMode.setChecked(isDarkMode);

        String viewMode = prefs.getString(KEY_VIEW_MODE, "list");
        if ("grid".equalsIgnoreCase(viewMode)) {
            rbModeGrid.setChecked(true);
        } else {
            rbModeList.setChecked(true);
        }

        String fontSize = prefs.getString(KEY_FONT_SIZE, "normal");
        if ("large".equalsIgnoreCase(fontSize)) {
            rbFontLarge.setChecked(true);
        } else {
            rbFontNormal.setChecked(true);
        }

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean(KEY_DARK_MODE, isChecked).apply();
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        rgViewMode.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_mode_grid) {
                prefs.edit().putString(KEY_VIEW_MODE, "grid").apply();
            } else {
                prefs.edit().putString(KEY_VIEW_MODE, "list").apply();
            }
        });

        rgFontSize.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_font_large) {
                prefs.edit().putString(KEY_FONT_SIZE, "large").apply();
            } else {
                prefs.edit().putString(KEY_FONT_SIZE, "normal").apply();
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}