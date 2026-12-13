package org.example.life_management_system.account;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.life_management_system.login.LoginView;
import org.example.life_management_system.login.User;
import org.example.life_management_system.main_menu.MainMenuView;

public class AccountDetailsView {
    private static final AccountRepository accountRepository = new AccountRepository();

    public static void show(Stage stage) {
        User user = LoginView.getLoggedInUser();
        if (user == null) {
            LoginView.show(stage);
            return;
        }

        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #f8f9fa;");

        Label title = new Label("Life Management System");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label subtitle = new Label("Detalji profila");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");

        VBox headerBox = new VBox(5, title, subtitle);
        headerBox.setAlignment(Pos.CENTER);

        Label userLabel = new Label("Username");
        userLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #34495e;");
        TextField userField = new TextField(user.getUsername());
        userField.setMaxWidth(280);
        userField.setStyle("-fx-padding: 8; -fx-background-radius: 5; -fx-border-color: #bdc3c7; -fx-border-radius: 5;");

        Label passLabel = new Label("Password");
        passLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #34495e;");
        PasswordField passField = new PasswordField();
        passField.setText(user.getPassword());
        passField.setMaxWidth(280);
        passField.setStyle("-fx-padding: 8; -fx-background-radius: 5; -fx-border-color: #bdc3c7; -fx-border-radius: 5;");

        Label emailLabel = new Label("Email");
        emailLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #34495e;");
        TextField emailField = new TextField(user.getEmail());
        emailField.setMaxWidth(280);
        emailField.setStyle("-fx-padding: 8; -fx-background-radius: 5; -fx-border-color: #bdc3c7; -fx-border-radius: 5;");

        Label msgLbl = new Label();

        Button updateBtn = new Button("Ažuriraj podatke");
        updateBtn.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;");
        updateBtn.setMinWidth(280);

        Button deleteBtn = new Button("Izbriši račun");
        deleteBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;");
        deleteBtn.setMinWidth(280);

        Button backBtn = new Button("Vrati se na glavni meni");
        backBtn.setStyle("-fx-background-color: #7f8c8d; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;");
        backBtn.setMinWidth(280);

        updateBtn.setOnAction(e -> {
            String newUsername = userField.getText().trim();
            String newPassword = passField.getText().trim();
            String newEmail = emailField.getText().trim();

            if (newUsername.isEmpty() || newPassword.isEmpty() || newEmail.isEmpty()) {
                msgLbl.setStyle("-fx-text-fill: red;");
                msgLbl.setText("Popunite sva polja!");
                return;
            }

            accountRepository.updatePersonalData(user.getUsername(), newUsername, newEmail, newPassword);
            user.setUsername(newUsername);
            user.setPassword(newPassword);
            user.setEmail(newEmail);

            msgLbl.setStyle("-fx-text-fill: green;");
            msgLbl.setText("Uspješno ažurirani podaci!");
        });

        deleteBtn.setOnAction(e -> {
            accountRepository.deleteUser(user.getUsername());
            LoginView.setLoggedInUser(null);
            LoginView.show(stage);
        });

        backBtn.setOnAction(e -> MainMenuView.show(stage));

        VBox formBox = new VBox(6, userLabel, userField, passLabel, passField, emailLabel, emailField, msgLbl, updateBtn, deleteBtn, backBtn);
        formBox.setAlignment(Pos.CENTER);
        formBox.setMaxWidth(320);

        root.getChildren().addAll(headerBox, formBox);

        stage.setScene(new Scene(root, 450, 620));
        stage.setTitle("Account Details");
        stage.show();
    }
}