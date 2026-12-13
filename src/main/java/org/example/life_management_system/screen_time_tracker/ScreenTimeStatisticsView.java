package org.example.life_management_system.screen_time_tracker;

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
import java.util.Set;
import java.util.stream.Collectors;

public class ScreenTimeStatisticsView {
    private static final ScreenTimeRepository repository = new ScreenTimeRepository();

    public static class CategorySummary {
        private String category;
        private double totalHours;
        private double avgHoursPerDay;

        public CategorySummary(String category, double totalHours, double avgHoursPerDay) {
            this.category = category;
            this.totalHours = totalHours;
            this.avgHoursPerDay = avgHoursPerDay;
        }

        public String getCategory() {
            return category;
        }

        public double getTotalHours() {
            return totalHours;
        }

        public double getAvgHoursPerDay() {
            return avgHoursPerDay;
        }
    }

    public static void show(String username) {
        Stage statsStage = new Stage();
        statsStage.initModality(Modality.APPLICATION_MODAL);

        VBox root = new VBox(12);
        root.setAlignment(Pos.TOP_LEFT);
        root.setPadding(new Insets(20, 20, 20, 30));

        Label title = new Label("Screen Time Statistika");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        HBox titleBox = new HBox(title);
        titleBox.setAlignment(Pos.CENTER);

        List<ScreenTimeRecord> records = repository.getRecordsByUsername(username);

        Set<LocalDate> totalDays = records.stream()
                .map(ScreenTimeRecord::getDate)
                .collect(Collectors.toSet());
        int daysCount = Math.max(1, totalDays.size());

        Map<String, Double> hoursByCategory = records.stream()
                .collect(Collectors.groupingBy(
                        ScreenTimeRecord::getCategory,
                        Collectors.summingDouble(ScreenTimeRecord::getHours)
                ));

        TableView<CategorySummary> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<CategorySummary, String> catCol = new TableColumn<>("Kategorija");
        catCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        catCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<CategorySummary, Double> totalCol = new TableColumn<>("Ukupno sati");
        totalCol.setCellValueFactory(new PropertyValueFactory<>("totalHours"));
        totalCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<CategorySummary, Double> avgCol = new TableColumn<>("Prosjek (h/dan)");
        avgCol.setCellValueFactory(new PropertyValueFactory<>("avgHoursPerDay"));
        avgCol.setStyle("-fx-alignment: CENTER;");

        table.getColumns().add(catCol);
        table.getColumns().add(totalCol);
        table.getColumns().add(avgCol);

        ObservableList<CategorySummary> data = FXCollections.observableArrayList();
        for (Map.Entry<String, Double> entry : hoursByCategory.entrySet()) {
            String cat = entry.getKey();
            double total = entry.getValue();
            double avg = total / daysCount;
            data.add(new CategorySummary(cat, Math.round(total * 10.0) / 10.0, Math.round(avg * 10.0) / 10.0));
        }
        table.setItems(data);

        double grandTotal = records.stream().mapToDouble(ScreenTimeRecord::getHours).sum();
        double grandAvg = grandTotal / daysCount;

        Label totalLbl = new Label(String.format("Ukupno sati pred ekranom: %.1f h", grandTotal));
        totalLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: black;");

        Label avgLbl = new Label(String.format("Prosjek: %.1f h/dan", grandAvg));
        avgLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: black;");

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

        root.getChildren().addAll(titleBox, table, totalLbl, avgLbl, btnBox);

        statsStage.setScene(new Scene(root, 520, 480));
        statsStage.setTitle("Screen Time Statistika");
        statsStage.show();
    }
}