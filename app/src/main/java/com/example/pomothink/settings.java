package com.example.pomothink;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Switch;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class settings extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply the theme before calling super.onCreate
        SharedPreferences sharedPreferences = getSharedPreferences("AppSettingsPrefs", MODE_PRIVATE);
        boolean isDarkMode = sharedPreferences.getBoolean("DarkMode", false);
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        // Initialize UI elements

        Button Information = findViewById(R.id.PIbutt);
        ImageView back = findViewById(R.id.backtohome);
        Switch themeSwitch = findViewById(R.id.themeSwitch);

        Information.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(settings.this, AccountInformation.class);
                startActivity(intent);
                finish();
            }
        });
        // Set the initial state of the switch based on current theme mode
        themeSwitch.setChecked(isDarkMode);

        // Handle back button click
        back.setOnClickListener(view -> {
            finish();  // Close the current settings activity
        });

        // Handle theme switch changes
        themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Save the user's theme preference in SharedPreferences
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean("DarkMode", isChecked);
            editor.apply();

            // Apply the selected theme
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }

            // Restart the application to apply the theme change
            Intent intent = new Intent(settings.this, HomePage.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            // Close the settings activity
        });
    }
}
