package org.example.life_management_system.meal_tracker;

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

public class MealTrackerView {
    private static final MealRepository mealRepository = new MealRepository();

    public static void show(Stage stage) {
        User user = LoginView.getLoggedInUser();
        if (user == null) {
            LoginView.show(stage);
            return;
        }

        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        Label title = new Label("Meal Tracker");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isAfter(LocalDate.now()));
            }
        });

        ComboBox<String> mealTypeCombo = new ComboBox<>();
        mealTypeCombo.getItems().addAll("Doručak", "Ručak", "Večera", "Užina");
        mealTypeCombo.setValue("Doručak");

        TextField foodField = new TextField();
        foodField.setPromptText("Naziv jela / opisa");

        TextField calField = new TextField();
        calField.setPromptText("Kalorije (npr. 500)");

        Button addBtn = new Button("Dodaj obrok");
        Label msgLbl = new Label();

        TableView<MealRecord> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<MealRecord, LocalDate> dateCol = new TableColumn<>("Datum");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<MealRecord, String> typeCol = new TableColumn<>("Vrsta obroka");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("mealType"));
        typeCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<MealRecord, String> foodCol = new TableColumn<>("Naziv jela");
        foodCol.setCellValueFactory(new PropertyValueFactory<>("foodItem"));
        foodCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<MealRecord, Double> calCol = new TableColumn<>("Kalorije");
        calCol.setCellValueFactory(new PropertyValueFactory<>("calories"));
        calCol.setStyle("-fx-alignment: CENTER;");

        table.getColumns().add(dateCol);
        table.getColumns().add(typeCol);
        table.getColumns().add(foodCol);
        table.getColumns().add(calCol);

        ObservableList<MealRecord> data = FXCollections.observableArrayList(
                mealRepository.getMealsByUsername(user.getUsername())
        );
        table.setItems(data);

        addBtn.setOnAction(e -> {
            try {
                LocalDate date = datePicker.getValue();
                String mealType = mealTypeCombo.getValue();
                String foodItem = foodField.getText().trim();

                if (date == null || date.isAfter(LocalDate.now())) {
                    msgLbl.setStyle("-fx-text-fill: red;");
                    msgLbl.setText("Izaberite validan datum!");
                    return;
                }
                if (foodItem.isEmpty()) {
                    msgLbl.setStyle("-fx-text-fill: red;");
                    msgLbl.setText("Unesite naziv jela!");
                    return;
                }
                double calories = Double.parseDouble(calField.getText());
                if (calories < 0) {
                    msgLbl.setStyle("-fx-text-fill: red;");
                    msgLbl.setText("Kalorije ne mogu biti negativne!");
                    return;
                }

                MealRecord meal = new MealRecord(user.getUsername(), date, mealType, foodItem, calories);
                mealRepository.saveMeal(meal);
                data.setAll(mealRepository.getMealsByUsername(user.getUsername()));
                foodField.clear();
                calField.clear();
                msgLbl.setStyle("-fx-text-fill: green;");
                msgLbl.setText("Obrok uspješno sačuvan!");
            } catch (NumberFormatException ex) {
                msgLbl.setStyle("-fx-text-fill: red;");
                msgLbl.setText("Unesite validan broj za kalorije!");
            }
        });

        Button statsBtn = new Button("Prikaži statistiku");
        statsBtn.setOnAction(e -> MealStatisticsView.show(user.getUsername()));

        Button backBtn = new Button("Nazad na glavni meni");
        backBtn.setOnAction(e -> MainMenuView.show(stage));

        HBox inputRow = new HBox(10, datePicker, mealTypeCombo, foodField, calField, addBtn);
        inputRow.setAlignment(Pos.CENTER);

        HBox navRow = new HBox(10, statsBtn, backBtn);
        navRow.setAlignment(Pos.CENTER);

        root.getChildren().addAll(title, inputRow, msgLbl, table, navRow);

        stage.setScene(new Scene(root, 700, 500));
        stage.setTitle("Meal Tracker");
        stage.show();
    }
}