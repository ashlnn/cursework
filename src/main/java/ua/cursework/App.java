package ua.cursework;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ua.cursework.ui.LoginView;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Працівники та підрозділи");
        stage.setScene(new Scene(new LoginView(stage), 350, 300));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}