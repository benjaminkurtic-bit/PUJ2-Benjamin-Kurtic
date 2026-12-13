package org.example.life_management_system.finance_app;

import org.bson.types.ObjectId;
import java.time.LocalDate;

public class FinanceRecord {
    private ObjectId id;
    private String username;
    private double amount;
    private String description;
    private String type;
    private String category;
    private LocalDate date;

    public FinanceRecord(String username, double amount, String description, String type, String category, LocalDate date) {
        this.username = username;
        this.amount = amount;
        this.description = description;
        this.type = type;
        this.category = category;
        this.date = date != null ? date : LocalDate.now();
    }

    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}