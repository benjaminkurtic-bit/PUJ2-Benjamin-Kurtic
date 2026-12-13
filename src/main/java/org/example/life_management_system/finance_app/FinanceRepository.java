package org.example.life_management_system.finance_app;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FinanceRepository {
    private final MongoCollection<Document> collection;

    public FinanceRepository() {
        MongoClient client = MongoClients.create("mongodb://localhost:27017");
        MongoDatabase db = client.getDatabase("finance_app_db");
        this.collection = db.getCollection("transactions");
    }

    public void insert(FinanceRecord record) {
        Document doc = new Document("username", record.getUsername())
                .append("amount", record.getAmount())
                .append("description", record.getDescription())
                .append("type", record.getType())
                .append("category", record.getCategory())
                .append("date", record.getDate().toString());
        collection.insertOne(doc);
    }

    public List<FinanceRecord> getAllByUsername(String username) {
        List<FinanceRecord> list = new ArrayList<>();
        for (Document doc : collection.find(new Document("username", username))) {
            ObjectId id = doc.getObjectId("_id");
            double amount = doc.getDouble("amount");
            String description = doc.getString("description");
            String type = doc.getString("type");
            String category = doc.getString("category");
            LocalDate date = LocalDate.parse(doc.getString("date"));

            FinanceRecord record = new FinanceRecord(username, amount, description, type, category, date);
            record.setId(id);
            list.add(record);
        }
        return list;
    }

    public void update(FinanceRecord record) {
        if (record.getId() != null) {
            collection.updateOne(
                    new Document("_id", record.getId()),
                    new Document("$set", new Document("amount", record.getAmount())
                            .append("description", record.getDescription())
                            .append("type", record.getType())
                            .append("category", record.getCategory())
                            .append("date", record.getDate().toString()))
            );
        }
    }

    public void delete(ObjectId id) {
        if (id != null) {
            collection.deleteOne(new Document("_id", id));
        }
    }
}