package ua.cursework.ui;

import java.sql.SQLException;
import java.util.function.Function;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import ua.cursework.dao.DepartmentDao;
import ua.cursework.dao.EmployeeDao;
import ua.cursework.db.DatabaseConnection;
import ua.cursework.model.Department;
import ua.cursework.model.Employee;

public class MainView extends BorderPane {

    private final EmployeeDao employeeDao;
    private final DepartmentDao departmentDao;
    private final TableView<Employee> employees = new TableView<>();
    private final TableView<Department> departments = new TableView<>();

    public MainView(DatabaseConnection db) {
        employeeDao = new EmployeeDao(db);
        departmentDao = new DepartmentDao(db);

        addColumn(employees, "№", Employee::getEmpno);
        addColumn(employees, "Ім'я", Employee::getName);
        addColumn(employees, "Посада", Employee::getJob);
        addColumn(employees, "Керівник", Employee::getMgr);
        addColumn(employees, "Дата найму", Employee::getHireDate);
        addColumn(employees, "Зарплата", Employee::getSalary);
        addColumn(employees, "Комісійні", Employee::getCommission);
        addColumn(employees, "Підрозділ", Employee::getDeptno);

        addColumn(departments, "№", Department::getDeptno);
        addColumn(departments, "Назва", Department::getName);
        addColumn(departments, "Місто", Department::getLocation);

        TabPane tabs = new TabPane(
                new Tab("Працівники", employees),
                new Tab("Підрозділи", departments));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Button refresh = new Button("Оновити");
        refresh.setOnAction(event -> loadData());

        setCenter(tabs);
        setBottom(refresh);
        loadData();
    }

    private <T> void addColumn(TableView<T> table, String title, Function<T, Object> value) {
        TableColumn<T, Object> column = new TableColumn<>(title);
        column.setCellValueFactory(
                cell -> new ReadOnlyObjectWrapper<>(value.apply(cell.getValue())));
        column.setPrefWidth(110);
        table.getColumns().add(column);
    }

    private void loadData() {
        try {
            employees.getItems().setAll(employeeDao.findAll());
            departments.getItems().setAll(departmentDao.findAll());
        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, "Помилка бази даних: " + e.getMessage())
                    .showAndWait();
        }
    }
}