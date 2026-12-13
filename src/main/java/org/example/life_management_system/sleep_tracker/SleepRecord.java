package org.example.life_management_system.sleep_tracker;

import java.time.LocalDate;

public class SleepRecord {
    private String username;
    private LocalDate date;
    private double hoursSlept;

    public SleepRecord() {
    }

    public SleepRecord(String username, LocalDate date, double hoursSlept) {
        this.username = username;
        this.date = date;
        this.hoursSlept = hoursSlept;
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

    public double getHoursSlept() {
        return hoursSlept;
    }

    public void setHoursSlept(double hoursSlept) {
        this.hoursSlept = hoursSlept;
    }
}