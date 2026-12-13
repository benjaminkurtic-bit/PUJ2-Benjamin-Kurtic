package org.example.life_management_system.login;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import org.example.life_management_system.database.MongoConnection;

public class LoginRepository {
    private final MongoCollection<Document> collection;

    public LoginRepository() {
        MongoDatabase db = MongoConnection.getDatabase();
        this.collection = db.getCollection("users");
    }

    public User findByUsername(String username) {
        Document doc = collection.find(Filters.eq("username", username)).first();

        if (doc != null) {
            User user = new User();
            user.setUsername(doc.getString("username"));
            user.setPassword(doc.getString("password"));
            user.setEmail(doc.getString("email"));
            user.setTheme(doc.getString("theme"));
            return user;
        }
        return null;
    }

    public User login(String username, String password) {
        Document doc = collection.find(Filters.and(
                Filters.eq("username", username),
                Filters.eq("password", password)
        )).first();

        if (doc != null) {
            User user = new User();
            user.setUsername(doc.getString("username"));
            user.setPassword(doc.getString("password"));
            user.setEmail(doc.getString("email"));
            user.setTheme(doc.getString("theme"));
            return user;
        }
        return null;
    }
}