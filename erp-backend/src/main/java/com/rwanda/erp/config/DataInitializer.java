package com.rwanda.erp.config;

import com.rwanda.erp.entity.*;
import com.rwanda.erp.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final DeductionRepository deductionRepository;
    private final EmployeeRepository employeeRepository;
    private final EmploymentRepository employmentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        initDeductions();
        initSampleData();
    }

    private void initDeductions() {
        if (deductionRepository.count() == 0) {
            List<Deduction> deductions = List.of(
                    Deduction.builder().deductionName("EmployeeTax").percentage(BigDecimal.valueOf(30)).build(),
                    Deduction.builder().deductionName("Pansion").percentage(BigDecimal.valueOf(6)).build(),
                    Deduction.builder().deductionName("MedicalInsurance").percentage(BigDecimal.valueOf(5)).build(),
                    Deduction.builder().deductionName("Others").percentage(BigDecimal.valueOf(5)).build(),
                    Deduction.builder().deductionName("House").percentage(BigDecimal.valueOf(14)).build(),
                    Deduction.builder().deductionName("Transport").percentage(BigDecimal.valueOf(14)).build()
            );
            deductionRepository.saveAll(deductions);
            log.info("Initialized default deductions");
        }
    }

    private void initSampleData() {
        if (employeeRepository.count() == 0) {
            Employee emp1 = Employee.builder()
                    .firstName("Mugabo").lastName("Javis")
                    .email("mugabo.javis@rca.gov.rw")
                    .district("Kigali").mobile("+250788123456")
                    .dateOfBirth(LocalDate.of(1990, 5, 15))
                    .build();
            Employee emp2 = Employee.builder()
                    .firstName("Michou").lastName("Michelle")
                    .email("michou.michelle@rca.gov.rw")
                    .district("Musanze").mobile("+250788654321")
                    .dateOfBirth(LocalDate.of(1995, 8, 20))
                    .build();
            Employee emp3 = Employee.builder()
                    .firstName("Admin").lastName("User")
                    .email("admin@rca.gov.rw")
                    .district("Kigali").mobile("+250788000001")
                    .dateOfBirth(LocalDate.of(1985, 1, 1))
                    .build();

            employeeRepository.saveAll(List.of(emp1, emp2, emp3));

            Employment empl1 = Employment.builder()
                    .employeeId("EMP001").department("Finance")
                    .position("Accountant").baseSalary(BigDecimal.valueOf(70000))
                    .status(Employment.EmploymentStatus.ACTIVE)
                    .joiningDate(LocalDate.of(2020, 1, 15))
                    .employee(emp1).build();
            Employment empl2 = Employment.builder()
                    .employeeId("EMP002").department("HR")
                    .position("HR Officer").baseSalary(BigDecimal.valueOf(35000))
                    .status(Employment.EmploymentStatus.ACTIVE)
                    .joiningDate(LocalDate.of(2021, 6, 1))
                    .employee(emp2).build();
            Employment empl3 = Employment.builder()
                    .employeeId("EMP003").department("IT")
                    .position("System Admin").baseSalary(BigDecimal.valueOf(80000))
                    .status(Employment.EmploymentStatus.ACTIVE)
                    .joiningDate(LocalDate.of(2019, 3, 10))
                    .employee(emp3).build();

            employmentRepository.saveAll(List.of(empl1, empl2, empl3));

            User user1 = User.builder().employee(emp1).username(emp1.getEmail())
                    .password(passwordEncoder.encode("password123"))
                    .role(User.UserRole.ROLE_EMPLOYEE).status(User.UserStatus.ACTIVE).build();
            User user2 = User.builder().employee(emp2).username(emp2.getEmail())
                    .password(passwordEncoder.encode("password123"))
                    .role(User.UserRole.ROLE_MANAGER).status(User.UserStatus.ACTIVE).build();
            User user3 = User.builder().employee(emp3).username(emp3.getEmail())
                    .password(passwordEncoder.encode("password123"))
                    .role(User.UserRole.ROLE_ADMIN).status(User.UserStatus.ACTIVE).build();

            userRepository.saveAll(List.of(user1, user2, user3));

            log.info("Initialized sample employees and users");
        }
    }
}
