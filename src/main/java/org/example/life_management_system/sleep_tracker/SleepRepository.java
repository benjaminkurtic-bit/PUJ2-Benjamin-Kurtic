package org.example.life_management_system.sleep_tracker;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.example.life_management_system.database.MongoConnection;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SleepRepository {
    private final MongoCollection<Document> collection;

    public SleepRepository() {
        MongoDatabase db = MongoConnection.getDatabase();
        this.collection = db.getCollection("sleep_records");
    }

    public void saveRecord(SleepRecord record) {
        Document doc = new Document("username", record.getUsername())
                .append("date", record.getDate().toString())
                .append("hoursSlept", record.getHoursSlept());
        collection.insertOne(doc);
    }

    public List<SleepRecord> getRecordsByUsername(String username) {
        List<SleepRecord> list = new ArrayList<>();
        for (Document doc : collection.find(Filters.eq("username", username))) {
            String uname = doc.getString("username");
            LocalDate date = LocalDate.parse(doc.getString("date"));
            double hours = doc.getDouble("hoursSlept");
            list.add(new SleepRecord(uname, date, hours));
        }
        return list;
    }
}