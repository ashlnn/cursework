package ua.cursework.ui;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import ua.cursework.model.Department;
import ua.cursework.model.Employee;
import ua.cursework.util.Validator;

/** Вікно додавання та редагування працівника. */
public class EmployeeDialog extends Dialog<Employee> {

    private final TextField empno = new TextField();
    private final TextField name = new TextField();
    private final TextField job = new TextField();
    private final ComboBox<Integer> mgr = new ComboBox<>();
    private final DatePicker hireDate = new DatePicker();
    private final TextField salary = new TextField();
    private final TextField commission = new TextField();
    private final ComboBox<Department> department = new ComboBox<>();
    private final Map<Integer, Integer> managers = new HashMap<>();
    private Employee result;

    /** employee == null означає, що додаємо нового. */
    public EmployeeDialog(Employee employee, List<Employee> all, List<Department> departments) {
        setTitle(employee == null ? "Новий працівник" : "Редагування працівника");

        mgr.getItems().add(null); // порожній варіант
        for (Employee e : all) {
            mgr.getItems().add(e.getEmpno());
            managers.put(e.getEmpno(), e.getMgr());
        }
        department.getItems().add(null);
        department.getItems().addAll(departments);
        hireDate.setEditable(false); // дату можна лише вибрати в календарі

        if (employee != null) {
            empno.setText(String.valueOf(employee.getEmpno()));
            empno.setDisable(true); // номер не змінюється
            name.setText(employee.getName());
            job.setText(employee.getJob());
            mgr.setValue(employee.getMgr());
            hireDate.setValue(employee.getHireDate());
            if (employee.getSalary() != null) {
                salary.setText(employee.getSalary().toPlainString());
            }
            if (employee.getCommission() != null) {
                commission.setText(employee.getCommission().toPlainString());
            }
            for (Department d : departments) {
                if (employee.getDeptno() != null && d.getDeptno() == employee.getDeptno()) {
                    department.setValue(d);
                }
            }
        }

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));
        grid.addRow(0, new Label("Номер:"), empno);
        grid.addRow(1, new Label("Ім'я:"), name);
        grid.addRow(2, new Label("Посада:"), job);
        grid.addRow(3, new Label("Керівник (номер):"), mgr);
        grid.addRow(4, new Label("Дата найму:"), hireDate);
        grid.addRow(5, new Label("Зарплата:"), salary);
        grid.addRow(6, new Label("Комісійні:"), commission);
        grid.addRow(7, new Label("Підрозділ:"), department);

        getDialogPane().setContent(grid);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // якщо дані неправильні, вікно не закривається
        Button ok = (Button) getDialogPane().lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                result = read();
            } catch (IllegalArgumentException e) {
                Dialogs.error(e.getMessage());
                event.consume();
            }
        });
        setResultConverter(button -> button == ButtonType.OK ? result : null);
    }

    private Employee read() {
        int number = Validator.number(empno.getText(), "Номер", 9999);

        // керівник не може бути самим працівником або його підлеглим
        Set<Integer> visited = new HashSet<>();
        Integer current = mgr.getValue();
        while (current != null && visited.add(current)) {
            if (current == number) {
                throw new IllegalArgumentException("Неправильний керівник: виходить замкнене коло");
            }
            current = managers.get(current);
        }

        if (hireDate.getValue() == null) {
            throw new IllegalArgumentException("Виберіть дату найму");
        }

        Department d = department.getValue();
        if (d != null && d.getDeptno() > 99) {
            throw new IllegalArgumentException(
                    "Таблиця Emp підтримує лише номери підрозділів до 99");
        }

        return new Employee(number,
                Validator.text(name.getText(), "Ім'я", 20, true),
                Validator.text(job.getText(), "Посада", 9, true),
                mgr.getValue(),
                hireDate.getValue(),
                Validator.money(salary.getText(), "Зарплата", true),
                Validator.money(commission.getText(), "Комісійні", false),
                d == null ? null : d.getDeptno());
    }
}