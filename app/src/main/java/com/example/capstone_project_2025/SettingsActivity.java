package com.example.capstone_project_2025;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import java.util.Locale;

public class SettingsActivity extends AppCompatActivity {

    private Switch switchDarkMode;
    private Spinner spLanguage;
    private Button btnAbout, btnHelp;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);

        switchDarkMode = findViewById(R.id.switchDarkMode);
        spLanguage = findViewById(R.id.spLanguage);
        btnAbout = findViewById(R.id.btnAbout);
        btnHelp = findViewById(R.id.btnHelp);

        // 1️⃣ Dark Mode toggle
        boolean darkMode = prefs.getBoolean("darkMode", false);
        switchDarkMode.setChecked(darkMode);
        applyDarkMode(darkMode);

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            applyDarkMode(isChecked);
            prefs.edit().putBoolean("darkMode", isChecked).apply();
        });

        // 2️⃣ Language dropdown
        String[] languages = {"English", "हिंदी", "తెలుగు","ಕನ್ನಡ", "தமிழ்"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, languages);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLanguage.setAdapter(adapter);

        // Set saved language
        String savedLang = prefs.getString("language", "en");
        if (savedLang.equals("hi")) spLanguage.setSelection(1);
        else if (savedLang.equals("te")) spLanguage.setSelection(2);
        else if (savedLang.equals("ka")) spLanguage.setSelection(3);
        else if (savedLang.equals("ta")) spLanguage.setSelection(4);

        else spLanguage.setSelection(0);

        spLanguage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                String langCode = "en"; // default
                if (position == 1) langCode = "hi"; // Hindi
                else if (position == 2) langCode = "te"; // Telugu
                else if (position == 3) langCode = "ka";
                else if (position == 4) langCode = "ta";

                setLocale(langCode);
                prefs.edit().putString("language", langCode).apply();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // 3️⃣ About App
        btnAbout.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("About App")
                    .setMessage("Farmer App v1.0\n\nDeveloped as part of Capstone Project 2025.\n\nThis app helps farmers manage crops, sales, and profiles easily.")
                    .setPositiveButton("OK", null)
                    .show();
        });

        // 4️⃣ Help & Support
        btnHelp.setOnClickListener(v -> {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:support@farmerapp.com"));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Farmer App Support");
            startActivity(emailIntent);
        });
    }

    private void applyDarkMode(boolean enabled) {
        if (enabled) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }

    private void setLocale(String langCode) {
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
    }
}
