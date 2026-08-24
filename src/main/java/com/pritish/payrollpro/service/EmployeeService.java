package com.pritish.payrollpro.service;

import com.pritish.payrollpro.dto.EmployeeRequestDto;
import com.pritish.payrollpro.dto.EmployeeResponseDto;
import com.pritish.payrollpro.entity.Employee;
import com.pritish.payrollpro.entity.FullTimeEmployee;
import com.pritish.payrollpro.entity.PartTimeEmployee;
import com.pritish.payrollpro.exception.EmployeeNotFoundException;
import com.pritish.payrollpro.exception.ResourceAlreadyExistsException;
import com.pritish.payrollpro.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public EmployeeResponseDto createEmployee(EmployeeRequestDto dto) {
        if (employeeRepository.existsByEmployeeId(dto.getEmployeeId())) {
            throw new ResourceAlreadyExistsException("Employee with employeeId '" + dto.getEmployeeId() + "' already exists");
        }
        if (employeeRepository.existsByEmail(dto.getEmail())) {
            throw new ResourceAlreadyExistsException("Employee with email '" + dto.getEmail() + "' already exists");
        }

        LocalDate joiningDate = dto.getJoiningDate() != null ? dto.getJoiningDate() : LocalDate.now();
        Employee employee;

        if ("FULL_TIME".equalsIgnoreCase(dto.getEmployeeType())) {
            double basicSalary = dto.getBasicSalary() != null ? dto.getBasicSalary() : 0.0;
            double bonus = dto.getBonus() != null ? dto.getBonus() : 0.0;
            double taxPct = dto.getTaxPercentage() != null ? dto.getTaxPercentage() : 0.0;
            double pfPct = dto.getPfPercentage() != null ? dto.getPfPercentage() : 0.0;

            employee = new FullTimeEmployee(
                    dto.getEmployeeId(),
                    dto.getName(),
                    dto.getEmail(),
                    dto.getPhone(),
                    joiningDate,
                    basicSalary,
                    bonus,
                    taxPct,
                    pfPct
            );
        } else if ("PART_TIME".equalsIgnoreCase(dto.getEmployeeType())) {
            double hourlyRate = dto.getHourlyRate() != null ? dto.getHourlyRate() : 0.0;
            int hoursWorked = dto.getHoursWorked() != null ? dto.getHoursWorked() : 0;
            double bonus = dto.getBonus() != null ? dto.getBonus() : 0.0;

            employee = new PartTimeEmployee(
                    dto.getEmployeeId(),
                    dto.getName(),
                    dto.getEmail(),
                    dto.getPhone(),
                    joiningDate,
                    hourlyRate,
                    hoursWorked,
                    bonus
            );
        } else {
            throw new IllegalArgumentException("Invalid employee type: " + dto.getEmployeeType() + ". Must be FULL_TIME or PART_TIME.");
        }

        Employee saved = employeeRepository.save(employee);
        return mapToDto(saved);
    }

    public EmployeeResponseDto getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with ID: " + id));
        return mapToDto(employee);
    }

    public EmployeeResponseDto getEmployeeByEmployeeId(String employeeId) {
        Employee employee = employeeRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with Employee ID: " + employeeId));
        return mapToDto(employee);
    }

    public List<EmployeeResponseDto> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<EmployeeResponseDto> searchEmployeesByName(String name) {
        return employeeRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public EmployeeResponseDto updateEmployee(Long id, EmployeeRequestDto dto) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with ID: " + id));

        // Validate email uniqueness if changing
        if (!employee.getEmail().equalsIgnoreCase(dto.getEmail()) && employeeRepository.existsByEmail(dto.getEmail())) {
            throw new ResourceAlreadyExistsException("Email '" + dto.getEmail() + "' is already in use");
        }

        employee.setName(dto.getName());
        employee.setEmail(dto.getEmail());
        employee.setPhone(dto.getPhone());
        if (dto.getJoiningDate() != null) {
            employee.setJoiningDate(dto.getJoiningDate());
        }

        if (employee instanceof FullTimeEmployee fullTime) {
            if (dto.getBasicSalary() != null) fullTime.setBasicSalary(dto.getBasicSalary());
            if (dto.getBonus() != null) fullTime.setBonus(dto.getBonus());
            if (dto.getTaxPercentage() != null) fullTime.setTaxPercentage(dto.getTaxPercentage());
            if (dto.getPfPercentage() != null) fullTime.setPfPercentage(dto.getPfPercentage());
        } else if (employee instanceof PartTimeEmployee partTime) {
            if (dto.getHourlyRate() != null) partTime.setHourlyRate(dto.getHourlyRate());
            if (dto.getHoursWorked() != null) partTime.setHoursWorked(dto.getHoursWorked());
            if (dto.getBonus() != null) partTime.setBonus(dto.getBonus());
        }

        Employee updated = employeeRepository.save(employee);
        return mapToDto(updated);
    }

    @Transactional
    public EmployeeResponseDto toggleActiveStatus(Long id, boolean active) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with ID: " + id));
        employee.setActive(active);
        Employee updated = employeeRepository.save(employee);
        return mapToDto(updated);
    }

    @Transactional
    public void deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException("Employee not found with ID: " + id);
        }
        employeeRepository.deleteById(id);
    }

    public Employee getEmployeeEntity(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with ID: " + id));
    }

    public EmployeeResponseDto mapToDto(Employee employee) {
        EmployeeResponseDto dto = new EmployeeResponseDto();
        dto.setId(employee.getId());
        dto.setEmployeeId(employee.getEmployeeId());
        dto.setName(employee.getName());
        dto.setEmail(employee.getEmail());
        dto.setPhone(employee.getPhone());
        dto.setJoiningDate(employee.getJoiningDate());
        dto.setActive(employee.isActive());
        dto.setEmployeeType(employee.getEmployeeType());

        if (employee instanceof FullTimeEmployee ft) {
            dto.setBasicSalary(ft.getBasicSalary());
            dto.setBonus(ft.getBonus());
            dto.setTaxPercentage(ft.getTaxPercentage());
            dto.setPfPercentage(ft.getPfPercentage());
            dto.setEstimatedSalary(ft.calculatePayroll(LocalDate.now().getMonthValue(), LocalDate.now().getYear()).getNetSalary());
        } else if (employee instanceof PartTimeEmployee pt) {
            dto.setHourlyRate(pt.getHourlyRate());
            dto.setHoursWorked(pt.getHoursWorked());
            dto.setBonus(pt.getBonus());
            dto.setEstimatedSalary(pt.calculatePayroll(LocalDate.now().getMonthValue(), LocalDate.now().getYear()).getNetSalary());
        }

        return dto;
    }
}
