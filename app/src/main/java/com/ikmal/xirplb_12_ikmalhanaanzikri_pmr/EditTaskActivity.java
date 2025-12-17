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
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class EditTaskActivity extends AppCompatActivity {

    private EditText etNama, etKelas, etSakit, etObat, etTindakan;
    private Spinner spinnerStatus;
    private Button btnSave, btnCancel;
    private Task task;
    private DatabaseHelper dbHelper;
    private String selectedStatus = ""; // Menyimpan status yang dipilih

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_task);

        // Inisialisasi view
        etNama = findViewById(R.id.etNama);
        etKelas = findViewById(R.id.etKelas);
        etSakit = findViewById(R.id.etSakit);
        etObat = findViewById(R.id.etObat);
        etTindakan = findViewById(R.id.etTindakan);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        dbHelper = new DatabaseHelper(this);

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

        // Ambil data task yang dikirim dari HomeActivity
        task = (Task) getIntent().getSerializableExtra("task");

        if (task != null) {
            // Tampilkan data task ke dalam form
            etNama.setText(task.getNama());
            etKelas.setText(task.getKelas());
            etSakit.setText(task.getSakit());
            etObat.setText(task.getObat());
            etTindakan.setText(task.getTindakan());

            // Set status Spinner berdasarkan data task
            if (task.getStatus().equals("Kembali ke Kelas")) {
                spinnerStatus.setSelection(1);
            } else if (task.getStatus().equals("Dipulangkan")) {
                spinnerStatus.setSelection(2);
            } else if (task.getStatus().equals("Rumah Sakit")) {
                spinnerStatus.setSelection(3);
            } else {
                spinnerStatus.setSelection(0); // Default: "Pilih Status"
            }
        }

        // Tombol Save
        btnSave.setOnClickListener(v -> saveTask());

        // Tombol Cancel
        btnCancel.setOnClickListener(v -> finish()); // Tutup activity tanpa menyimpan
    }

    private void saveTask() {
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

        // Update task dengan data baru
        task.setNama(nama);
        task.setKelas(kelas);
        task.setSakit(sakit);
        task.setObat(obat);
        task.setTindakan(tindakan);
        task.setStatus(status);

        // Simpan perubahan ke database
        boolean isUpdated = dbHelper.updateTask(task);

        if (isUpdated) {
            // Kirim hasil kembali ke HomeActivity
            Intent resultIntent = new Intent();
            resultIntent.putExtra("updatedTask", task);
            setResult(RESULT_OK, resultIntent);
            finish();
        } else {
            Toast.makeText(this, "Gagal memperbarui task", Toast.LENGTH_SHORT).show();
        }
    }
}