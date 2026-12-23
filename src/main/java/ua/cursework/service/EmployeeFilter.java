package ua.cursework.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import ua.cursework.model.Employee;

public class EmployeeFilter {

    public enum Sort {
        NONE("Без сортування"),
        ASC("Зарплата: за зростанням"),
        DESC("Зарплата: за спаданням");

        private final String title;

        Sort(String title) {
            this.title = title;
        }

        @Override
        public String toString() {
            return title;
        }
    }

    public List<Employee> apply(List<Employee> source, String name,
                                BigDecimal min, BigDecimal max, Sort sort) {
        String query = name.trim().toLowerCase();
        List<Employee> result = new ArrayList<>();

        for (Employee e : source) {
            boolean nameOk = query.isEmpty()
                    || (e.getName() != null && e.getName().toLowerCase().contains(query));
            BigDecimal salary = e.getSalary();
            boolean minOk = min == null || (salary != null && salary.compareTo(min) >= 0);
            boolean maxOk = max == null || (salary != null && salary.compareTo(max) <= 0);
            if (nameOk && minOk && maxOk) {
                result.add(e);
            }
        }

        if (sort != Sort.NONE) {
            Comparator<BigDecimal> order = sort == Sort.ASC
                    ? Comparator.naturalOrder()
                    : Comparator.reverseOrder();
            result.sort(Comparator.comparing(Employee::getSalary, Comparator.nullsLast(order)));
        }
        return result;
    }
}