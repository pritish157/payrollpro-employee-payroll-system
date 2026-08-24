# PayrollPro — Employee Payroll Management System

PayrollPro is a production-ready, beginner-friendly **Spring Boot REST API** for managing employee compensation, tax deductions, provident funds (PF), and monthly payroll records.

Built with **Spring Boot 3**, **Spring Data JPA**, **Spring Security (JWT)**, and **MySQL**, the project demonstrates practical **Object-Oriented Programming (OOP)** concepts (Abstraction, Encapsulation, Inheritance, and Polymorphism).

---

## 🌟 Key Features

- **🔐 Authentication & Role-Based Access Control**:
  - Secure user registration and login with **BCrypt** password hashing and stateless **JWT** tokens.
  - Roles supported: `ADMIN` and `HR`.
  - Automatic seeding of initial Admin (`admin@payrollpro.com` / `Admin@123`) and HR (`hr@payrollpro.com` / `Hr@123`) users on first boot.

- **👥 Employee Management**:
  - Full CRUD operations with search and active/inactive status toggles.
  - Polymorphic model supporting **Full-Time** (salaried with deductions) and **Part-Time** (hourly wage) employees.
  - Comprehensive field validations (unique emails, unique business IDs, non-negative numbers).

- **💰 Payroll Generation & Calculations**:
  - **Polymorphic Calculation Engine**:
    - **Full-Time**: $\text{Gross} = \text{Basic} + \text{Bonus}$, $\text{Tax} = \text{Gross} \times \frac{\text{Tax\%}}{100}$, $\text{PF} = \text{Basic} \times \frac{\text{PF\%}}{100}$, $\text{Net} = \text{Gross} - \text{Tax} - \text{PF}$.
    - **Part-Time**: $\text{Gross} = \text{Hourly Rate} \times \text{Hours Worked}$, $\text{Net} = \text{Gross} + \text{Bonus}$.
  - Duplicate payroll prevention per employee/month/year.
  - Employee payroll history tracking and month-specific reporting.

- **🗄️ Persistence via Spring Data JPA**:
  - Efficient single-table inheritance mapping (`@Inheritance(strategy = InheritanceType.SINGLE_TABLE)`).
  - MySQL database persistence.

---

## 🏗️ Architecture & OOP Concepts

```
com.pritish.payrollpro
├── config            # Security & JWT filter chain configuration
├── controller        # REST Controllers (Auth, Employee, Payroll)
├── dto               # Validated Request and Response DTOs
├── entity            # JPA Entities (User, Employee, FullTimeEmployee, PartTimeEmployee, Payroll)
├── exception         # Global exception handling & custom domain exceptions
├── repository        # Spring Data JPA Repositories
├── security          # UserDetailsService, JWT generation & verification
└── service           # Core business logic & automatic initial data loader
```

### OOP in Action:
1. **Abstraction**: [`Employee`](src/main/java/com/pritish/payrollpro/entity/Employee.java) base class defines the abstract method `calculatePayroll(int month, int year)`.
2. **Encapsulation**: Entity fields are `private` and manipulated through getters, setters, and business methods. External exposure is strictly limited to DTOs.
3. **Inheritance**: [`FullTimeEmployee`](src/main/java/com/pritish/payrollpro/entity/FullTimeEmployee.java) and [`PartTimeEmployee`](src/main/java/com/pritish/payrollpro/entity/PartTimeEmployee.java) inherit standard employee fields (`name`, `email`, `phone`, `joiningDate`, etc.) and add specialized compensation attributes.
4. **Polymorphism**: [`PayrollService`](src/main/java/com/pritish/payrollpro/service/PayrollService.java) executes `employee.calculatePayroll(...)` dynamically without `instanceof` or `if-else` type-checking.

---

## 🚀 Getting Started

### Prerequisites
- **Java 21** or later
- **Maven 3.8+**
- **MySQL 8.0+**

### 1. Database Setup
Create a MySQL database (or let Hibernate create it automatically):
```sql
CREATE DATABASE IF NOT EXISTS payroll_db;
```

### 2. Configure Database Credentials
Edit `src/main/resources/application.properties` (or pass environment variables):
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/payroll_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```

### 3. Build and Run
```bash
# Run tests
mvn clean test

# Run application
mvn spring-boot:run
```
The server will start at `http://localhost:8080`.

---

## 📡 REST API Reference

### 🔐 Authentication (`/api/auth`)
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/auth/register` | Register a new user |
| `POST` | `/api/auth/login` | Login and obtain JWT Bearer token |

### 👥 Employee Management (`/api/employees`)
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/employees` | Create full-time or part-time employee |
| `GET` | `/api/employees` | List all employees |
| `GET` | `/api/employees/{id}` | Get employee by database ID |
| `GET` | `/api/employees/code/{employeeId}` | Get employee by business ID (e.g. `EMP-FT-101`) |
| `GET` | `/api/employees/search?name={name}` | Search employees by name |
| `PUT` | `/api/employees/{id}` | Update employee details |
| `PATCH` | `/api/employees/{id}/status?active={true|false}` | Activate or deactivate employee |
| `DELETE` | `/api/employees/{id}` | Delete employee |

### 💵 Payroll Operations (`/api/payrolls`)
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/payrolls/generate` | Generate monthly payroll record |
| `GET` | `/api/payrolls` | Retrieve all payroll records |
| `GET` | `/api/payrolls/{id}` | Retrieve payroll record by ID |
| `GET` | `/api/payrolls/employee/{employeeId}` | Get full payroll history for employee |
| `GET` | `/api/payrolls/employee/{employeeId}/month/{m}/year/{y}` | Get payroll for a specific month/year |
| `GET` | `/api/payrolls/month/{m}/year/{y}` | Get all payrolls for a given month/year |

---

## 🧪 Testing

Execute the automated integration test suite:
```bash
mvn test
```
All 11 required integration tests covering Authentication, Authorization, CRUD, Polymorphic Salary Calculations, Duplicate Prevention, and Payroll Period lookups will run against an in-memory H2 database.
