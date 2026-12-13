package org.example.life_management_system.meal_tracker;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.example.life_management_system.database.MongoConnection;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MealRepository {
    private final MongoCollection<Document> collection;

    public MealRepository() {
        MongoDatabase db = MongoConnection.getDatabase();
        this.collection = db.getCollection("meals");
    }

    public void saveMeal(MealRecord meal) {
        Document doc = new Document("username", meal.getUsername())
                .append("date", meal.getDate().toString())
                .append("mealType", meal.getMealType())
                .append("foodItem", meal.getFoodItem())
                .append("calories", meal.getCalories());
        collection.insertOne(doc);
    }

    public List<MealRecord> getMealsByUsername(String username) {
        List<MealRecord> list = new ArrayList<>();
        for (Document doc : collection.find(Filters.eq("username", username))) {
            String uname = doc.getString("username");
            LocalDate date = LocalDate.parse(doc.getString("date"));
            String mealType = doc.getString("mealType");
            String foodItem = doc.getString("foodItem");
            double calories = doc.getDouble("calories");
            list.add(new MealRecord(uname, date, mealType, foodItem, calories));
        }
        return list;
    }
}