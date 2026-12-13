package org.example.life_management_system.account;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.example.life_management_system.database.MongoConnection;

public class AccountRepository {
    private final MongoCollection<Document> collection;

    public AccountRepository() {
        MongoDatabase db = MongoConnection.getDatabase();
        this.collection = db.getCollection("users");
    }

    public void updatePersonalData(String oldUsername, String newUsername, String email, String password) {
        collection.updateOne(
                Filters.eq("username", oldUsername),
                Updates.combine(
                        Updates.set("username", newUsername),
                        Updates.set("email", email),
                        Updates.set("password", password)
                )
        );
    }

    public void deleteUser(String username) {
        collection.deleteOne(Filters.eq("username", username));
    }
}