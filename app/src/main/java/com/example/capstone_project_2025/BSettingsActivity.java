package com.example.capstone_project_2025;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

import java.util.Locale;

public class BSettingsActivity extends AppCompatActivity {

    Spinner spinnerLanguage;
    Button btnApply, btnEditProfile, btnLogout;

    String[] languages = {"English", "Telugu", "Hindi", "Tamil", "Kannada"};
    String[] codes = {"en", "te", "hi", "ta", "kn"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bsettings);

        spinnerLanguage = findViewById(R.id.spinnerLanguage);
        btnApply = findViewById(R.id.btnApplyLanguage);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnLogout = findViewById(R.id.btnLogout);

        // Load saved language
        SharedPreferences prefs = getSharedPreferences("AppSettings", MODE_PRIVATE);
        String savedLang = prefs.getString("language", "en");

        int index = 0;
        for (int i = 0; i < codes.length; i++) {
            if (codes[i].equals(savedLang)) index = i;
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, languages);
        spinnerLanguage.setAdapter(adapter);
        spinnerLanguage.setSelection(index);

        btnApply.setOnClickListener(v -> {
            int pos = spinnerLanguage.getSelectedItemPosition();
            setLocale(codes[pos]);
        });

        btnEditProfile.setOnClickListener(v -> {
            startActivity(new Intent(BSettingsActivity.this, BProfileActivity.class));
        });

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(BSettingsActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void setLocale(String langCode) {
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);

        Configuration config = new Configuration();
        config.setLocale(locale);

        getResources().updateConfiguration(config, getResources().getDisplayMetrics());

        SharedPreferences.Editor editor = getSharedPreferences("AppSettings", MODE_PRIVATE).edit();
        editor.putString("language", langCode);
        editor.apply();

        Toast.makeText(this, "Language updated", Toast.LENGTH_SHORT).show();

        // Restart activity for changes to apply
        startActivity(new Intent(this, BSettingsActivity.class));
        finish();
    }
}
