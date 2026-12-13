package org.example.life_management_system;

import javafx.application.Application;
import javafx.stage.Stage;
import org.example.life_management_system.login.LoginView;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        LoginView.show(stage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}