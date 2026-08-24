package com.pritish.payrollpro.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class EmployeeRequestDto {

    @NotBlank(message = "Employee ID is required")
    private String employeeId;

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Phone is required")
    private String phone;

    @NotBlank(message = "Employee type is required (FULL_TIME or PART_TIME)")
    private String employeeType;

    private LocalDate joiningDate;

    // Full-Time specific fields
    @PositiveOrZero(message = "Basic salary must be greater than or equal to zero")
    private Double basicSalary;

    @PositiveOrZero(message = "Bonus cannot be negative")
    private Double bonus;

    @Min(value = 0, message = "Tax percentage cannot be less than 0")
    @Max(value = 100, message = "Tax percentage cannot exceed 100")
    private Double taxPercentage;

    @Min(value = 0, message = "PF percentage cannot be less than 0")
    @Max(value = 100, message = "PF percentage cannot exceed 100")
    private Double pfPercentage;

    // Part-Time specific fields
    @PositiveOrZero(message = "Hourly rate must be greater than or equal to zero")
    private Double hourlyRate;

    @PositiveOrZero(message = "Hours worked cannot be negative")
    private Integer hoursWorked;

    public EmployeeRequestDto() {
    }

    public EmployeeRequestDto(String employeeId, String name, String email, String phone,
                              String employeeType, LocalDate joiningDate, Double basicSalary,
                              Double bonus, Double taxPercentage, Double pfPercentage,
                              Double hourlyRate, Integer hoursWorked) {
        this.employeeId = employeeId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.employeeType = employeeType;
        this.joiningDate = joiningDate;
        this.basicSalary = basicSalary;
        this.bonus = bonus;
        this.taxPercentage = taxPercentage;
        this.pfPercentage = pfPercentage;
        this.hourlyRate = hourlyRate;
        this.hoursWorked = hoursWorked;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmployeeType() {
        return employeeType;
    }

    public void setEmployeeType(String employeeType) {
        this.employeeType = employeeType;
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }

    public Double getBasicSalary() {
        return basicSalary;
    }

    public void setBasicSalary(Double basicSalary) {
        this.basicSalary = basicSalary;
    }

    public Double getBonus() {
        return bonus;
    }

    public void setBonus(Double bonus) {
        this.bonus = bonus;
    }

    public Double getTaxPercentage() {
        return taxPercentage;
    }

    public void setTaxPercentage(Double taxPercentage) {
        this.taxPercentage = taxPercentage;
    }

    public Double getPfPercentage() {
        return pfPercentage;
    }

    public void setPfPercentage(Double pfPercentage) {
        this.pfPercentage = pfPercentage;
    }

    public Double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(Double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }

    public Integer getHoursWorked() {
        return hoursWorked;
    }

    public void setHoursWorked(Integer hoursWorked) {
        this.hoursWorked = hoursWorked;
    }
}
