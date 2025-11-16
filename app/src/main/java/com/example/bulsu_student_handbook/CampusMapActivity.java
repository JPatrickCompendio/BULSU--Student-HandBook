package com.example.bulsu_student_handbook;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

public class CampusMapActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_campus_map);
        setupBottomNavigation();
    }

    private void setupBottomNavigation() {
        View navHome = findViewById(R.id.navHome);
        View navBookmark = findViewById(R.id.navBookmark);
        View navMap = findViewById(R.id.navMap);
        View navSettings = findViewById(R.id.navSettings);

        navHome.setOnClickListener(v -> {
            startActivity(new Intent(this, HomePage.class));
            finish();
        });

        navBookmark.setOnClickListener(v -> {
            startActivity(new Intent(this, BookmarkActivity.class));
            finish();
        });

        navMap.setOnClickListener(v -> {
            // Already on CampusMapActivity
        });

        navSettings.setOnClickListener(v -> {
            startActivity(new Intent(this, SettingsActivity.class));
            finish();
        });
    }
}

