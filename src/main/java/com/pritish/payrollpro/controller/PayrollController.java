package com.pritish.payrollpro.controller;

import com.pritish.payrollpro.dto.PayrollGenerateRequest;
import com.pritish.payrollpro.dto.PayrollResponseDto;
import com.pritish.payrollpro.service.PayrollService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payrolls")
public class PayrollController {

    private final PayrollService payrollService;

    public PayrollController(PayrollService payrollService) {
        this.payrollService = payrollService;
    }

    @PostMapping("/generate")
    public ResponseEntity<PayrollResponseDto> generatePayroll(@Valid @RequestBody PayrollGenerateRequest request) {
        PayrollResponseDto response = payrollService.generatePayroll(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<PayrollResponseDto>> getAllPayrolls() {
        List<PayrollResponseDto> payrolls = payrollService.getAllPayrolls();
        return ResponseEntity.ok(payrolls);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PayrollResponseDto> getPayrollById(@PathVariable Long id) {
        PayrollResponseDto payroll = payrollService.getPayrollById(id);
        return ResponseEntity.ok(payroll);
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<PayrollResponseDto>> getPayrollHistoryByEmployee(@PathVariable String employeeId) {
        List<PayrollResponseDto> history = payrollService.getPayrollHistoryByEmployeeId(employeeId);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/employee/{employeeId}/month/{month}/year/{year}")
    public ResponseEntity<PayrollResponseDto> getPayrollByPeriod(@PathVariable String employeeId,
                                                                 @PathVariable int month,
                                                                 @PathVariable int year) {
        PayrollResponseDto payroll = payrollService.getPayrollByEmployeeAndPeriod(employeeId, month, year);
        return ResponseEntity.ok(payroll);
    }

    @GetMapping("/month/{month}/year/{year}")
    public ResponseEntity<List<PayrollResponseDto>> getPayrollsByMonthAndYear(@PathVariable int month,
                                                                             @PathVariable int year) {
        List<PayrollResponseDto> payrolls = payrollService.getPayrollsByMonthAndYear(month, year);
        return ResponseEntity.ok(payrolls);
    }
}
