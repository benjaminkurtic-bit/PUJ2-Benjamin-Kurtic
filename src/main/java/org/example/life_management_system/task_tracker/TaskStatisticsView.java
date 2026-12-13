package org.example.life_management_system.task_tracker;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;
import java.util.stream.Collectors;

public class TaskStatisticsView {
    private static final TaskRepository taskRepository = new TaskRepository();

    public static void show(String username) {
        Stage statsStage = new Stage();
        statsStage.initModality(Modality.APPLICATION_MODAL);

        VBox root = new VBox(12);
        root.setAlignment(Pos.TOP_LEFT);
        root.setPadding(new Insets(20, 20, 20, 30));

        Label title = new Label("Statistika zadataka");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        HBox titleBox = new HBox(title);
        titleBox.setAlignment(Pos.CENTER);

        List<TaskRecord> tasks = taskRepository.getTasksByUsername(username);

        int totalTasks = tasks.size();
        long completedCount = tasks.stream().filter(TaskRecord::isCompleted).count();
        long uncompletedCount = totalTasks - completedCount;

        Label totalLbl = new Label("Ukupan broj zadataka: " + totalTasks);
        Label completedLbl = new Label("Završeni zadaci: " + completedCount);
        completedLbl.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
        Label uncompletedLbl = new Label("Nezavršeni zadaci: " + uncompletedCount);
        uncompletedLbl.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");

        Separator separator = new Separator();

        List<String> completedDescs = tasks.stream()
                .filter(TaskRecord::isCompleted)
                .map(TaskRecord::getDescription)
                .collect(Collectors.toList());

        List<String> uncompletedDescs = tasks.stream()
                .filter(t -> !t.isCompleted())
                .map(TaskRecord::getDescription)
                .collect(Collectors.toList());

        String compText = completedDescs.isEmpty() ? "Nema završenih zadataka." : "Uspješno ste završili: " + String.join(", ", completedDescs);
        String uncompText = uncompletedDescs.isEmpty() ? "Nema nezavršenih zadataka." : "Niste završili: " + String.join(", ", uncompletedDescs);

        Label compDetailsLbl = new Label(compText);
        compDetailsLbl.setWrapText(true);
        compDetailsLbl.setStyle("-fx-text-fill: green;");

        Label uncompDetailsLbl = new Label(uncompText);
        uncompDetailsLbl.setWrapText(true);
        uncompDetailsLbl.setStyle("-fx-text-fill: red;");

        Button exportPdfBtn = new Button("Export u PDF");
        exportPdfBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-background-radius: 5; -fx-cursor: hand;");
        exportPdfBtn.setOnAction(e -> {
            PrinterJob job = PrinterJob.createPrinterJob();
            if (job != null) {
                boolean proceed = job.showPrintDialog(statsStage);
                if (proceed) {
                    boolean success = job.printPage(root);
                    if (success) {
                        job.endJob();
                    }
                }
            }
        });

        Button closeBtn = new Button("Zatvori");
        closeBtn.setOnAction(e -> statsStage.close());

        HBox actionBox = new HBox(10, exportPdfBtn, closeBtn);
        actionBox.setAlignment(Pos.CENTER);

        VBox btnBox = new VBox(actionBox);
        btnBox.setAlignment(Pos.CENTER);
        VBox.setMargin(btnBox, new Insets(10, 0, 0, 0));

        root.getChildren().addAll(titleBox, totalLbl, completedLbl, uncompletedLbl, separator, compDetailsLbl, uncompDetailsLbl, btnBox);

        statsStage.setScene(new Scene(root, 480, 520));
        statsStage.setTitle("Statistika zadataka");
        statsStage.show();
    }
}