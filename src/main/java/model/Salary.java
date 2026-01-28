package model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Salary {
    private int id;
    private String employeeId;
    private String fullName;
    private LocalDate monthYear;   
    private BigDecimal baseSalary;
    private float totalHours;
    private float overtime;
    private BigDecimal bonus;
    private BigDecimal deductions;
    private BigDecimal finalSalary;
    private LocalDateTime generatedDate;

    public int getId() { return id; }
    public String getEmployeeId() { return employeeId; }
    public String getFullName() { return fullName; }
    public LocalDate getMonthYear() { return monthYear; }
    public BigDecimal getBaseSalary() { return baseSalary; }
    public float getTotalHours() { return totalHours; }
    public float getOvertime() { return overtime; }
    public BigDecimal getBonus() { return bonus; }
    public BigDecimal getDeductions() { return deductions; }
    public BigDecimal getFinalSalary() { return finalSalary; }
    public LocalDateTime getGeneratedDate() { return generatedDate; }

    public void setId(int id) { this.id = id; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setMonthYear(LocalDate monthYear) { this.monthYear = monthYear; }
    public void setBaseSalary(BigDecimal baseSalary) { this.baseSalary = baseSalary; }
    public void setTotalHours(float totalHours) { this.totalHours = totalHours; }
    public void setOvertime(float overtime) { this.overtime = overtime; }
    public void setBonus(BigDecimal bonus) { this.bonus = bonus; }
    public void setDeductions(BigDecimal deductions) { this.deductions = deductions; }
    public void setFinalSalary(BigDecimal finalSalary) { this.finalSalary = finalSalary; }
    public void setGeneratedDate(LocalDateTime generatedDate) { this.generatedDate = generatedDate; }
}
