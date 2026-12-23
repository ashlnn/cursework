package ua.cursework.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Зберігає логін і пароль та відкриває з'єднання з базою. */
public class DatabaseConnection {

    private static final String URL = "jdbc:postgresql://localhost:5432/coursework";

    private final String user;
    private final String password;

    public DatabaseConnection(String user, String password) {
        this.user = user;
        this.password = password;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, user, password);
    }
}