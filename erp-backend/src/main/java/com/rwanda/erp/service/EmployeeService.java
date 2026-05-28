package com.rwanda.erp.service;

import com.rwanda.erp.dto.EmployeeRequest;
import com.rwanda.erp.dto.EmploymentRequest;
import com.rwanda.erp.entity.Employee;
import com.rwanda.erp.entity.Employment;
import com.rwanda.erp.entity.Employment.EmploymentStatus;
import com.rwanda.erp.exception.BadRequestException;
import com.rwanda.erp.exception.ResourceNotFoundException;
import com.rwanda.erp.repository.EmployeeRepository;
import com.rwanda.erp.repository.EmploymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmploymentRepository employmentRepository;

    @Transactional
    public Employee createEmployee(EmployeeRequest request) {
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Employee with email " + request.getEmail() + " already exists");
        }

        Employee employee = Employee.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .district(request.getDistrict())
                .mobile(request.getMobile())
                .dateOfBirth(LocalDate.parse(request.getDateOfBirth()))
                .build();

        return employeeRepository.save(employee);
    }

    @Transactional
    public Employment addEmployment(Long employeeId, EmploymentRequest request) {
        Employee employee = findEmployeeById(employeeId);

        if (employmentRepository.existsByEmployeeId(request.getEmployeeId())) {
            throw new BadRequestException("Employment with ID " + request.getEmployeeId() + " already exists");
        }

        Employment employment = Employment.builder()
                .employeeId(request.getEmployeeId())
                .department(request.getDepartment())
                .position(request.getPosition())
                .baseSalary(BigDecimal.valueOf(request.getBaseSalary()))
                .status(request.getStatus() != null ? EmploymentStatus.valueOf(request.getStatus()) : EmploymentStatus.ACTIVE)
                .joiningDate(LocalDate.parse(request.getJoiningDate()))
                .employee(employee)
                .build();

        Employment saved = employmentRepository.save(employment);
        employee.setEmployment(saved);
        return saved;
    }

    public Employee findEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Employment findEmploymentByEmployeeId(String employeeId) {
        return employmentRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employment not found with employee ID: " + employeeId));
    }

    public List<Employment> getActiveEmployments() {
        return employmentRepository.findByStatus(EmploymentStatus.ACTIVE);
    }

    @Transactional
    public Employee updateEmployee(Long id, EmployeeRequest request) {
        Employee employee = findEmployeeById(id);
        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
        employee.setDistrict(request.getDistrict());
        employee.setMobile(request.getMobile());
        employee.setDateOfBirth(LocalDate.parse(request.getDateOfBirth()));
        return employeeRepository.save(employee);
    }

    @Transactional
    public Employment updateEmployment(Long employmentId, EmploymentRequest request) {
        Employment employment = employmentRepository.findById(employmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Employment not found with id: " + employmentId));
        employment.setDepartment(request.getDepartment());
        employment.setPosition(request.getPosition());
        employment.setBaseSalary(BigDecimal.valueOf(request.getBaseSalary()));
        if (request.getStatus() != null) {
            employment.setStatus(EmploymentStatus.valueOf(request.getStatus()));
        }
        return employmentRepository.save(employment);
    }
}
