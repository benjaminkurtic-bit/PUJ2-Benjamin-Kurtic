package org.example.life_management_system.task_tracker;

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

public class TaskTrackerView {
    private static final TaskRepository taskRepository = new TaskRepository();

    public static void show(Stage stage) {
        User user = LoginView.getLoggedInUser();
        if (user == null) {
            LoginView.show(stage);
            return;
        }

        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        Label title = new Label("Task Tracker");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isAfter(LocalDate.now()));
            }
        });

        TextField descField = new TextField();
        descField.setPromptText("Opis zadatka...");

        Button addBtn = new Button("Dodaj zadatak");
        Label msgLbl = new Label();

        TableView<TaskRecord> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<TaskRecord, LocalDate> dateCol = new TableColumn<>("Datum");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        dateCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<TaskRecord, String> descCol = new TableColumn<>("Zadatak / Opis");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descCol.setStyle("-fx-alignment: CENTER;");

        TableColumn<TaskRecord, Boolean> statusCol = new TableColumn<>("Završeno");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("completed"));
        statusCol.setStyle("-fx-alignment: CENTER;");
        statusCol.setCellFactory(col -> new TableCell<TaskRecord, Boolean>() {
            private final CheckBox checkBox = new CheckBox();

            {
                checkBox.setOnAction(e -> {
                    TaskRecord task = getTableView().getItems().get(getIndex());
                    task.setCompleted(checkBox.isSelected());
                    taskRepository.updateTaskStatus(user.getUsername(), task.getDescription(), task.getDate(), task.isCompleted());
                });
            }

            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    checkBox.setSelected(item != null && item);
                    setGraphic(checkBox);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        table.getColumns().add(dateCol);
        table.getColumns().add(descCol);
        table.getColumns().add(statusCol);

        ObservableList<TaskRecord> data = FXCollections.observableArrayList(
                taskRepository.getTasksByUsername(user.getUsername())
        );
        table.setItems(data);

        addBtn.setOnAction(e -> {
            LocalDate date = datePicker.getValue();
            String desc = descField.getText().trim();

            if (date == null || date.isAfter(LocalDate.now())) {
                msgLbl.setStyle("-fx-text-fill: red;");
                msgLbl.setText("Izaberite validan datum!");
                return;
            }
            if (desc.isEmpty()) {
                msgLbl.setStyle("-fx-text-fill: red;");
                msgLbl.setText("Unesite opis zadatka!");
                return;
            }

            TaskRecord task = new TaskRecord(user.getUsername(), date, desc, false);
            taskRepository.saveTask(task);
            data.setAll(taskRepository.getTasksByUsername(user.getUsername()));
            descField.clear();
            msgLbl.setStyle("-fx-text-fill: green;");
            msgLbl.setText("Zadatak uspješno dodan!");
        });

        Button statsBtn = new Button("Prikaži statistiku");
        statsBtn.setOnAction(e -> TaskStatisticsView.show(user.getUsername()));

        Button backBtn = new Button("Nazad na glavni meni");
        backBtn.setOnAction(e -> MainMenuView.show(stage));

        HBox inputRow = new HBox(10, datePicker, descField, addBtn);
        inputRow.setAlignment(Pos.CENTER);

        HBox navRow = new HBox(10, statsBtn, backBtn);
        navRow.setAlignment(Pos.CENTER);

        root.getChildren().addAll(title, inputRow, msgLbl, table, navRow);

        stage.setScene(new Scene(root, 550, 500));
        stage.setTitle("Task Tracker");
        stage.show();
    }
}