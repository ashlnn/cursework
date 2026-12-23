package ua.cursework.ui;

import java.sql.SQLException;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class Dialogs {

    public static void error(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }

    public static boolean confirm(String message) {
        return new Alert(Alert.AlertType.CONFIRMATION, message)
                .showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    /** Перетворює помилку бази на зрозумілий текст. */
    public static void databaseError(SQLException e) {
        String code = e.getSQLState() == null ? "" : e.getSQLState();
        String message = switch (code) {
            case "23505" -> "Запис із таким номером або назвою вже існує.";
            case "23503" -> "Операція неможлива: запис пов'язаний з іншими даними.";
            case "22003" -> "Число завелике для бази даних.";
            case "42501" -> "У вас немає прав на цю операцію.";
            default -> "Помилка бази даних: " + e.getMessage();
        };
        error(message);
    }
}