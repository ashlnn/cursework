package ua.cursework.ui;

import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import ua.cursework.dao.DepartmentDao;
import ua.cursework.dao.EmployeeDao;
import ua.cursework.db.DatabaseConnection;

public class MainView extends BorderPane {

    public MainView(DatabaseConnection db) {
        EmployeeDao employeeDao = new EmployeeDao(db);
        DepartmentDao departmentDao = new DepartmentDao(db);

        TabPane tabs = new TabPane(
                new Tab("Працівники", new EmployeeTab(employeeDao, departmentDao)),
                new Tab("Підрозділи", new DepartmentTab(departmentDao)));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        setCenter(tabs);
    }
}