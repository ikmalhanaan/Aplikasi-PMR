package com.ikmal.xirplb_12_ikmalhanaanzikri_pmr;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class ProfileActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile); // Pastikan layout ini sesuai

        // Inisialisasi BottomNavigationView
        bottomNavigationView = findViewById(R.id.bottomNavigation);

        // Set listener untuk navigasi
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) {
                // Navigasi ke HomeActivity
                startActivity(new Intent(ProfileActivity.this, HomeActivity.class));
                return true;
            }
            if (item.getItemId() == R.id.nav_date) {
                // Navigasi ke DateActivity
                startActivity(new Intent(ProfileActivity.this, DateActivity.class));
                return true;
            }
            if (item.getItemId() == R.id.nav_profile) {
                // Tidak perlu apa-apa jika sudah di ProfileActivity
                return true;
            }
            return false;
        });
    }
}