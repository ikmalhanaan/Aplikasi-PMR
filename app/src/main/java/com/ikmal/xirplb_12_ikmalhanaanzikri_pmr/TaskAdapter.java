package com.ikmal.xirplb_12_ikmalhanaanzikri_pmr;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.snackbar.Snackbar;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private Context context;
    private List<Task> taskList;
    private OnTaskDeletedListener onTaskDeletedListener;
    private DatabaseHelper dbHelper;

    // Interface untuk callback ketika task dihapus
    public interface OnTaskDeletedListener {
        void onTaskDeleted(Task task);
    }

    // Constructor
    public TaskAdapter(Context context, List<Task> taskList, OnTaskDeletedListener onTaskDeletedListener) {
        this.context = context;
        this.taskList = taskList;
        this.onTaskDeletedListener = onTaskDeletedListener;
        this.dbHelper = new DatabaseHelper(context);
    }

    // Method untuk memperbarui daftar task
    public void updateTaskList(List<Task> newTaskList) {
        this.taskList.clear();
        this.taskList.addAll(newTaskList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate layout item_task.xml
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        // Ambil task berdasarkan posisi
        Task task = taskList.get(position);

        // Set data task ke view
        holder.tvNama.setText(task.getNama());
        holder.tvKelas.setText(task.getKelas());
        holder.tvSakit.setText(task.getSakit());
        holder.tvObat.setText(task.getObat());
        holder.tvTindakan.setText(task.getTindakan());
        holder.tvStatus.setText(task.getStatus());

        // Sembunyikan tombol "Ubah Status" jika status sudah "Complete"
        if (task.getStatus().equalsIgnoreCase("Complete")) {
            holder.btnUbahStatus.setVisibility(View.GONE);
        } else {
            holder.btnUbahStatus.setVisibility(View.VISIBLE);
        }

        // Tombol Ubah Status
        holder.btnUbahStatus.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditTaskActivity.class);
            intent.putExtra("task", task); // Kirim task yang akan diedit
            ((Activity) context).startActivityForResult(intent, HomeActivity.REQUEST_CODE_UPDATE_TASK);
        });

        // Tombol Hapus dengan Konfirmasi
        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Konfirmasi Hapus")
                    .setMessage("Apakah kamu yakin ingin menghapus tugas ini?")
                    .setPositiveButton("Ya", (dialog, which) -> {
                        // Hapus dari database
                        dbHelper.deleteTask(task.getId());

                        // Hapus dari RecyclerView
                        taskList.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, taskList.size());

                        // Tampilkan Snackbar
                        Snackbar.make(holder.itemView, "Tugas dihapus", Snackbar.LENGTH_LONG).show();

                        // Callback ke activity jika diperlukan
                        if (onTaskDeletedListener != null) {
                            onTaskDeletedListener.onTaskDeleted(task);
                        }
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        });

        // Klik pada item untuk membuka EditTaskActivity
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditTaskActivity.class);
            intent.putExtra("task", task); // Kirim task yang akan diedit
            ((Activity) context).startActivityForResult(intent, HomeActivity.REQUEST_CODE_UPDATE_TASK);
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    // ViewHolder class
    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvNama, tvKelas, tvSakit, tvObat, tvTindakan, tvStatus;
        Button btnUbahStatus, btnDelete;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNama = itemView.findViewById(R.id.tvNama);
            tvKelas = itemView.findViewById(R.id.tvKelas);
            tvSakit = itemView.findViewById(R.id.tvSakit);
            tvObat = itemView.findViewById(R.id.tvObat);
            tvTindakan = itemView.findViewById(R.id.tvTindakan);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnUbahStatus = itemView.findViewById(R.id.btnUbahStatus);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}