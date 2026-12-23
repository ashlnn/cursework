package ua.cursework.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ua.cursework.db.DatabaseConnection;
import ua.cursework.model.Department;

public class DepartmentDao {

    private final DatabaseConnection db;

    public DepartmentDao(DatabaseConnection db) {
        this.db = db;
    }

    public List<Department> findAll() throws SQLException {
        String sql = "SELECT deptno, dname, loc FROM dept ORDER BY deptno";
        List<Department> list = new ArrayList<>();
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Department(rs.getInt("deptno"),
                        rs.getString("dname"), rs.getString("loc")));
            }
        }
        return list;
    }

    public void insert(Department d) throws SQLException {
        String sql = "INSERT INTO dept (deptno, dname, loc) VALUES (?, ?, ?)";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, d.getDeptno());
            ps.setString(2, d.getName());
            ps.setString(3, d.getLocation());
            ps.executeUpdate();
        }
    }

    public void update(Department d) throws SQLException {
        String sql = "UPDATE dept SET dname = ?, loc = ? WHERE deptno = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, d.getName());
            ps.setString(2, d.getLocation());
            ps.setInt(3, d.getDeptno());
            ps.executeUpdate();
        }
    }

    public void delete(int deptno) throws SQLException {
        String sql = "DELETE FROM dept WHERE deptno = ?";
        try (Connection c = db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, deptno);
            ps.executeUpdate();
        }
    }
}