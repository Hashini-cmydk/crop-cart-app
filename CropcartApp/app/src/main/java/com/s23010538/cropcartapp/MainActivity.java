package com.s23010538.cropcartapp;



import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import android.content.Intent;
import android.widget.LinearLayout;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        LinearLayout mapLayout = findViewById(R.id.mapLayout);
        mapLayout.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, MapActivity.class));
        });

        LinearLayout priceLayout = findViewById(R.id.priceLayout);
        priceLayout.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, Price.class));
        });

        LinearLayout alertLayout = findViewById(R.id.alertLayout);
        alertLayout.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, Goverment.class));
        });

        LinearLayout settingLayout= findViewById(R.id.settingLayout);
        settingLayout.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, SettingActivity.class));
        });


        LinearLayout sellLayout= findViewById(R.id.sellLayout);
        sellLayout.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, SellActivity.class));
        });
    }
}