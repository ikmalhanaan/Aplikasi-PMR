package com.ikmal.xirplb_12_ikmalhanaanzikri_pmr;

import java.util.ArrayList;
import java.util.List;

public class TaskManager {
    private List<Task> taskList;

    public TaskManager() {
        taskList = new ArrayList<>();
    }

    public void addTask(Task task) {
        taskList.add(task);
    }

    public void updateTaskStatus(String nama, String newStatus) {
        for (Task task : taskList) {
            if (task.getNama().equals(nama)) {
                task.setStatus(newStatus);
                break;
            }
        }
    }

    public List<Task> getTasksByStatus(String status) {
        List<Task> filteredTasks = new ArrayList<>();
        for (Task task : taskList) {
            if (task.getStatus().equals(status)) {
                filteredTasks.add(task);
            }
        }
        return filteredTasks;
    }

    public List<Task> getAllTasks() {
        return taskList;
    }
}
