package ua.cursework.ui;

import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import ua.cursework.model.Department;
import ua.cursework.util.Validator;

public class DepartmentDialog extends Dialog<Department> {

    private final TextField deptno = new TextField();
    private final TextField name = new TextField();
    private final TextField location = new TextField();
    private Department result;

    public DepartmentDialog(Department department) {
        setTitle(department == null ? "Новий підрозділ" : "Редагування підрозділу");

        if (department != null) {
            deptno.setText(String.valueOf(department.getDeptno()));
            deptno.setDisable(true);
            name.setText(department.getName());
            location.setText(department.getLocation());
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));
        grid.addRow(0, new Label("Номер:"), deptno);
        grid.addRow(1, new Label("Назва:"), name);
        grid.addRow(2, new Label("Місто:"), location);

        getDialogPane().setContent(grid);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button ok = (Button) getDialogPane().lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                result = new Department(
                        Validator.number(deptno.getText(), "Номер", 999),
                        Validator.text(name.getText(), "Назва", 14, true),
                        Validator.text(location.getText(), "Місто", 13, false));
            } catch (IllegalArgumentException e) {
                Dialogs.error(e.getMessage());
                event.consume();
            }
        });
        setResultConverter(button -> button == ButtonType.OK ? result : null);
    }
}