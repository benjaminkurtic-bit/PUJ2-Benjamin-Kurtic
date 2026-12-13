package org.example.life_management_system.register;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.example.life_management_system.database.MongoConnection;
import org.example.life_management_system.login.User;

public class RegisterRepository {
    private final MongoCollection<Document> collection;

    public RegisterRepository() {
        MongoDatabase db = MongoConnection.getDatabase();
        this.collection = db.getCollection("users");
    }

    public boolean register(User user) {
        Document existing = collection.find(Filters.eq("username", user.getUsername())).first();
        if (existing != null) {
            return false;
        }
        Document doc = new Document("username", user.getUsername())
                .append("password", user.getPassword())
                .append("email", user.getEmail())
                .append("theme", user.getTheme());
        collection.insertOne(doc);
        return true;
    }
}