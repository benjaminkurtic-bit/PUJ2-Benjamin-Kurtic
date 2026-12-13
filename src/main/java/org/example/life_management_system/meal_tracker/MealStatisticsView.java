package org.example.life_management_system.meal_tracker;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MealStatisticsView {
    private static final MealRepository mealRepository = new MealRepository();

    public static class DailySummary {
        private LocalDate date;
        private double totalCalories;

        public DailySummary(LocalDate date, double totalCalories) {
            this.date = date;
            this.totalCalories = totalCalories;
        }

        public LocalDate getDate() {
            return date;
        }

        public double getTotalCalories() {
            return totalCalories;
        }
    }

    public static void show(String username) {
        Stage statsStage = new Stage();
        statsStage.initModality(Modality.APPLICATION_MODAL);

        VBox root = new VBox(12);
        root.setAlignment(Pos.TOP_LEFT);
        root.setPadding(new Insets(20, 20, 20, 30));

        Label title = new Label("Statistika kalorija");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        HBox titleBox = new HBox(title);
        titleBox.setAlignment(Pos.CENTER);

        List<MealRecord> meals = mealRepository.getMealsByUsername(username);

        Map<LocalDate, Double> caloriesByDate = meals.stream()
                .collect(Collectors.groupingBy(
                        MealRecord::getDate,
                        Collectors.summingDouble(MealRecord::getCalories)
                ));

        TableView<DailySummary> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<DailySummary, LocalDate> dateCol = new TableColumn<>("Datum");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));

        TableColumn<DailySummary, Double> calCol = new TableColumn<>("Ukupno kalorija (kcal)");
        calCol.setCellValueFactory(new PropertyValueFactory<>("totalCalories"));

        table.getColumns().add(dateCol);
        table.getColumns().add(calCol);

        ObservableList<DailySummary> data = FXCollections.observableArrayList();
        for (Map.Entry<LocalDate, Double> entry : caloriesByDate.entrySet()) {
            data.add(new DailySummary(entry.getKey(), entry.getValue()));
        }
        table.setItems(data);

        double totalCaloriesAll = meals.stream().mapToDouble(MealRecord::getCalories).sum();
        Label totalLbl = new Label(String.format("Ukupno unesenih kalorija: %.1f kcal", totalCaloriesAll));
        totalLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #2e7d32;");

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

        root.getChildren().addAll(titleBox, table, totalLbl, btnBox);

        statsStage.setScene(new Scene(root, 480, 480));
        statsStage.setTitle("Statistika ishrane");
        statsStage.show();
    }
}