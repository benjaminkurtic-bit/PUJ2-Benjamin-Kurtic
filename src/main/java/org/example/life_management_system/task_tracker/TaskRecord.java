package org.example.life_management_system.task_tracker;

import java.time.LocalDate;

public class TaskRecord {
    private String username;
    private LocalDate date;
    private String description;
    private boolean completed;

    public TaskRecord() {
    }

    public TaskRecord(String username, LocalDate date, String description, boolean completed) {
        this.username = username;
        this.date = date;
        this.description = description;
        this.completed = completed;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}