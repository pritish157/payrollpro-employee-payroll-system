package com.pritish.payrollpro.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDate;

@Entity
@DiscriminatorValue("PART_TIME")
public class PartTimeEmployee extends Employee {

    @Column(name = "hourly_rate")
    private double hourlyRate;

    @Column(name = "hours_worked")
    private int hoursWorked;

    @Column(name = "bonus")
    private double bonus;

    public PartTimeEmployee() {
        super();
    }

    public PartTimeEmployee(String employeeId, String name, String email, String phone,
                            LocalDate joiningDate, double hourlyRate, int hoursWorked, double bonus) {
        super(employeeId, name, email, phone, joiningDate);
        this.hourlyRate = hourlyRate;
        this.hoursWorked = hoursWorked;
        this.bonus = bonus;
    }

    @Override
    public Payroll calculatePayroll(int month, int year) {
        double grossSalary = this.hourlyRate * this.hoursWorked;
        double taxAmount = 0.0;
        double pfAmount = 0.0;
        double netSalary = grossSalary + this.bonus;

        return new Payroll(this, month, year, grossSalary, this.bonus, taxAmount, pfAmount, netSalary);
    }

    @Override
    public String getEmployeeType() {
        return "PART_TIME";
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public int getHoursWorked() {
        return hoursWorked;
    }

    public void setHoursWorked(int hoursWorked) {
        this.hoursWorked = hoursWorked;
    }

    public double getBonus() {
        return bonus;
    }

    public void setBonus(double bonus) {
        this.bonus = bonus;
    }
}
