package org.example.life_management_system.task_tracker;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import org.bson.Document;
import org.example.life_management_system.database.MongoConnection;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TaskRepository {
    private final MongoCollection<Document> collection;

    public TaskRepository() {
        MongoDatabase db = MongoConnection.getDatabase();
        this.collection = db.getCollection("tasks");
    }

    public void saveTask(TaskRecord task) {
        Document doc = new Document("username", task.getUsername())
                .append("date", task.getDate().toString())
                .append("description", task.getDescription())
                .append("completed", task.isCompleted());
        collection.insertOne(doc);
    }

    public List<TaskRecord> getTasksByUsername(String username) {
        List<TaskRecord> list = new ArrayList<>();
        for (Document doc : collection.find(Filters.eq("username", username))) {
            String uname = doc.getString("username");
            LocalDate date = LocalDate.parse(doc.getString("date"));
            String desc = doc.getString("description");
            Boolean completedObj = doc.getBoolean("completed");
            boolean completed = completedObj != null && completedObj;
            list.add(new TaskRecord(uname, date, desc, completed));
        }
        return list;
    }

    public void updateTaskStatus(String username, String description, LocalDate date, boolean completed) {
        collection.updateOne(
                Filters.and(
                        Filters.eq("username", username),
                        Filters.eq("description", description),
                        Filters.eq("date", date.toString())
                ),
                Updates.set("completed", completed)
        );
    }
}