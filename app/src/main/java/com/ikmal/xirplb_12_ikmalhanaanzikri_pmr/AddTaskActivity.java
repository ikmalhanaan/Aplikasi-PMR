package com.ikmal.xirplb_12_ikmalhanaanzikri_pmr;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddTaskActivity extends AppCompatActivity {

    private EditText etNama, etKelas, etSakit, etObat, etTindakan;
    private Spinner spinnerStatus;
    private Button btnPublish, btnCancel;
    private String selectedStatus = ""; // Menyimpan status yang dipilih

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        // Inisialisasi view
        etNama = findViewById(R.id.etNama);
        etKelas = findViewById(R.id.etKelas);
        etSakit = findViewById(R.id.etSakit);
        etObat = findViewById(R.id.etObat);
        etTindakan = findViewById(R.id.etTindakan);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        btnPublish = findViewById(R.id.btnPublish);
        btnCancel = findViewById(R.id.btnCancel);

        // Set adapter untuk Spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.status_options,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(adapter);

        // Listener untuk Spinner
        spinnerStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedStatus = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedStatus = "";
            }
        });

        // Tombol Publish
        btnPublish.setOnClickListener(v -> simpanData());

        // Tombol Cancel
        btnCancel.setOnClickListener(v -> finish()); // Tutup activity tanpa menyimpan
    }

    private void simpanData() {
        // Ambil data dari form
        String nama = etNama.getText().toString().trim();
        String kelas = etKelas.getText().toString().trim();
        String sakit = etSakit.getText().toString().trim();
        String obat = etObat.getText().toString().trim();
        String tindakan = etTindakan.getText().toString().trim();

        // Validasi input
        if (nama.isEmpty() || kelas.isEmpty() || sakit.isEmpty() || obat.isEmpty()) {
            Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tentukan status berdasarkan Spinner
        String status;
        if (selectedStatus.equals("Pilih Status")) {
            if (tindakan.isEmpty()) {
                status = "Belum Ada Tindakan"; // Tidak ada tindakan dan tidak memilih status
            } else {
                status = "In-Progress"; // Ada tindakan tetapi tidak memilih status
            }
        } else if (!tindakan.isEmpty()) {
            Toast.makeText(this, "Pilih salah satu untuk tindakannya", Toast.LENGTH_SHORT).show();
            return;
        } else {
            status = selectedStatus; // Status dipilih dari Spinner
        }

        // Buat objek Task baru
        Task task = new Task(nama, kelas, sakit, obat, tindakan, status);

        // Simpan ke database
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        long taskId = dbHelper.tambahTask(task);

        if (taskId != -1) {
            // Kirim hasil kembali ke HomeActivity
            Intent resultIntent = new Intent();
            resultIntent.putExtra("nama", nama);
            resultIntent.putExtra("kelas", kelas);
            resultIntent.putExtra("sakit", sakit);
            resultIntent.putExtra("obat", obat);
            resultIntent.putExtra("tindakan", tindakan);
            resultIntent.putExtra("status", status);
            setResult(RESULT_OK, resultIntent);
            finish();
        } else {
            Toast.makeText(this, "Gagal menambahkan task", Toast.LENGTH_SHORT).show();
        }
    }
}