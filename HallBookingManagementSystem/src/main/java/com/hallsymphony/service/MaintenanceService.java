package com.hallsymphony.service;

import com.hallsymphony.model.issue.MaintenanceTask;
import com.hallsymphony.util.*;

import java.util.*;

public class MaintenanceService {

    private final String maintenanceFile;

    public MaintenanceService(String maintenanceFile) {
        this.maintenanceFile = maintenanceFile;
    }

    public List<MaintenanceTask> getAllTasks() {
        List<MaintenanceTask> tasks = new ArrayList<>();
        for (String line : FileHandler.readFromFile(maintenanceFile)) {
            MaintenanceTask t = MaintenanceTask.fromFileString(line);
            if (t != null) tasks.add(t);
        }
        return tasks;
    }

    public List<MaintenanceTask> getTasksByHall(String hallId) {
        List<MaintenanceTask> result = new ArrayList<>();
        for (MaintenanceTask t : getAllTasks())
            if (t.getHallId().equals(hallId)) result.add(t);
        return result;
    }

    public boolean addTask(String hallId, String schedulerId, String start, String end, String remarks) {
        if (!ValidationUtil.validateDateRange(start, end)) return false;
        String id = IdGenerator.generateMaintenanceId(maintenanceFile);
        MaintenanceTask task = new MaintenanceTask(id, hallId, schedulerId, start, end, remarks, "Active");
        FileHandler.appendRecord(maintenanceFile, task.toFileString());
        return true;
    }

    public boolean updateTask(String taskId, String start, String end, String remarks) {
        List<MaintenanceTask> tasks = getAllTasks();
        for (MaintenanceTask t : tasks) {
            if (t.getTaskId().equals(taskId)) {
                t.setStartDateTime(start);
                t.setEndDateTime(end);
                t.setRemarks(remarks);
                saveAll(tasks);
                return true;
            }
        }
        return false;
    }

    public boolean cancelTask(String taskId) {
        List<MaintenanceTask> tasks = getAllTasks();
        for (MaintenanceTask t : tasks) {
            if (t.getTaskId().equals(taskId)) {
                t.setStatus("Cancelled");
                saveAll(tasks);
                return true;
            }
        }
        return false;
    }

    private void saveAll(List<MaintenanceTask> tasks) {
        List<String> lines = new ArrayList<>();
        for (MaintenanceTask t : tasks) lines.add(t.toFileString());
        FileHandler.writeToFile(maintenanceFile, lines);
    }
}
