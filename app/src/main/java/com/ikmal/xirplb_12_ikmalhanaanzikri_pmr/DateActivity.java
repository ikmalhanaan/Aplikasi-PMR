package com.ikmal.xirplb_12_ikmalhanaanzikri_pmr;

import android.content.Intent;
import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.TextView;
import android.widget.TimePicker;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class DateActivity extends AppCompatActivity {

    private CalendarView calendarView;
    private TimePicker timePicker;
    private TextView textView;
    private Calendar selectedDateTime;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_date);

        // Inisialisasi view
        calendarView = findViewById(R.id.calendarView);
        timePicker = findViewById(R.id.timePicker);
        textView = findViewById(R.id.textView);
        bottomNavigationView = findViewById(R.id.bottomNavigation);

        // Inisialisasi Calendar untuk menyimpan tanggal dan waktu yang dipilih
        selectedDateTime = Calendar.getInstance();

        // Listener untuk CalendarView
        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            selectedDateTime.set(year, month, dayOfMonth);
            updateSelectedDateTime();
        });

        // Listener untuk TimePicker
        timePicker.setOnTimeChangedListener((view, hourOfDay, minute) -> {
            selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
            selectedDateTime.set(Calendar.MINUTE, minute);
            updateSelectedDateTime();
        });

        // Set waktu awal ke waktu saat ini
        timePicker.setHour(selectedDateTime.get(Calendar.HOUR_OF_DAY));
        timePicker.setMinute(selectedDateTime.get(Calendar.MINUTE));
        updateSelectedDateTime();

        // Listener untuk BottomNavigationView
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) {
                startActivity(new Intent(DateActivity.this, HomeActivity.class));
                return true;
            }
            if (item.getItemId() == R.id.nav_date) {
                // Jika sudah di halaman Date, tidak perlu apa-apa
                return true;
            }
            if (item.getItemId() == R.id.nav_profile) {
                startActivity(new Intent(DateActivity.this, ProfileActivity.class));
                return true;
            }
            return false;
        });
    }

    private void updateSelectedDateTime() {
        // Format tanggal dan waktu
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale.getDefault());
        String formattedDateTime = dateFormat.format(selectedDateTime.getTime());

        // Update TextView
        textView.setText("Tanggal dan Waktu yang dipilih: " + formattedDateTime);
    }
}