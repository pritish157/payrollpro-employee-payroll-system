package com.pritish.payrollpro.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("FULL_TIME")
public class FullTimeEmployee extends Employee {

    @Column(name = "basic_salary")
    private double basicSalary;

    @Column(name = "bonus")
    private double bonus;

    @Column(name = "tax_percentage")
    private double taxPercentage;

    @Column(name = "pf_percentage")
    private double pfPercentage;

    public FullTimeEmployee() {
        super();
    }

    public FullTimeEmployee(String employeeId, String name, String email, String phone,
                            LocalDate joiningDate, double basicSalary, double bonus,
                            double taxPercentage, double pfPercentage) {
        super(employeeId, name, email, phone, joiningDate);
        this.basicSalary = basicSalary;
        this.bonus = bonus;
        this.taxPercentage = taxPercentage;
        this.pfPercentage = pfPercentage;
    }

    @Override
    public Payroll calculatePayroll(int month, int year) {
        double grossSalary = this.basicSalary + this.bonus;
        double taxAmount = (grossSalary * this.taxPercentage) / 100.0;
        double pfAmount = (this.basicSalary * this.pfPercentage) / 100.0;
        double netSalary = grossSalary - taxAmount - pfAmount;

        return new Payroll(this, month, year, grossSalary, this.bonus, taxAmount, pfAmount, netSalary);
    }

    @Override
    public String getEmployeeType() {
        return "FULL_TIME";
    }

    public double getBasicSalary() {
        return basicSalary;
    }

    public void setBasicSalary(double basicSalary) {
        this.basicSalary = basicSalary;
    }

    public double getBonus() {
        return bonus;
    }

    public void setBonus(double bonus) {
        this.bonus = bonus;
    }

    public double getTaxPercentage() {
        return taxPercentage;
    }

    public void setTaxPercentage(double taxPercentage) {
        this.taxPercentage = taxPercentage;
    }

    public double getPfPercentage() {
        return pfPercentage;
    }

    public void setPfPercentage(double pfPercentage) {
        this.pfPercentage = pfPercentage;
    }
}
