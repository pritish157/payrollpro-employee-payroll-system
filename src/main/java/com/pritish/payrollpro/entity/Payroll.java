package com.pritish.payrollpro.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "payrolls",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_employee_payroll_period",
            columnNames = {"employee_id", "payroll_month", "payroll_year"}
        )
    }
)
public class Payroll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "payroll_month", nullable = false)
    private int payrollMonth;

    @Column(name = "payroll_year", nullable = false)
    private int payrollYear;

    @Column(name = "gross_salary", nullable = false)
    private double grossSalary;

    @Column(name = "bonus", nullable = false)
    private double bonus;

    @Column(name = "tax_amount", nullable = false)
    private double taxAmount;

    @Column(name = "pf_amount", nullable = false)
    private double pfAmount;

    @Column(name = "net_salary", nullable = false)
    private double netSalary;

    @Column(name = "generated_at", nullable = false, updatable = false)
    private LocalDateTime generatedAt;

    public Payroll() {
    }

    public Payroll(Employee employee, int payrollMonth, int payrollYear,
                   double grossSalary, double bonus, double taxAmount,
                   double pfAmount, double netSalary) {
        this.employee = employee;
        this.payrollMonth = payrollMonth;
        this.payrollYear = payrollYear;
        this.grossSalary = grossSalary;
        this.bonus = bonus;
        this.taxAmount = taxAmount;
        this.pfAmount = pfAmount;
        this.netSalary = netSalary;
    }

    @PrePersist
    protected void onCreate() {
        if (this.generatedAt == null) {
            this.generatedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public int getPayrollMonth() {
        return payrollMonth;
    }

    public void setPayrollMonth(int payrollMonth) {
        this.payrollMonth = payrollMonth;
    }

    public int getPayrollYear() {
        return payrollYear;
    }

    public void setPayrollYear(int payrollYear) {
        this.payrollYear = payrollYear;
    }

    public double getGrossSalary() {
        return grossSalary;
    }

    public void setGrossSalary(double grossSalary) {
        this.grossSalary = grossSalary;
    }

    public double getBonus() {
        return bonus;
    }

    public void setBonus(double bonus) {
        this.bonus = bonus;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(double taxAmount) {
        this.taxAmount = taxAmount;
    }

    public double getPfAmount() {
        return pfAmount;
    }

    public void setPfAmount(double pfAmount) {
        this.pfAmount = pfAmount;
    }

    public double getNetSalary() {
        return netSalary;
    }

    public void setNetSalary(double netSalary) {
        this.netSalary = netSalary;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }
}
