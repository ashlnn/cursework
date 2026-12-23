package ua.cursework.ui;

import java.sql.SQLException;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import ua.cursework.dao.DepartmentDao;
import ua.cursework.model.Department;

public class DepartmentTab extends BorderPane {

    private final DepartmentDao dao;
    private final TableView<Department> table = new TableView<>();

    public DepartmentTab(DepartmentDao dao) {
        this.dao = dao;

        Tables.addColumn(table, "№", Department::getDeptno);
        Tables.addColumn(table, "Назва", Department::getName);
        Tables.addColumn(table, "Місто", Department::getLocation);

        Button add = new Button("Додати");
        add.setOnAction(event -> add());
        Button edit = new Button("Редагувати");
        edit.setOnAction(event -> edit());
        Button delete = new Button("Видалити");
        delete.setOnAction(event -> delete());
        Button refresh = new Button("Оновити");
        refresh.setOnAction(event -> load());

        HBox buttons = new HBox(10, add, edit, delete, refresh);
        buttons.setPadding(new Insets(10));

        setCenter(table);
        setBottom(buttons);
        load();
    }

    private void load() {
        try {
            table.getItems().setAll(dao.findAll());
        } catch (SQLException e) {
            Dialogs.databaseError(e);
        }
    }

    private void add() {
        new DepartmentDialog(null).showAndWait().ifPresent(d -> {
            try {
                dao.insert(d);
                load();
            } catch (SQLException e) {
                Dialogs.databaseError(e);
            }
        });
    }

    private void edit() {
        Department selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.error("Спочатку виберіть підрозділ у таблиці");
            return;
        }
        new DepartmentDialog(selected).showAndWait().ifPresent(d -> {
            try {
                dao.update(d);
                load();
            } catch (SQLException e) {
                Dialogs.databaseError(e);
            }
        });
    }

    private void delete() {
        Department selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.error("Спочатку виберіть підрозділ у таблиці");
            return;
        }
        if (!Dialogs.confirm("Видалити підрозділ " + selected.getName() + "?")) {
            return;
        }
        try {
            dao.delete(selected.getDeptno());
            load();
        } catch (SQLException e) {
            Dialogs.databaseError(e);
        }
    }
}