package org.example.life_management_system.meal_tracker;

import java.time.LocalDate;

public class MealRecord {
    private String username;
    private LocalDate date;
    private String mealType;
    private String foodItem;
    private double calories;

    public MealRecord() {
    }

    public MealRecord(String username, LocalDate date, String mealType, String foodItem, double calories) {
        this.username = username;
        this.date = date;
        this.mealType = mealType;
        this.foodItem = foodItem;
        this.calories = calories;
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

    public String getMealType() {
        return mealType;
    }

    public void setMealType(String mealType) {
        this.mealType = mealType;
    }

    public String getFoodItem() {
        return foodItem;
    }

    public void setFoodItem(String foodItem) {
        this.foodItem = foodItem;
    }

    public double getCalories() {
        return calories;
    }

    public void setCalories(double calories) {
        this.calories = calories;
    }
}