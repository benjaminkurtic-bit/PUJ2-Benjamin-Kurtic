package org.example.life_management_system.sleep_tracker;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PrinterJob;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.util.List;

public class SleepStatisticsView {
    private static final SleepRepository sleepRepository = new SleepRepository();

    public static void show(String username) {
        Stage statsStage = new Stage();
        statsStage.initModality(Modality.APPLICATION_MODAL);

        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        Label title = new Label("Statistika spavanja");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TableView<SleepRecord> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<SleepRecord, LocalDate> dateCol = new TableColumn<>("Datum");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<SleepRecord, Double> hoursCol = new TableColumn<>("Sati spavanja");
        hoursCol.setCellValueFactory(new PropertyValueFactory<>("hoursSlept"));
        hoursCol.setStyle("-fx-alignment: CENTER;");

        table.getColumns().add(dateCol);
        table.getColumns().add(hoursCol);

        List<SleepRecord> records = sleepRepository.getRecordsByUsername(username);
        ObservableList<SleepRecord> data = FXCollections.observableArrayList(records);
        table.setItems(data);

        int totalEntries = records.size();
        double totalHours = 0;
        for (SleepRecord r : records) {
            totalHours += r.getHoursSlept();
        }

        double averageHours = totalEntries > 0 ? totalHours / totalEntries : 0;

        Label avgLbl = new Label(String.format("Prosječno sati spavanja: %.2f", averageHours));
        avgLbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2e7d32;");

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

        root.getChildren().addAll(title, table, avgLbl, actionBox);

        statsStage.setScene(new Scene(root, 450, 480));
        statsStage.setTitle("Statistika spavanja");
        statsStage.show();
    }
}