package com.pritish.payrollpro.service;

import com.pritish.payrollpro.dto.PayrollGenerateRequest;
import com.pritish.payrollpro.dto.PayrollResponseDto;
import com.pritish.payrollpro.entity.Employee;
import com.pritish.payrollpro.entity.Payroll;
import com.pritish.payrollpro.exception.EmployeeNotFoundException;
import com.pritish.payrollpro.exception.PayrollAlreadyExistsException;
import com.pritish.payrollpro.repository.EmployeeRepository;
import com.pritish.payrollpro.repository.PayrollRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PayrollService {

    private final PayrollRepository payrollRepository;
    private final EmployeeRepository employeeRepository;

    public PayrollService(PayrollRepository payrollRepository, EmployeeRepository employeeRepository) {
        this.payrollRepository = payrollRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public PayrollResponseDto generatePayroll(PayrollGenerateRequest request) {
        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with ID: " + request.getEmployeeId()));

        if (!employee.isActive()) {
            throw new IllegalArgumentException("Cannot generate payroll for deactivated employee: " + employee.getName());
        }

        if (payrollRepository.existsByEmployeeIdAndPayrollMonthAndPayrollYear(
                employee.getId(), request.getMonth(), request.getYear())) {
            throw new PayrollAlreadyExistsException("Payroll has already been generated for employee '"
                    + employee.getEmployeeId() + "' for period " + request.getMonth() + "/" + request.getYear());
        }

        // Practical polymorphism: calculates salary, deductions, and net compensation dynamically
        Payroll payroll = employee.calculatePayroll(request.getMonth(), request.getYear());
        Payroll savedPayroll = payrollRepository.save(payroll);

        return mapToDto(savedPayroll);
    }

    public List<PayrollResponseDto> getAllPayrolls() {
        return payrollRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public PayrollResponseDto getPayrollById(Long id) {
        Payroll payroll = payrollRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Payroll record not found with ID: " + id));
        return mapToDto(payroll);
    }

    public List<PayrollResponseDto> getPayrollHistoryByEmployeeId(String employeeIdentifier) {
        // Support either DB Long id or business employeeId string
        try {
            Long dbId = Long.parseLong(employeeIdentifier);
            List<Payroll> list = payrollRepository.findByEmployeeId(dbId);
            if (!list.isEmpty()) {
                return list.stream().map(this::mapToDto).collect(Collectors.toList());
            }
        } catch (NumberFormatException ignored) {
        }

        return payrollRepository.findByEmployeeEmployeeId(employeeIdentifier).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public PayrollResponseDto getPayrollByEmployeeAndPeriod(String employeeIdentifier, int month, int year) {
        Employee employee;
        try {
            Long dbId = Long.parseLong(employeeIdentifier);
            employee = employeeRepository.findById(dbId)
                    .orElseGet(() -> employeeRepository.findByEmployeeId(employeeIdentifier)
                            .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with identifier: " + employeeIdentifier)));
        } catch (NumberFormatException e) {
            employee = employeeRepository.findByEmployeeId(employeeIdentifier)
                    .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with identifier: " + employeeIdentifier));
        }

        Payroll payroll = payrollRepository.findByEmployeeIdAndPayrollMonthAndPayrollYear(employee.getId(), month, year)
                .orElseThrow(() -> new IllegalArgumentException("No payroll record found for employee " + employeeIdentifier
                        + " for period " + month + "/" + year));

        return mapToDto(payroll);
    }

    public List<PayrollResponseDto> getPayrollsByMonthAndYear(int month, int year) {
        return payrollRepository.findByPayrollMonthAndPayrollYear(month, year).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public PayrollResponseDto mapToDto(Payroll payroll) {
        PayrollResponseDto dto = new PayrollResponseDto();
        dto.setId(payroll.getId());
        dto.setEmployeeDbId(payroll.getEmployee().getId());
        dto.setEmployeeId(payroll.getEmployee().getEmployeeId());
        dto.setEmployeeName(payroll.getEmployee().getName());
        dto.setEmployeeType(payroll.getEmployee().getEmployeeType());
        dto.setPayrollMonth(payroll.getPayrollMonth());
        dto.setPayrollYear(payroll.getPayrollYear());
        dto.setGrossSalary(payroll.getGrossSalary());
        dto.setBonus(payroll.getBonus());
        dto.setTaxAmount(payroll.getTaxAmount());
        dto.setPfAmount(payroll.getPfAmount());
        dto.setNetSalary(payroll.getNetSalary());
        dto.setGeneratedAt(payroll.getGeneratedAt());
        return dto;
    }
}
