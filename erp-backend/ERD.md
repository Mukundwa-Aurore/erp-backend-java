# Entity Relationship Diagram (ERD)

## Rwanda Government ERP - Payroll & Employee Management

```
┌──────────────────┐       ┌──────────────────────┐
│     EMPLOYEES    │       │      EMPLOYMENTS     │
├──────────────────┤       ├──────────────────────┤
│ id (PK)          │──1:1──│ id (PK)              │
│ first_name       │       │ employee_id_code(UQ) │
│ last_name        │       │ department           │
│ email (UQ)       │       │ position             │
│ district         │       │ base_salary          │
│ mobile           │       │ status (ENUM)        │
│ date_of_birth    │       │ joining_date         │
└────────┬─────────┘       │ employee_id (FK)     │
         │                 └──────────────────────┘
         │ 1:1
         │
┌────────▼─────────┐
│      USERS        │
├──────────────────┤
│ id (PK)          │
│ username (UQ)    │
│ password         │
│ role (ENUM)      │
│ status (ENUM)    │
│ employee_id (FK) │
└──────────────────┘

┌──────────────────┐
│    DEDUCTIONS    │
├──────────────────┤
│ id (PK)          │
│ deduction_name   │
│ percentage       │
└──────────────────┘

┌──────────────────┐       ┌──────────────────┐
│     PAYSLIPS     │       │     MESSAGES     │
├──────────────────┤       ├──────────────────┤
│ id (PK)          │       │ id (PK)          │
│ employee_id(FK)  │──1:N──│ employee_id (FK) │
│ base_salary      │       │ message          │
│ house_amount     │       │ month_year       │
│ transport_amount │       │ sent_at          │
│ gross_salary     │       └──────────────────┘
│ tax_amount       │
│ pansion_amount   │
│ medical_ins_amt  │
│ other_amount     │
│ net_salary       │
│ status (ENUM)    │
│ month            │
│ year             │
│ (UQ: emp+mo+yr) │
└──────────────────┘

RELATIONSHIPS:
- Employee 1:1 Employment (one employee has one employment record)
- Employee 1:1 User (one employee has one user account)
- Employee 1:N Payslip (one employee has many payslips)
- Employee 1:N Message (one employee receives many messages)
- Deduction is independent (global configuration)

ENUMS:
- Employment.status: ACTIVE, INACTIVE
- User.role: ROLE_ADMIN, ROLE_MANAGER, ROLE_EMPLOYEE
- User.status: ACTIVE, INACTIVE
- Payslip.status: PENDING, PAID
```

## Payroll Calculation Logic

```
Gross Salary = BaseSalary + (BaseSalary * House% / 100) + (BaseSalary * Transport% / 100)
            = BaseSalary + HouseAmount + TransportAmount

Deductions  = (BaseSalary * EmployeeTax% / 100)
            + (BaseSalary * Pansion% / 100)
            + (BaseSalary * MedicalInsurance% / 100)
            + (BaseSalary * Others% / 100)

Net Salary  = BaseSalary - Deductions

Example (BaseSalary = 70,000 FRW):
  House     = 70,000 * 14% = 9,800
  Transport = 70,000 * 14% = 9,800
  Gross     = 70,000 + 9,800 + 9,800 = 89,600

  Tax       = 70,000 * 30% = 21,000
  Pansion   = 70,000 * 6%  = 4,200
  Medical   = 70,000 * 5%  = 3,500
  Others    = 70,000 * 5%  = 3,500
  Deductions = 21,000 + 4,200 + 3,500 + 3,500 = 32,200

  Net       = 70,000 - 32,200 = 37,800
```

## Spring Boot Flow Diagram

```
                        ┌──────────┐
                        │  Client   │
                        │(Postman/  │
                        │ Swagger)  │
                        └─────┬─────┘
                              │ HTTP
                              ▼
                    ┌──────────────────┐
                    │  Spring Security │
                    │  Filter Chain    │
                    │  (JWT Auth)      │
                    └─────┬───────────┘
                          │
              ┌───────────┼───────────┐
              ▼           ▼           ▼
        ┌──────────┐ ┌──────────┐ ┌──────────┐
        │  Auth    │ │ Employee │ │ Payroll  │
        │Controller│ │Controller│ │Controller│
        └─────┬────┘ └─────┬────┘ └─────┬────┘
              │            │            │
              ▼            ▼            ▼
        ┌──────────┐ ┌──────────┐ ┌──────────┐
        │  User    │ │ Employee │ │ Payroll  │
        │ Service  │ │ Service  │ │ Service  │
        └─────┬────┘ └─────┬────┘ └─────┬────┘
              │            │            │
              ▼            ▼            ▼
        ┌──────────────────────────────────────┐
        │         JPA Repositories             │
        │  (UserRepo, EmployeeRepo, PayslipRepo│
        │   DeductionRepo, EmploymentRepo,     │
        │   MessageRepo)                       │
        └──────────────┬───────────────────────┘
                       │
                       ▼
              ┌────────────────┐
              │   PostgreSQL   │
              │   Database     │
              │ (Tables +      │
              │  Trigger +      │
              │  Procedure)    │
              └────────────────┘

API Flow:
1. POST /api/auth/register  → Register user (assign role)
2. POST /api/auth/login     → Get JWT token
3. POST /api/employees      → Create employee (MANAGER)
4. POST /api/employees/{id}/employment → Add employment (MANAGER)
5. GET  /api/deductions     → View deductions
6. POST /api/payroll/process → Process payroll (MANAGER)
7. POST /api/payroll/approve → Approve payroll (ADMIN)
8. GET  /api/payroll/my-payslips → View payslips (EMPLOYEE)
9. GET  /api/payroll/my-pending  → View pending (EMPLOYEE)
```
