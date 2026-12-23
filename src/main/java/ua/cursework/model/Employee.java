package ua.cursework.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Працівник (один рядок таблиці Emp). */
public class Employee {

    private int empno;           // номер працівника
    private String name;         // ім'я (ename)
    private String job;          // посада
    private Integer mgr;         // номер керівника (може бути порожнім)
    private LocalDate hireDate;  // дата прийняття на роботу
    private BigDecimal salary;   // зарплата (sal)
    private BigDecimal commission; // комісійні (comm, можуть бути порожніми)
    private Integer deptno;      // номер підрозділу (може бути порожнім)

    // Порожній конструктор: знадобиться для імпорту з JSON
    public Employee() {
    }

    public Employee(int empno, String name, String job, Integer mgr,
                    LocalDate hireDate, BigDecimal salary,
                    BigDecimal commission, Integer deptno) {
        this.empno = empno;
        this.name = name;
        this.job = job;
        this.mgr = mgr;
        this.hireDate = hireDate;
        this.salary = salary;
        this.commission = commission;
        this.deptno = deptno;
    }

    public int getEmpno() {
        return empno;
    }

    public void setEmpno(int empno) {
        this.empno = empno;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getJob() {
        return job;
    }

    public void setJob(String job) {
        this.job = job;
    }

    public Integer getMgr() {
        return mgr;
    }

    public void setMgr(Integer mgr) {
        this.mgr = mgr;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    public BigDecimal getCommission() {
        return commission;
    }

    public void setCommission(BigDecimal commission) {
        this.commission = commission;
    }

    public Integer getDeptno() {
        return deptno;
    }

    public void setDeptno(Integer deptno) {
        this.deptno = deptno;
    }
}