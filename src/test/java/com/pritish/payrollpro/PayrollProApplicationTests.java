package com.pritish.payrollpro;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pritish.payrollpro.dto.AuthRequest;
import com.pritish.payrollpro.dto.EmployeeRequestDto;
import com.pritish.payrollpro.dto.PayrollGenerateRequest;
import com.pritish.payrollpro.dto.RegisterRequest;
import com.pritish.payrollpro.entity.Role;
import com.pritish.payrollpro.repository.EmployeeRepository;
import com.pritish.payrollpro.repository.PayrollRepository;
import com.pritish.payrollpro.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class PayrollProApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private PayrollRepository payrollRepository;

    private String adminToken;
    private String hrToken;

    @BeforeEach
    void setUp() throws Exception {
        payrollRepository.deleteAll();
        employeeRepository.deleteAll();

        // Login as default admin seeded by InitialDataLoader
        AuthRequest adminLogin = new AuthRequest("admin@payrollpro.com", "Admin@123");
        MvcResult adminResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adminLogin)))
                .andExpect(status().isOk())
                .andReturn();

        adminToken = objectMapper.readTree(adminResult.getResponse().getContentAsString()).get("token").asText();

        // Login as default HR seeded by InitialDataLoader
        AuthRequest hrLogin = new AuthRequest("hr@payrollpro.com", "Hr@123");
        MvcResult hrResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(hrLogin)))
                .andExpect(status().isOk())
                .andReturn();

        hrToken = objectMapper.readTree(hrResult.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    @DisplayName("TEST 1: User registration succeeds and does not expose password")
    void testUserRegistration() throws Exception {
        RegisterRequest request = new RegisterRequest("Sarah Connor", "sarah@payrollpro.com", "Secret@123", Role.HR);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.message", containsString("User registered successfully")))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    @DisplayName("TEST 2: Login returns JWT token")
    void testUserLoginAndJwtReturn() throws Exception {
        AuthRequest loginRequest = new AuthRequest("admin@payrollpro.com", "Admin@123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token", notNullValue()))
                .andExpect(jsonPath("$.role", is("ADMIN")));
    }

    @Test
    @DisplayName("TEST 3: Protected API rejects unauthenticated request with 401 Unauthorized")
    void testProtectedApiRejectsUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("TEST 4: HR/Admin authenticated request can access protected APIs")
    void testAuthorizedAccessWithJwt() throws Exception {
        mockMvc.perform(get("/api/employees")
                        .header("Authorization", "Bearer " + hrToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", is(empty())));
    }

    @Test
    @DisplayName("TEST 5: Create Full-Time Employee with correct fields and DTO response")
    void testCreateFullTimeEmployee() throws Exception {
        EmployeeRequestDto ftDto = new EmployeeRequestDto(
                "EMP-FT-101",
                "Alice Johnson",
                "alice@payrollpro.com",
                "+1-555-0101",
                "FULL_TIME",
                LocalDate.of(2025, 1, 15),
                60000.0,
                5000.0,
                10.0,
                12.0,
                null,
                null
        );

        mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ftDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.employeeId", is("EMP-FT-101")))
                .andExpect(jsonPath("$.employeeType", is("FULL_TIME")))
                .andExpect(jsonPath("$.basicSalary", is(60000.0)))
                .andExpect(jsonPath("$.bonus", is(5000.0)))
                .andExpect(jsonPath("$.active", is(true)));
    }

    @Test
    @DisplayName("TEST 6: Create Part-Time Employee with hourly rate and hours worked")
    void testCreatePartTimeEmployee() throws Exception {
        EmployeeRequestDto ptDto = new EmployeeRequestDto(
                "EMP-PT-201",
                "Bob Smith",
                "bob@payrollpro.com",
                "+1-555-0202",
                "PART_TIME",
                LocalDate.of(2025, 2, 1),
                null,
                200.0,
                null,
                null,
                25.0,
                80
        );

        mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ptDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.employeeId", is("EMP-PT-201")))
                .andExpect(jsonPath("$.employeeType", is("PART_TIME")))
                .andExpect(jsonPath("$.hourlyRate", is(25.0)))
                .andExpect(jsonPath("$.hoursWorked", is(80)));
    }

    @Test
    @DisplayName("TEST 7: Duplicate employee email or employeeId is rejected with 409 Conflict")
    void testDuplicateEmployeeRejected() throws Exception {
        EmployeeRequestDto emp = new EmployeeRequestDto(
                "EMP-FT-301",
                "Carol Danvers",
                "carol@payrollpro.com",
                "+1-555-0301",
                "FULL_TIME",
                LocalDate.now(),
                50000.0,
                0.0,
                10.0,
                10.0,
                null,
                null
        );

        // First creation succeeds
        mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emp)))
                .andExpect(status().isCreated());

        // Duplicate employeeId attempt fails with 409
        EmployeeRequestDto duplicateId = new EmployeeRequestDto(
                "EMP-FT-301",
                "Carol Duplicate",
                "different@payrollpro.com",
                "+1-555-9999",
                "FULL_TIME",
                LocalDate.now(),
                50000.0,
                0.0,
                10.0,
                10.0,
                null,
                null
        );

        mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateId)))
                .andExpect(status().isConflict());

        // Duplicate email attempt fails with 409
        EmployeeRequestDto duplicateEmail = new EmployeeRequestDto(
                "EMP-FT-302",
                "Another Carol",
                "carol@payrollpro.com",
                "+1-555-9998",
                "FULL_TIME",
                LocalDate.now(),
                50000.0,
                0.0,
                10.0,
                10.0,
                null,
                null
        );

        mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateEmail)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("TEST 8: Full-Time payroll calculation is exact (Gross = Basic + Bonus, Tax = Gross * TaxPct / 100, PF = Basic * PFPct / 100, Net = Gross - Tax - PF)")
    void testFullTimePayrollCalculation() throws Exception {
        // Basic: 50000, Bonus: 5000 -> Gross = 55000
        // Tax (10%): 55000 * 0.10 = 5500
        // PF (12% of Basic): 50000 * 0.12 = 6000
        // Net: 55000 - 5500 - 6000 = 43500
        EmployeeRequestDto ftDto = new EmployeeRequestDto(
                "EMP-FT-401",
                "David Miller",
                "david@payrollpro.com",
                "+1-555-0401",
                "FULL_TIME",
                LocalDate.now(),
                50000.0,
                5000.0,
                10.0,
                12.0,
                null,
                null
        );

        MvcResult empResult = mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ftDto)))
                .andExpect(status().isCreated())
                .andReturn();

        Long empDbId = objectMapper.readTree(empResult.getResponse().getContentAsString()).get("id").asLong();

        PayrollGenerateRequest genRequest = new PayrollGenerateRequest(empDbId, 8, 2026);

        mockMvc.perform(post("/api/payrolls/generate")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(genRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeId", is("EMP-FT-401")))
                .andExpect(jsonPath("$.payrollMonth", is(8)))
                .andExpect(jsonPath("$.payrollYear", is(2026)))
                .andExpect(jsonPath("$.grossSalary", is(55000.0)))
                .andExpect(jsonPath("$.taxAmount", is(5500.0)))
                .andExpect(jsonPath("$.pfAmount", is(6000.0)))
                .andExpect(jsonPath("$.netSalary", is(43500.0)));
    }

    @Test
    @DisplayName("TEST 9: Part-Time payroll calculation is exact (Gross = HourlyRate * HoursWorked, Tax = 0, PF = 0, Net = Gross + Bonus)")
    void testPartTimePayrollCalculation() throws Exception {
        // HourlyRate: 30, HoursWorked: 40 -> Gross = 1200
        // Bonus: 150 -> Net = 1200 + 150 = 1350
        EmployeeRequestDto ptDto = new EmployeeRequestDto(
                "EMP-PT-501",
                "Emma Watson",
                "emma@payrollpro.com",
                "+1-555-0501",
                "PART_TIME",
                LocalDate.now(),
                null,
                150.0,
                null,
                null,
                30.0,
                40
        );

        MvcResult empResult = mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ptDto)))
                .andExpect(status().isCreated())
                .andReturn();

        Long empDbId = objectMapper.readTree(empResult.getResponse().getContentAsString()).get("id").asLong();

        PayrollGenerateRequest genRequest = new PayrollGenerateRequest(empDbId, 8, 2026);

        mockMvc.perform(post("/api/payrolls/generate")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(genRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeId", is("EMP-PT-501")))
                .andExpect(jsonPath("$.grossSalary", is(1200.0)))
                .andExpect(jsonPath("$.bonus", is(150.0)))
                .andExpect(jsonPath("$.taxAmount", is(0.0)))
                .andExpect(jsonPath("$.pfAmount", is(0.0)))
                .andExpect(jsonPath("$.netSalary", is(1350.0)));
    }

    @Test
    @DisplayName("TEST 10: Duplicate payroll generation for same employee + month + year is rejected with 409 Conflict")
    void testDuplicatePayrollRejected() throws Exception {
        EmployeeRequestDto ftDto = new EmployeeRequestDto(
                "EMP-FT-601",
                "Frank Castle",
                "frank@payrollpro.com",
                "+1-555-0601",
                "FULL_TIME",
                LocalDate.now(),
                40000.0,
                0.0,
                5.0,
                10.0,
                null,
                null
        );

        MvcResult empResult = mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ftDto)))
                .andExpect(status().isCreated())
                .andReturn();

        Long empDbId = objectMapper.readTree(empResult.getResponse().getContentAsString()).get("id").asLong();

        PayrollGenerateRequest genRequest = new PayrollGenerateRequest(empDbId, 8, 2026);

        // First generation succeeds
        mockMvc.perform(post("/api/payrolls/generate")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(genRequest)))
                .andExpect(status().isCreated());

        // Duplicate generation for same period returns 409 Conflict
        mockMvc.perform(post("/api/payrolls/generate")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(genRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message", containsString("already been generated")));
    }

    @Test
    @DisplayName("TEST 11: Payroll history and period records can be retrieved by employee")
    void testPayrollHistoryRetrieval() throws Exception {
        EmployeeRequestDto ftDto = new EmployeeRequestDto(
                "EMP-FT-701",
                "Grace Hopper",
                "grace@payrollpro.com",
                "+1-555-0701",
                "FULL_TIME",
                LocalDate.now(),
                70000.0,
                2000.0,
                15.0,
                12.0,
                null,
                null
        );

        MvcResult empResult = mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ftDto)))
                .andExpect(status().isCreated())
                .andReturn();

        Long empDbId = objectMapper.readTree(empResult.getResponse().getContentAsString()).get("id").asLong();

        // Generate for Month 7
        mockMvc.perform(post("/api/payrolls/generate")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PayrollGenerateRequest(empDbId, 7, 2026))))
                .andExpect(status().isCreated());

        // Generate for Month 8
        mockMvc.perform(post("/api/payrolls/generate")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PayrollGenerateRequest(empDbId, 8, 2026))))
                .andExpect(status().isCreated());

        // Fetch payroll history for employee
        mockMvc.perform(get("/api/payrolls/employee/" + empDbId)
                        .header("Authorization", "Bearer " + hrToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        // Fetch specific period
        mockMvc.perform(get("/api/payrolls/employee/" + empDbId + "/month/8/year/2026")
                        .header("Authorization", "Bearer " + hrToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.payrollMonth", is(8)))
                .andExpect(jsonPath("$.payrollYear", is(2026)));
    }
}
