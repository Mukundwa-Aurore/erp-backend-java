# Rwanda Government ERP - Step-by-Step Installation Guide

## Prerequisites

| Software | Version | Download Link |
|----------|---------|---------------|
| Java JDK | 17+ | https://adoptium.net/ |
| Maven | 3.8+ | https://maven.apache.org/download.cgi |
| PostgreSQL | 14+ | https://www.postgresql.org/download/ |
| Postman (optional) | Any | https://www.postman.com/downloads/ |

---

## Step 1: Install PostgreSQL

### Windows
1. Download from https://www.postgresql.org/download/windows/
2. Run installer, set password for `postgres` user
3. Keep default port: **5432**

### macOS
```bash
brew install postgresql@16
brew services start postgresql@16
```

### Linux (Ubuntu/Debian)
```bash
sudo apt update
sudo apt install postgresql postgresql-contrib
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

---

## Step 2: Create the Database

```bash
# Login to PostgreSQL
sudo -u postgres psql

# Create the database
CREATE DATABASE erp_db;

# Verify
\l

# Exit
\q
```

---

## Step 3: Configure Database Connection

Edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/erp_db
    username: postgres          # Your PostgreSQL username
    password: postgres          # Your PostgreSQL password
```

Update `username` and `password` to match your PostgreSQL credentials.

---

## Step 4: Build the Project

```bash
cd erp-backend
mvn clean install -DskipTests
```

This downloads all dependencies, compiles code, and creates a JAR in `target/`.

---

## Step 5: Run the Application

### Option A: Using Maven
```bash
mvn spring-boot:run
```

### Option B: Using the JAR file
```bash
java -jar target/erp-backend-1.0.0.jar
```

### Option C: From IDE (IntelliJ / Eclipse)
1. Open the project
2. Run `ErpBackendApplication.java`

You should see:
```
Started ErpBackendApplication in X.XXX seconds
Initialized default deductions
Initialized sample employees and users
```

App runs at: **http://localhost:8080**

---

## Step 6: Run Database Routines (Trigger & Procedure)

After the app has started and created tables, run:

```bash
psql -U postgres -d erp_db -f sql/01_schema.sql

# Verify trigger
SELECT trigger_name FROM information_schema.triggers WHERE event_object_table = 'payslips';

# Verify procedure
SELECT routine_name FROM information_schema.routines WHERE routine_type = 'PROCEDURE';
```

---

## Step 7: Verify with Swagger UI

Open: **http://localhost:8080/swagger-ui.html**

---

## Step 8: Test the APIs

### 8.1 Login
**POST** `http://localhost:8080/api/auth/login`
```json
{
  "username": "admin@rca.gov.rw",
  "password": "password123"
}
```
Copy the `token` from response. Add header to all subsequent requests:
```
Authorization: Bearer <your-token>
```

### 8.2 Create Employee (MANAGER)
**POST** `http://localhost:8080/api/employees`
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@rca.gov.rw",
  "district": "Kigali",
  "mobile": "+250788111222",
  "dateOfBirth": "1992-03-20"
}
```

### 8.3 Add Employment
**POST** `http://localhost:8080/api/employees/{employeeId}/employment`
```json
{
  "employeeId": "EMP004",
  "department": "Finance",
  "position": "Senior Accountant",
  "baseSalary": 80000,
  "status": "ACTIVE",
  "joiningDate": "2022-01-01"
}
```

### 8.4 View Deductions
**GET** `http://localhost:8080/api/deductions`

### 8.5 Process Payroll (MANAGER)
**POST** `http://localhost:8080/api/payroll/process`
```json
{ "month": 6, "year": 2025 }
```

### 8.6 Approve Payroll (ADMIN)
**POST** `http://localhost:8080/api/payroll/approve`
```json
{ "month": 6, "year": 2025 }
```

### 8.7 View My Payslips (EMPLOYEE)
**GET** `http://localhost:8080/api/payroll/my-payslips`

### 8.8 View My Pending (EMPLOYEE)
**GET** `http://localhost:8080/api/payroll/my-pending`

### 8.9 View My Messages (EMPLOYEE)
**GET** `http://localhost:8080/api/payroll/messages/my-messages`

### 8.10 Register a New User
**POST** `http://localhost:8080/api/auth/register`
```json
{
  "employeeId": 1,
  "password": "mypassword",
  "role": "ROLE_EMPLOYEE"
}
```

---

## Default Test Accounts

| Email | Password | Role |
|-------|----------|------|
| admin@rca.gov.rw | password123 | ROLE_ADMIN |
| michou.michelle@rca.gov.rw | password123 | ROLE_MANAGER |
| mugabo.javis@rca.gov.rw | password123 | ROLE_EMPLOYEE |

---

## Role-Based Access Summary

| Endpoint | ADMIN | MANAGER | EMPLOYEE |
|----------|-------|---------|----------|
| POST /api/auth/register | Yes | Yes | Yes |
| POST /api/auth/login | Yes | Yes | Yes |
| POST /api/employees | Yes | Yes | No |
| GET /api/employees | Yes | Yes | No |
| POST /api/employees/{id}/employment | Yes | Yes | No |
| CRUD /api/deductions | Yes | Yes | No |
| POST /api/payroll/process | No | **Yes** | No |
| POST /api/payroll/approve | **Yes** | No | No |
| GET /api/payroll/my-payslips | No | No | **Yes** |
| GET /api/payroll/my-pending | No | No | **Yes** |
| GET /api/payroll/messages/my-messages | No | No | **Yes** |

---

## Project Structure

```
erp-backend/
├── pom.xml
├── ERD.md
├── INSTALLATION_GUIDE.md
├── sql/
│   └── 01_schema.sql
└── src/main/
    ├── java/com/rwanda/erp/
    │   ├── ErpBackendApplication.java
    │   ├── config/
    │   │   ├── DataInitializer.java
    │   │   ├── SecurityConfig.java
    │   │   └── SwaggerConfig.java
    │   ├── controller/
    │   │   ├── AuthController.java
    │   │   ├── DeductionController.java
    │   │   ├── EmployeeController.java
    │   │   ├── PayrollController.java
    │   │   └── UserController.java
    │   ├── dto/
    │   │   ├── ApiResponse.java
    │   │   ├── AuthResponse.java
    │   │   ├── DeductionRequest.java
    │   │   ├── EmployeeRequest.java
    │   │   ├── EmploymentRequest.java
    │   │   ├── LoginRequest.java
    │   │   ├── PayrollRequest.java
    │   │   ├── PayslipResponse.java
    │   │   └── RegisterRequest.java
    │   ├── entity/
    │   │   ├── Deduction.java
    │   │   ├── Employee.java
    │   │   ├── Employment.java
    │   │   ├── Message.java
    │   │   ├── Payslip.java
    │   │   └── User.java
    │   ├── exception/
    │   │   ├── BadRequestException.java
    │   │   ├── GlobalExceptionHandler.java
    │   │   └── ResourceNotFoundException.java
    │   ├── repository/
    │   │   ├── DeductionRepository.java
    │   │   ├── EmployeeRepository.java
    │   │   ├── EmploymentRepository.java
    │   │   ├── MessageRepository.java
    │   │   ├── PayslipRepository.java
    │   │   └── UserRepository.java
    │   ├── security/
    │   │   ├── CustomUserDetailsService.java
    │   │   ├── JwtAuthenticationEntryPoint.java
    │   │   ├── JwtAuthenticationFilter.java
    │   │   ├── JwtUtil.java
    │   │   └── UserDetailsImpl.java
    │   └── service/
    │       ├── DeductionService.java
    │       ├── EmployeeService.java
    │       ├── MessageService.java
    │       ├── PayrollService.java
    │       └── UserService.java
    └── resources/
        └── application.yml
```

---

## Using the Stored Procedure Directly

```sql
-- Approve payroll from database
CALL approve_payroll(6, 2025);

-- View messages
SELECT * FROM messages ORDER BY sent_at DESC;

-- View payroll summary
SELECT * FROM payroll_summary WHERE month = 6 AND year = 2025;
```

---

## Database Routine Details

### Trigger: `payslip_notification_trigger`
- Fires **AFTER INSERT** on `payslips`
- Auto-generates message in `messages` table
- Auto-updates payslip status to PAID
- Message format: "Dear <FIRSTNAME> Your salary of <MM/YYYY> from RCA <AMOUNT> FRW has been credited to your <EMPLOYEE_CODE> account Successfully."

### Procedure: `approve_payroll(month, year)`
- Uses a **CURSOR** to iterate over pending payslips
- Generates messages for each employee
- Updates payslip statuses to PAID

### View: `payroll_summary`
- Joins payslips with employee and employment data
- Useful for reporting: `SELECT * FROM payroll_summary;`

---

## Troubleshooting

1. **"Connection refused"** - Ensure PostgreSQL is running: `sudo systemctl status postgresql`
2. **"Table already exists"** - Drop and recreate DB: `DROP DATABASE erp_db; CREATE DATABASE erp_db;` then restart app
3. **Port 8080 in use** - Change port in `application.yml`: `server.port: 8081`
4. **Maven build fails** - Verify Java 17+: `java -version`, clear cache: `rm -rf ~/.m2/repository && mvn clean install`
5. **JWT secret error** - Ensure `jwt.secret` in `application.yml` is at least 32 characters
