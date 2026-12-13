package org.example.life_management_system.screen_time_tracker;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.life_management_system.login.LoginView;
import org.example.life_management_system.login.User;
import org.example.life_management_system.main_menu.MainMenuView;
import java.time.LocalDate;

public class ScreenTimeTrackerView {
    private static final ScreenTimeRepository repository = new ScreenTimeRepository();

    public static void show(Stage stage) {
        User user = LoginView.getLoggedInUser();
        if (user == null) {
            LoginView.show(stage);
            return;
        }

        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        Label title = new Label("Screen Time Tracker");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isAfter(LocalDate.now()));
            }
        });

        ComboBox<String> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll("Društvene mreže", "Igrice", "Produktivni rad");
        categoryCombo.setValue("Društvene mreže");

        TextField hoursField = new TextField();
        hoursField.setPromptText("Sati (npr. 3.5)");

        Button addBtn = new Button("Dodaj unos");
        Label msgLbl = new Label();

        TableView<ScreenTimeRecord> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<ScreenTimeRecord, LocalDate> dateCol = new TableColumn<>("Datum");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<ScreenTimeRecord, String> catCol = new TableColumn<>("Kategorija");
        catCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        catCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<ScreenTimeRecord, Double> hoursCol = new TableColumn<>("Sati");
        hoursCol.setCellValueFactory(new PropertyValueFactory<>("hours"));
        hoursCol.setStyle("-fx-alignment: CENTER;");

        table.getColumns().add(dateCol);
        table.getColumns().add(catCol);
        table.getColumns().add(hoursCol);

        ObservableList<ScreenTimeRecord> data = FXCollections.observableArrayList(
                repository.getRecordsByUsername(user.getUsername())
        );
        table.setItems(data);

        addBtn.setOnAction(e -> {
            try {
                LocalDate date = datePicker.getValue();
                String category = categoryCombo.getValue();

                if (date == null || date.isAfter(LocalDate.now())) {
                    msgLbl.setStyle("-fx-text-fill: red;");
                    msgLbl.setText("Izaberite validan datum!");
                    return;
                }

                double hours = Double.parseDouble(hoursField.getText());
                if (hours < 0 || hours > 24) {
                    msgLbl.setStyle("-fx-text-fill: red;");
                    msgLbl.setText("Sati moraju biti između 0 i 24!");
                    return;
                }

                ScreenTimeRecord record = new ScreenTimeRecord(user.getUsername(), date, category, hours);
                repository.saveRecord(record);
                data.setAll(repository.getRecordsByUsername(user.getUsername()));
                hoursField.clear();
                msgLbl.setStyle("-fx-text-fill: green;");
                msgLbl.setText("Unos uspješno sačuvan!");
            } catch (NumberFormatException ex) {
                msgLbl.setStyle("-fx-text-fill: red;");
                msgLbl.setText("Unesite validan broj za sate!");
            }
        });

        Button statsBtn = new Button("Prikaži statistiku");
        statsBtn.setOnAction(e -> ScreenTimeStatisticsView.show(user.getUsername()));

        Button backBtn = new Button("Nazad na glavni meni");
        backBtn.setOnAction(e -> MainMenuView.show(stage));

        HBox inputRow = new HBox(10, datePicker, categoryCombo, hoursField, addBtn);
        inputRow.setAlignment(Pos.CENTER);

        HBox navRow = new HBox(10, statsBtn, backBtn);
        navRow.setAlignment(Pos.CENTER);

        root.getChildren().addAll(title, inputRow, msgLbl, table, navRow);

        stage.setScene(new Scene(root, 650, 500));
        stage.setTitle("Screen Time Tracker");
        stage.show();
    }
}