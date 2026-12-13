package org.example.life_management_system.screen_time_tracker;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.example.life_management_system.database.MongoConnection;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ScreenTimeRepository {
    private final MongoCollection<Document> collection;

    public ScreenTimeRepository() {
        MongoDatabase db = MongoConnection.getDatabase();
        this.collection = db.getCollection("screen_time");
    }

    public void saveRecord(ScreenTimeRecord record) {
        Document doc = new Document("username", record.getUsername())
                .append("date", record.getDate().toString())
                .append("category", record.getCategory())
                .append("hours", record.getHours());
        collection.insertOne(doc);
    }

    public List<ScreenTimeRecord> getRecordsByUsername(String username) {
        List<ScreenTimeRecord> list = new ArrayList<>();
        for (Document doc : collection.find(Filters.eq("username", username))) {
            String uname = doc.getString("username");
            LocalDate date = LocalDate.parse(doc.getString("date"));
            String category = doc.getString("category");
            double hours = doc.getDouble("hours");
            list.add(new ScreenTimeRecord(uname, date, category, hours));
        }
        return list;
    }
}