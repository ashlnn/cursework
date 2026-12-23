package ua.cursework.ui;

import java.sql.Connection;
import java.sql.SQLException;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ua.cursework.db.DatabaseConnection;

public class LoginView extends VBox {

    public LoginView(Stage stage) {
        super(10);
        setPadding(new Insets(20));

        TextField user = new TextField("postgres");
        PasswordField password = new PasswordField();
        Label error = new Label();
        error.setWrapText(true);
        Button login = new Button("Увійти");
        login.setDefaultButton(true); // Enter натискає кнопку

        login.setOnAction(event -> {
            DatabaseConnection db =
                    new DatabaseConnection(user.getText().trim(), password.getText());
            // пробуємо підключитися, щоб перевірити пароль
            try (Connection c = db.getConnection()) {
                stage.setScene(new Scene(new MainView(db), 950, 550));
                stage.centerOnScreen();
            } catch (SQLException e) {
                error.setText("Не вдалося увійти: " + e.getMessage());
            }
        });

        getChildren().addAll(new Label("Логін:"), user,
                new Label("Пароль:"), password, login, error);
    }
}