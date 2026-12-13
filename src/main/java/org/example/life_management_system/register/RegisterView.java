package org.example.life_management_system.register;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.life_management_system.login.LoginView;
import org.example.life_management_system.login.User;

public class RegisterView {
    private static final RegisterRepository registerRepository = new RegisterRepository();

    public static void show(Stage stage) {
        VBox root = new VBox(12);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        Label title = new Label("Life Management System");
        Label subtitle = new Label("Napravi profil");

        VBox headerBox = new VBox(5, title, subtitle);
        headerBox.setAlignment(Pos.CENTER);

        Label userLabel = new Label("Username");
        TextField userField = new TextField();
        userField.setMaxWidth(280);
        userField.setStyle("-fx-padding: 8; -fx-background-radius: 5; -fx-border-radius: 5;");

        Label passLabel = new Label("Password");
        PasswordField passField = new PasswordField();
        passField.setMaxWidth(280);
        passField.setStyle("-fx-padding: 8; -fx-background-radius: 5; -fx-border-radius: 5;");

        Label emailLabel = new Label("Email");
        TextField emailField = new TextField();
        emailField.setMaxWidth(280);
        emailField.setStyle("-fx-padding: 8; -fx-background-radius: 5; -fx-border-radius: 5;");

        Label msgLbl = new Label();

        Button registerBtn = new Button("Registruj se");
        registerBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 5; -fx-cursor: hand;");
        registerBtn.setMinWidth(280);

        Button backBtn = new Button("Vrati se na login/prijavu");
        backBtn.setCursor(javafx.scene.Cursor.HAND);

        Label themeLabel = new Label("Tema");
        ComboBox<String> themeCombo = new ComboBox<>();
        themeCombo.getItems().addAll("zelena", "plava", "roza", "narandžasta", "tamna/dark", "cyberpunk");
        themeCombo.setValue("plava");
        themeCombo.setMaxWidth(280);
        themeCombo.setStyle("-fx-padding: 5;");

        themeCombo.setOnAction(e -> applyTheme(root, title, subtitle, userLabel, passLabel, emailLabel, themeLabel, backBtn, themeCombo.getValue()));

        registerBtn.setOnAction(e -> {
            if (userField.getText().isEmpty() || passField.getText().isEmpty() || emailField.getText().isEmpty()) {
                msgLbl.setStyle("-fx-text-fill: red;");
                msgLbl.setText("Popunite sva polja!");
                return;
            }

            boolean success = registerRepository.register(new User(
                    userField.getText(), passField.getText(), emailField.getText(), themeCombo.getValue()
            ));
            if (success) {
                msgLbl.setStyle("-fx-text-fill: green;");
                msgLbl.setText("Uspješna registracija!");
            } else {
                msgLbl.setStyle("-fx-text-fill: red;");
                msgLbl.setText("Username već postoji!");
            }
        });

        backBtn.setOnAction(e -> LoginView.show(stage));

        VBox formBox = new VBox(6, userLabel, userField, passLabel, passField, emailLabel, emailField, msgLbl, registerBtn, backBtn, themeLabel, themeCombo);
        formBox.setAlignment(Pos.CENTER);
        formBox.setMaxWidth(320);

        root.getChildren().addAll(headerBox, formBox);

        applyTheme(root, title, subtitle, userLabel, passLabel, emailLabel, themeLabel, backBtn, "plava");

        stage.setScene(new Scene(root, 450, 650));
        stage.setTitle("Register");
        stage.show();
    }

    private static void applyTheme(VBox root, Label title, Label subtitle, Label userLabel, Label passLabel, Label emailLabel, Label themeLabel, Button backBtn, String theme) {
        String textColor;
        String subColor;
        String bgColor;
        String linkColor;

        switch (theme) {
            case "zelena":
                bgColor = "#2ecc71";
                textColor = "#ffffff";
                subColor = "#ecf0f1";
                linkColor = "#ffffff";
                break;
            case "plava":
                bgColor = "#3498db";
                textColor = "#ffffff";
                subColor = "#ecf0f1";
                linkColor = "#ffffff";
                break;
            case "roza":
                bgColor = "#e84393";
                textColor = "#ffffff";
                subColor = "#ffeaa7";
                linkColor = "#ffffff";
                break;
            case "narandžasta":
                bgColor = "#e67e22";
                textColor = "#ffffff";
                subColor = "#f1c40f";
                linkColor = "#ffffff";
                break;
            case "tamna/dark":
                bgColor = "#1e1e1e";
                textColor = "#ffffff";
                subColor = "#b2bec3";
                linkColor = "#3498db";
                break;
            case "cyberpunk":
                bgColor = "#0f051d";
                textColor = "#00ffcc";
                subColor = "#ff007f";
                linkColor = "#00ffcc";
                break;
            default:
                bgColor = "#ffffff";
                textColor = "#2c3e50";
                subColor = "#7f8c8d";
                linkColor = "#2980b9";
                break;
        }

        root.setStyle("-fx-background-color: " + bgColor + ";");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + textColor + ";");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: " + subColor + ";");
        userLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: " + textColor + ";");
        passLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: " + textColor + ";");
        emailLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: " + textColor + ";");
        themeLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: " + textColor + ";");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: " + linkColor + "; -fx-cursor: hand; -fx-font-weight: bold; -fx-font-size: 13px;");
    }
}