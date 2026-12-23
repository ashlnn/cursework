package ua.cursework.model;

/** Підрозділ (один рядок таблиці Dept). */
public class Department {

    private int deptno;       // номер підрозділу
    private String name;      // назва (стовпець dname)
    private String location;  // місто (стовпець loc)

    // Порожній конструктор: знадобиться для імпорту з JSON
    public Department() {
    }

    public Department(int deptno, String name, String location) {
        this.deptno = deptno;
        this.name = name;
        this.location = location;
    }

    public int getDeptno() {
        return deptno;
    }

    public void setDeptno(int deptno) {
        this.deptno = deptno;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    // Так підрозділ виглядатиме у випадаючому списку
    @Override
    public String toString() {
        return deptno + " - " + name;
    }
}