package ua.cursework.ui;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import ua.cursework.dao.DepartmentDao;
import ua.cursework.dao.EmployeeDao;
import ua.cursework.model.Employee;
import ua.cursework.service.EmployeeFilter;
import ua.cursework.util.Validator;

public class EmployeeTab extends BorderPane {

    private final EmployeeDao employeeDao;
    private final DepartmentDao departmentDao;
    private final EmployeeFilter filter = new EmployeeFilter();
    private final TableView<Employee> table = new TableView<>();
    private final TextField search = new TextField();
    private final TextField min = new TextField();
    private final TextField max = new TextField();
    private final ComboBox<EmployeeFilter.Sort> sort = new ComboBox<>();
    private List<Employee> all = new ArrayList<>();

    public EmployeeTab(EmployeeDao employeeDao, DepartmentDao departmentDao) {
        this.employeeDao = employeeDao;
        this.departmentDao = departmentDao;

        Tables.addColumn(table, "№", Employee::getEmpno);
        Tables.addColumn(table, "Ім'я", Employee::getName);
        Tables.addColumn(table, "Посада", Employee::getJob);
        Tables.addColumn(table, "Керівник", Employee::getMgr);
        Tables.addColumn(table, "Дата найму", Employee::getHireDate);
        Tables.addColumn(table, "Зарплата", Employee::getSalary);
        Tables.addColumn(table, "Комісійні", Employee::getCommission);
        Tables.addColumn(table, "Підрозділ", Employee::getDeptno);

        search.setPromptText("Пошук за ім'ям");
        min.setPromptText("Зарплата від");
        max.setPromptText("Зарплата до");
        sort.getItems().setAll(EmployeeFilter.Sort.values());
        sort.setValue(EmployeeFilter.Sort.NONE);

        Button apply = new Button("Застосувати");
        apply.setOnAction(event -> showFiltered());
        Button reset = new Button("Скинути");
        reset.setOnAction(event -> {
            search.clear();
            min.clear();
            max.clear();
            sort.setValue(EmployeeFilter.Sort.NONE);
            showFiltered();
        });

        FlowPane top = new FlowPane(10, 10, search, min, max, sort, apply, reset);
        top.setPadding(new Insets(10));

        Button add = new Button("Додати");
        add.setOnAction(event -> openDialog(null));
        Button edit = new Button("Редагувати");
        edit.setOnAction(event -> {
            Employee selected = selected();
            if (selected != null) {
                openDialog(selected);
            }
        });
        Button delete = new Button("Видалити");
        delete.setOnAction(event -> delete());
        Button refresh = new Button("Оновити");
        refresh.setOnAction(event -> load());

        HBox buttons = new HBox(10, add, edit, delete, refresh);
        buttons.setPadding(new Insets(10));

        setTop(top);
        setCenter(table);
        setBottom(buttons);
        load();
    }

    private void load() {
        try {
            all = employeeDao.findAll();
            showFiltered();
        } catch (SQLException e) {
            Dialogs.databaseError(e);
        }
    }

    private void showFiltered() {
        try {
            BigDecimal from = Validator.money(min.getText(), "Зарплата від", false);
            BigDecimal to = Validator.money(max.getText(), "Зарплата до", false);
            if (from != null && to != null && from.compareTo(to) > 0) {
                throw new IllegalArgumentException("\"Від\" не може бути більшим за \"до\"");
            }
            table.getSortOrder().clear();
            table.getItems().setAll(
                    filter.apply(all, search.getText(), from, to, sort.getValue()));
        } catch (IllegalArgumentException e) {
            Dialogs.error(e.getMessage());
        }
    }

    private Employee selected() {
        Employee employee = table.getSelectionModel().getSelectedItem();
        if (employee == null) {
            Dialogs.error("Спочатку виберіть працівника в таблиці");
        }
        return employee;
    }

    private void openDialog(Employee employee) {
        try {
            new EmployeeDialog(employee, employeeDao.findAll(), departmentDao.findAll())
                    .showAndWait()
                    .ifPresent(result -> save(result, employee == null));
        } catch (SQLException e) {
            Dialogs.databaseError(e);
        }
    }

    private void save(Employee employee, boolean isNew) {
        try {
            if (isNew) {
                employeeDao.insert(employee);
            } else {
                employeeDao.update(employee);
            }
            load();
        } catch (SQLException e) {
            Dialogs.databaseError(e);
        }
    }

    private void delete() {
        Employee employee = selected();
        if (employee == null) {
            return;
        }
        try {
            if (employeeDao.hasSubordinates(employee.getEmpno())) {
                Dialogs.error("Не можна видалити: у працівника є підлеглі. "
                        + "Спочатку призначте їм іншого керівника.");
                return;
            }
            if (Dialogs.confirm("Видалити працівника " + employee.getName() + "?")) {
                employeeDao.delete(employee.getEmpno());
                load();
            }
        } catch (SQLException e) {
            Dialogs.databaseError(e);
        }
    }
}