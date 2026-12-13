package org.example.life_management_system.screen_time_tracker;

import java.time.LocalDate;

public class ScreenTimeRecord {
    private String username;
    private LocalDate date;
    private String category;
    private double hours;

    public ScreenTimeRecord() {
    }

    public ScreenTimeRecord(String username, LocalDate date, String category, double hours) {
        this.username = username;
        this.date = date;
        this.category = category;
        this.hours = hours;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getHours() {
        return hours;
    }

    public void setHours(double hours) {
        this.hours = hours;
    }
}