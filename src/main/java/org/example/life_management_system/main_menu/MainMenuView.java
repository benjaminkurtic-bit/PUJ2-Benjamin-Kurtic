package org.example.life_management_system.main_menu;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.life_management_system.account.AccountDetailsView;
import org.example.life_management_system.finance_app.FinanceTrackerView;
import org.example.life_management_system.login.LoginView;
import org.example.life_management_system.login.User;
import org.example.life_management_system.meal_tracker.MealTrackerView;
import org.example.life_management_system.screen_time_tracker.ScreenTimeTrackerView;
import org.example.life_management_system.sleep_tracker.SleepTrackerView;
import org.example.life_management_system.task_tracker.TaskTrackerView;

public class MainMenuView {

    public static void show(Stage stage) {
        User user = LoginView.getLoggedInUser();
        String welcomeName = user != null ? user.getUsername() : "User";
        String username = user != null ? user.getUsername() : "default_user";

        VBox root = new VBox(25);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f8f9fa;");

        Label title = new Label("Glavni meni");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label welcome = new Label("Dobrodošli, " + welcomeName + "!");
        welcome.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");

        VBox headerBox = new VBox(5, title, welcome);
        headerBox.setAlignment(Pos.CENTER);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);

        Button btnAccount = new Button("Detalji profila");
        Button btnFinance = new Button("Finance app");
        Button btnSleep = new Button("Sleep tracker");
        Button btnTask = new Button("Task tracker");
        Button btnMeal = new Button("Meal tracker");
        Button btnScreenTime = new Button("Screen Time tracker");

        String cardStyle = "-fx-background-color: #ffffff; -fx-text-fill: #2c3e50; -fx-font-weight: bold; -fx-font-size: 13px; " +
                "-fx-background-radius: 8; -fx-border-color: #bdc3c7; -fx-border-radius: 8; -fx-cursor: hand; " +
                "-fx-pref-width: 160px; -fx-pref-height: 90px; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 5, 0, 0, 2);";

        btnAccount.setStyle(cardStyle);
        btnFinance.setStyle(cardStyle);
        btnSleep.setStyle(cardStyle);
        btnTask.setStyle(cardStyle);
        btnMeal.setStyle(cardStyle);
        btnScreenTime.setStyle(cardStyle);

        btnAccount.setOnAction(e -> AccountDetailsView.show(stage));
        btnFinance.setOnAction(e -> FinanceTrackerView.show(stage, username));
        btnSleep.setOnAction(e -> SleepTrackerView.show(stage));
        btnTask.setOnAction(e -> TaskTrackerView.show(stage));
        btnMeal.setOnAction(e -> MealTrackerView.show(stage));
        btnScreenTime.setOnAction(e -> ScreenTimeTrackerView.show(stage));

        grid.add(btnAccount, 0, 0);
        grid.add(btnFinance, 1, 0);
        grid.add(btnSleep, 2, 0);
        grid.add(btnTask, 0, 1);
        grid.add(btnMeal, 1, 1);
        grid.add(btnScreenTime, 2, 1);

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 25; -fx-background-radius: 5; -fx-cursor: hand;");
        logoutBtn.setCursor(javafx.scene.Cursor.HAND);

        logoutBtn.setOnAction(e -> {
            LoginView.setLoggedInUser(null);
            LoginView.show(stage);
        });

        root.getChildren().addAll(headerBox, grid, logoutBtn);

        stage.setScene(new Scene(root, 580, 440));
        stage.setTitle("Main Menu");
        stage.show();
    }
}