package ua.cursework.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import ua.cursework.db.DatabaseConnection;
import ua.cursework.model.Employee;

public class EmployeeDao {

    private final DatabaseConnection db;

    public EmployeeDao(DatabaseConnection db) {
        this.db = db;
    }

    public List<Employee> findAll() throws SQLException {
        String sql = "SELECT * FROM emp ORDER BY empno";
        List<Employee> list = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Employee(
                        rs.getInt("empno"),
                        rs.getString("ename"),
                        rs.getString("job"),
                        toInteger(rs.getBigDecimal("mgr")),
                        rs.getObject("hiredate", LocalDate.class),
                        rs.getBigDecimal("sal"),
                        rs.getBigDecimal("comm"),
                        toInteger(rs.getBigDecimal("deptno"))));
            }
        }
        return list;
    }

    public void insert(Employee e) throws SQLException {
        String sql = "INSERT INTO emp (ename, job, mgr, hiredate, sal, comm, deptno, empno) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        save(sql, e);
    }

    public void update(Employee e) throws SQLException {
        String sql = "UPDATE emp SET ename = ?, job = ?, mgr = ?, hiredate = ?, "
                + "sal = ?, comm = ?, deptno = ? WHERE empno = ?";
        save(sql, e);
    }

    public void delete(int empno) throws SQLException {
        String sql = "DELETE FROM emp WHERE empno = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, empno);
            ps.executeUpdate();
        }
    }

    /** Чи є в цього працівника підлеглі. */
    public boolean hasSubordinates(int empno) throws SQLException {
        String sql = "SELECT 1 FROM emp WHERE mgr = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, empno);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // insert та update мають однаковий порядок параметрів
    private void save(String sql, Employee e) throws SQLException {
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, e.getName());
            ps.setString(2, e.getJob());
            ps.setObject(3, e.getMgr(), Types.NUMERIC);
            ps.setObject(4, e.getHireDate(), Types.DATE);
            ps.setBigDecimal(5, e.getSalary());
            ps.setBigDecimal(6, e.getCommission());
            ps.setObject(7, e.getDeptno(), Types.NUMERIC);
            ps.setInt(8, e.getEmpno());
            ps.executeUpdate();
        }
    }

    private Integer toInteger(BigDecimal value) {
        return value == null ? null : value.intValue();
    }
}