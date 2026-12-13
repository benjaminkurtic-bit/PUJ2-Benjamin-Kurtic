package org.example.life_management_system.finance_app;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.life_management_system.main_menu.MainMenuView;

import java.io.File;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class FinanceTrackerView {
    private static final FinanceRepository repository = new FinanceRepository();

    public static void show(Stage stage, String loggedInUsername) {
        String username = (loggedInUsername != null && !loggedInUsername.isEmpty()) ? loggedInUsername : "default_user";

        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #121212;");

        Label title = new Label("PRAĆENJE LIČNIH FINANSIJA - " + username);
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #d4af37;");

        String labelStyle = "-fx-text-fill: #d4af37; -fx-font-size: 11px; -fx-font-weight: bold;";

        Label amountLabel = new Label("Iznos (KM)");
        amountLabel.setStyle(labelStyle);
        TextField amountField = new TextField();
        amountField.setPrefWidth(130);
        VBox amountGroup = new VBox(4, amountLabel, amountField);

        Label descLabel = new Label("Opis");
        descLabel.setStyle(labelStyle);
        TextField descField = new TextField();
        descField.setPrefWidth(160);
        VBox descGroup = new VBox(4, descLabel, descField);

        Label typeLabel = new Label("Tip");
        typeLabel.setStyle(labelStyle);
        ComboBox<String> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll("Prihod", "Rashod");
        typeCombo.setValue("Prihod");
        typeCombo.setPrefWidth(110);
        VBox typeGroup = new VBox(4, typeLabel, typeCombo);

        Label catLabel = new Label("Kategorija");
        catLabel.setStyle(labelStyle);
        ComboBox<String> categoryCombo = new ComboBox<>();
        categoryCombo.getItems().addAll("plata", "hrana", "računi", "zabava", "prijevoz", "ostalo");
        categoryCombo.setValue("ostalo");
        categoryCombo.setPrefWidth(130);
        VBox catGroup = new VBox(4, catLabel, categoryCombo);

        HBox inputContainer = new HBox(12, amountGroup, descGroup, typeGroup, catGroup);
        inputContainer.setAlignment(Pos.CENTER);
        inputContainer.setPadding(new Insets(5, 10, 5, 10));

        Button addBtn = new Button("Dodaj");
        Button updateBtn = new Button("Ažuriraj");
        Button deleteBtn = new Button("Obriši");

        String btnStyle = "-fx-background-color: #d4af37; -fx-text-fill: #121212; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 8 18; -fx-background-radius: 4;";
        addBtn.setStyle(btnStyle);
        updateBtn.setStyle(btnStyle);
        deleteBtn.setStyle(btnStyle);

        addBtn.setPrefWidth(95);
        updateBtn.setPrefWidth(95);
        deleteBtn.setPrefWidth(95);

        HBox actionButtonsBox = new HBox(15, addBtn, updateBtn, deleteBtn);
        actionButtonsBox.setAlignment(Pos.CENTER);
        actionButtonsBox.setPadding(new Insets(5, 10, 10, 10));

        TableView<FinanceRecord> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setMaxWidth(680);
        table.setMaxHeight(210);
        table.setStyle("-fx-background-color: #1e1e1e; -fx-text-fill: #ffffff;");

        TableColumn<FinanceRecord, String> typeCol = new TableColumn<>("Tip");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));

        TableColumn<FinanceRecord, Double> amountCol = new TableColumn<>("Iznos (KM)");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));

        TableColumn<FinanceRecord, String> catCol = new TableColumn<>("Kategorija");
        catCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        TableColumn<FinanceRecord, String> descCol = new TableColumn<>("Opis");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));

        TableColumn<FinanceRecord, LocalDate> dateCol = new TableColumn<>("Datum");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));

        table.getColumns().addAll(typeCol, amountCol, catCol, descCol, dateCol);

        ObservableList<FinanceRecord> observableList = FXCollections.observableArrayList();

        Label incomeLbl = new Label("Prihodi: 0.00 KM");
        incomeLbl.setStyle("-fx-text-fill: #2ecc71; -fx-font-weight: bold;");

        Label expenseLbl = new Label("Troškovi: 0.00 KM");
        expenseLbl.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");

        Label balanceLbl = new Label("Trenutno stanje računa: 0.00 KM");
        balanceLbl.setStyle("-fx-text-fill: #d4af37; -fx-font-weight: bold; -fx-font-size: 13px;");

        HBox summaryBox = new HBox(25, incomeLbl, expenseLbl, balanceLbl);
        summaryBox.setAlignment(Pos.CENTER);
        summaryBox.setStyle("-fx-background-color: #1e1e1e; -fx-padding: 10; -fx-background-radius: 5;");
        summaryBox.setMaxWidth(680);

        Runnable refreshTable = () -> {
            List<FinanceRecord> records = repository.getAllByUsername(username);
            observableList.setAll(records);
            table.setItems(observableList);

            double totalIncome = records.stream().filter(r -> "Prihod".equals(r.getType())).mapToDouble(FinanceRecord::getAmount).sum();
            double totalExpense = records.stream().filter(r -> "Rashod".equals(r.getType())).mapToDouble(FinanceRecord::getAmount).sum();
            double currentBalance = totalIncome - totalExpense;

            incomeLbl.setText(String.format("Prihodi: %.2f KM", totalIncome));
            expenseLbl.setText(String.format("Troškovi: %.2f KM", totalExpense));
            balanceLbl.setText(String.format("Trenutno stanje računa: %.2f KM", currentBalance));
        };

        refreshTable.run();

        addBtn.setOnAction(e -> {
            try {
                double amount = Double.parseDouble(amountField.getText());
                String desc = descField.getText();
                String type = typeCombo.getValue();
                String cat = categoryCombo.getValue();

                repository.insert(new FinanceRecord(username, amount, desc, type, cat, LocalDate.now()));
                amountField.clear();
                descField.clear();
                refreshTable.run();
            } catch (NumberFormatException ex) {
                showAlert("Greška", "Unesite ispravan broj za iznos.");
            }
        });

        table.setOnMouseClicked(e -> {
            FinanceRecord selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                amountField.setText(String.valueOf(selected.getAmount()));
                descField.setText(selected.getDescription());
                typeCombo.setValue(selected.getType());
                categoryCombo.setValue(selected.getCategory());
            }
        });

        updateBtn.setOnAction(e -> {
            FinanceRecord selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                try {
                    selected.setAmount(Double.parseDouble(amountField.getText()));
                    selected.setDescription(descField.getText());
                    selected.setType(typeCombo.getValue());
                    selected.setCategory(categoryCombo.getValue());
                    repository.update(selected);
                    refreshTable.run();
                } catch (NumberFormatException ex) {
                    showAlert("Greška", "Unesite validan iznos za ažuriranje.");
                }
            } else {
                showAlert("Pažnja", "Izaberite stavku iz tabele koju želite ažurirati.");
            }
        });

        deleteBtn.setOnAction(e -> {
            FinanceRecord selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
                confirmation.setTitle("Potvrda brisanja");
                confirmation.setHeaderText(null);
                confirmation.setContentText("Jeste li sigurni da želite izbrisati ovu transakciju?");

                confirmation.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.OK) {
                        repository.delete(selected.getId());
                        refreshTable.run();
                    }
                });
            } else {
                showAlert("Pažnja", "Izaberite stavku iz tabele koju želite obrisati.");
            }
        });

        Button exportTxtBtn = new Button("Export u TXT fajl");
        exportTxtBtn.setStyle("-fx-background-color: #d4af37; -fx-text-fill: #121212; -fx-font-weight: bold; -fx-padding: 8 20; -fx-cursor: hand; -fx-background-radius: 5;");

        exportTxtBtn.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Sačuvaj TXT izvještaj");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("TXT fajlovi (*.txt)", "*.txt"));
            File file = fileChooser.showSaveDialog(stage);

            if (file != null) {
                try (PrintWriter writer = new PrintWriter(file)) {
                    List<FinanceRecord> records = repository.getAllByUsername(username);
                    double totalInc = records.stream().filter(r -> "Prihod".equals(r.getType())).mapToDouble(FinanceRecord::getAmount).sum();
                    double totalExp = records.stream().filter(r -> "Rashod".equals(r.getType())).mapToDouble(FinanceRecord::getAmount).sum();
                    double balance = totalInc - totalExp;

                    Map<String, Double> expensesByCategory = records.stream()
                            .filter(r -> "Rashod".equals(r.getType()))
                            .collect(Collectors.groupingBy(FinanceRecord::getCategory, Collectors.summingDouble(FinanceRecord::getAmount)));

                    writer.println("FINANSIJSKI IZvještaj za korisnika: " + username);
                    writer.println("==========================================");
                    writer.println("Ukupni prihod: " + totalInc);
                    writer.println("Ukupni rashod: " + totalExp);
                    writer.println("Stanje: " + balance);
                    writer.println("\nRashodi po kategorijama:");
                    for (Map.Entry<String, Double> entry : expensesByCategory.entrySet()) {
                        writer.println(entry.getKey() + ": " + entry.getValue());
                    }
                    showAlert("Uspjeh", "Izvještaj je uspješno eksportovan u TXT fajl!");
                } catch (Exception ex) {
                    showAlert("Greška", "Došlo je do greške prilikom čuvanja fajla.");
                }
            }
        });

        Button backBtn = new Button("Nazad na glavni meni");
        backBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 20; -fx-cursor: hand; -fx-background-radius: 5;");
        backBtn.setOnAction(e -> MainMenuView.show(stage));

        HBox bottomButtonsBox = new HBox(15, exportTxtBtn, backBtn);
        bottomButtonsBox.setAlignment(Pos.CENTER);

        VBox formContainer = new VBox(10, inputContainer, actionButtonsBox);
        formContainer.setAlignment(Pos.CENTER);

        root.getChildren().addAll(title, formContainer, table, summaryBox, bottomButtonsBox);

        stage.setScene(new Scene(root, 750, 660));
        stage.setTitle("Finance App - " + username);
        stage.show();
    }

    private static void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}