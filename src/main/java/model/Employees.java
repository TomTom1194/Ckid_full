package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Employees {

    protected String employeeId;
    protected String fullName;
    protected String imagePath;
    protected String role;
    protected String phone;
    protected String email;
    protected LocalDate hireDate;
    protected BigDecimal salary;
    protected String status;
    protected String user;
    protected String password;

    public Employees() {
    }

    // ===== FULL (ADD / UPDATE) =====
    public Employees(
            String employeeId,
            String fullName,
            String imagePath,
            String role,
            String phone,
            String email,
            LocalDate hireDate,
            BigDecimal salary,
            String status,
            String user,
            String password
    ) {
        this.employeeId = employeeId;
        this.fullName = fullName;
        this.imagePath = imagePath;
        this.role = role;
        this.phone = phone;
        this.email = email;
        this.hireDate = hireDate;
        this.salary = salary;
        this.status = status;
        this.user = user;
        this.password = password;
    }

    // ===== LOGIN / WORKING TIME =====
    public Employees(
            String employeeId,
            String fullName,
            String role,
            String phone,
            String email,
            LocalDate hireDate,
            BigDecimal salary,
            String status
    ) {
        this.employeeId = employeeId;
        this.fullName = fullName;
        this.role = role;
        this.phone = phone;
        this.email = email;
        this.hireDate = hireDate;
        this.salary = salary;
        this.status = status;
    }

    // ===== GETTER =====
    public String getEmployeeId() {
        return employeeId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getRole() {
        return role;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public String getStatus() {
        return status;
    }

    public String getUser() {
        return user;
    }

    public String getPassword() {
        return password;
    }

    // ===== SETTER (đang dùng) =====
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setPassword(String password) {
        this.password = password;
    }
    // ===== SETTER (bổ sung) =====

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setUser(String user) {
        this.user = user;
    }

}
