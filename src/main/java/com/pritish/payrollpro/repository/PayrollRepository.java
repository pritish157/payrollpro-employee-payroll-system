package com.pritish.payrollpro.repository;

import com.pritish.payrollpro.entity.Payroll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PayrollRepository extends JpaRepository<Payroll, Long> {
    List<Payroll> findByEmployeeId(Long employeeId);
    List<Payroll> findByEmployeeEmployeeId(String employeeId);
    Optional<Payroll> findByEmployeeIdAndPayrollMonthAndPayrollYear(Long employeeId, int payrollMonth, int payrollYear);
    boolean existsByEmployeeIdAndPayrollMonthAndPayrollYear(Long employeeId, int payrollMonth, int payrollYear);
    List<Payroll> findByPayrollMonthAndPayrollYear(int payrollMonth, int payrollYear);
}
