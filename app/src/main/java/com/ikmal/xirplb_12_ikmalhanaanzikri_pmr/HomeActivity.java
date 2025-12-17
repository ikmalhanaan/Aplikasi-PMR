package com.ikmal.xirplb_12_ikmalhanaanzikri_pmr;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;
import android.widget.ToggleButton;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import android.util.Log;

public class HomeActivity extends AppCompatActivity {
    private static final int REQUEST_CODE_ADD_TASK = 1;
    public static final int REQUEST_CODE_UPDATE_TASK = 2;
    private static final String PREFS_NAME = "TaskPrefs";
    private static final String TASK_LIST_KEY = "taskList";
    private ToggleButton btnMyTasks, btnInProgress, btnComplete;
    private ImageButton btnAddTask;
    private BottomNavigationView bottomNavigationView;
    private RecyclerView recyclerView;
    private TaskAdapter taskAdapter;
    private List<Task> allTasks; // 🔹 Menyimpan semua task tanpa filter
    private List<Task> taskList; // 🔹 List yang ditampilkan di RecyclerView

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Inisialisasi View
        btnMyTasks = findViewById(R.id.btnMyTasks);
        btnInProgress = findViewById(R.id.btnInProgress);
        btnComplete = findViewById(R.id.btnComplete);
        btnAddTask = findViewById(R.id.btnAddTask);
        bottomNavigationView = findViewById(R.id.bottomNavigation);
        recyclerView = findViewById(R.id.recyclerViewTask);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Muat data dari database
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        allTasks = dbHelper.getAllTasks();
        taskList = new ArrayList<>(allTasks);

        taskAdapter = new TaskAdapter(this, taskList, this::deleteTask);
        recyclerView.setAdapter(taskAdapter);

        btnMyTasks.setOnClickListener(toggleButtonClickListener);
        btnInProgress.setOnClickListener(toggleButtonClickListener);
        btnComplete.setOnClickListener(toggleButtonClickListener);

        btnAddTask.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, AddTaskActivity.class);
            startActivityForResult(intent, REQUEST_CODE_ADD_TASK);
        });

        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) return true;
            if (item.getItemId() == R.id.nav_date) {
                startActivity(new Intent(HomeActivity.this, DateActivity.class));
                return true;
            }
            if (item.getItemId() == R.id.nav_profile) {
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class));
                return true;
            }
            return false;
        });

        updateTaskList(R.id.btnMyTasks);
    }

    private final View.OnClickListener toggleButtonClickListener = v -> {
        resetToggleButtons();
        ToggleButton clickedButton = (ToggleButton) v;
        clickedButton.setChecked(true);
        clickedButton.setTextColor(Color.WHITE);
        updateTaskList(clickedButton.getId());
    };

    private void resetToggleButtons() {
        btnMyTasks.setChecked(false);
        btnMyTasks.setTextColor(Color.BLACK);
        btnInProgress.setChecked(false);
        btnInProgress.setTextColor(Color.BLACK);
        btnComplete.setChecked(false);
        btnComplete.setTextColor(Color.BLACK);
    }

    private void updateTaskList(int categoryId) {
        List<Task> filteredTasks = new ArrayList<>();

        // Filter berdasarkan kategori
        if (categoryId == R.id.btnComplete) {
            for (Task task : allTasks) {
                if (task.getStatus().equals("Kembali ke Kelas") ||
                        task.getStatus().equals("Dipulangkan") ||
                        task.getStatus().equals("Rumah Sakit")) {
                    filteredTasks.add(task);
                }
            }
        } else if (categoryId == R.id.btnInProgress) {
            for (Task task : allTasks) {
                if (task.getStatus().equals("In-Progress")) {
                    filteredTasks.add(task);
                }
            }
        } else {
            for (Task task : allTasks) {
                if (!task.getStatus().equals("Kembali ke Kelas") &&
                        !task.getStatus().equals("Dipulangkan") &&
                        !task.getStatus().equals("Rumah Sakit") &&
                        !task.getStatus().equals("In-Progress")) {
                    filteredTasks.add(task);
                }
            }
        }

        // Update adapter dengan data yang sudah difilter
        taskAdapter.updateTaskList(filteredTasks);

        // Memberitahu adapter bahwa data telah berubah
        taskAdapter.notifyDataSetChanged();
    }

    private void saveTaskList() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();
        String json = gson.toJson(allTasks);
        editor.putString(TASK_LIST_KEY, json);
        editor.apply(); // Apply changes to SharedPreferences
    }

    private List<Task> loadTaskList() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Gson gson = new Gson();
        String json = prefs.getString(TASK_LIST_KEY, null);
        Type type = new TypeToken<List<Task>>() {
        }.getType();
        return gson.fromJson(json, type);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // Untuk menambahkan task baru
        if (requestCode == REQUEST_CODE_ADD_TASK && resultCode == RESULT_OK) {
            if (data != null) {
                String nama = data.getStringExtra("nama");
                String kelas = data.getStringExtra("kelas");
                String sakit = data.getStringExtra("sakit");
                String obat = data.getStringExtra("obat");
                String tindakan = data.getStringExtra("tindakan");
                String status = data.getStringExtra("status");

                // Buat objek Task baru
                Task newTask = new Task(nama, kelas, sakit, obat, tindakan, status);

                // Simpan ke database dan ambil ID yang dihasilkan
                DatabaseHelper dbHelper = new DatabaseHelper(this);
                long taskId = dbHelper.tambahTask(newTask);

                if (taskId != -1) {
                    // Set ID ke task
                    newTask.setId((int) taskId);

                    // Tambahkan ke daftar semua task
                    allTasks.add(newTask);

                    // Perbarui tampilan RecyclerView untuk kategori "My Tasks"
                    updateTaskList(R.id.btnMyTasks);
                } else {
                    Toast.makeText(this, "Gagal menambahkan task", Toast.LENGTH_SHORT).show();
                }
            }
        }

        // Untuk memperbarui task yang sudah ada
        else if (requestCode == REQUEST_CODE_UPDATE_TASK && resultCode == RESULT_OK) {
            if (data != null) {
                Task updatedTask = (Task) data.getSerializableExtra("updatedTask");

                if (updatedTask == null) {
                    Log.e("HomeActivity", "Updated task is null.");
                    return;
                }

                // Update task di daftar semua task
                for (int i = 0; i < allTasks.size(); i++) {
                    if (allTasks.get(i).getId() == updatedTask.getId()) {
                        allTasks.set(i, updatedTask); // Update task
                        break;
                    }
                }

                // Simpan perubahan ke database
                DatabaseHelper dbHelper = new DatabaseHelper(this);
                boolean isUpdated = dbHelper.updateTask(updatedTask);

                if (isUpdated) {
                    // Perbarui tampilan RecyclerView berdasarkan status yang baru
                    if (updatedTask.getStatus().equals("Complete")) {
                        updateTaskList(R.id.btnComplete);
                    } else if (updatedTask.getStatus().equals("In-Progress")) {
                        updateTaskList(R.id.btnInProgress);
                    } else {
                        updateTaskList(R.id.btnMyTasks);
                    }
                } else {
                    Toast.makeText(this, "Gagal memperbarui task", Toast.LENGTH_SHORT).show();
                }
            } else {
                Log.e("HomeActivity", "No data received in onActivityResult.");
            }
        }
    }
    private void deleteTask(Task task) {
        allTasks.remove(task);
        saveTaskList();
        updateTaskList(R.id.btnMyTasks);
    }
}
