package com.s23010538.cropcartapp;



import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Toast;

public class SettingActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);

        // Dark Mode Switch
        SwitchCompat darkModeSwitch = findViewById(R.id.dark_mode_switch);
        darkModeSwitch.setChecked(AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES);

        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
            recreate(); // Restart activity to apply theme
        });

        // Notifications Switch
        SwitchCompat notificationsSwitch = findViewById(R.id.notifications_switch);
        notificationsSwitch.setChecked(true); // Default to on
        notificationsSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Toast.makeText(this, "Notifications " + (isChecked ? "enabled" : "disabled"),
                    Toast.LENGTH_SHORT).show();
        });

        // Reset Password
        LinearLayout resetPassword = findViewById(R.id.reset_password);
        resetPassword.setOnClickListener(v -> {
            // Start password reset activity
            startActivity(new Intent(this, ResetPasswordActivity.class));
        });

        LinearLayout brightness = findViewById(R.id.brightness);
        brightness.setOnClickListener(v -> {
            // Start password reset activity
            startActivity(new Intent(this, SensorsActivity.class));
        });

        // Logout Button
        Button logoutButton = findViewById(R.id.logout_button);
        logoutButton.setOnClickListener(v -> {
            // Handle logout logic
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            finish(); // Close settings activity
        });
    }
}