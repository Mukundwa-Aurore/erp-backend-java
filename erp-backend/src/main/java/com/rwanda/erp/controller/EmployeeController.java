package com.rwanda.erp.controller;

import com.rwanda.erp.dto.ApiResponse;
import com.rwanda.erp.dto.EmployeeRequest;
import com.rwanda.erp.dto.EmploymentRequest;
import com.rwanda.erp.entity.Employee;
import com.rwanda.erp.entity.Employment;
import com.rwanda.erp.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@Tag(name = "Employee Management", description = "Employee and Employment management APIs")
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    @Operation(summary = "Create employee", description = "Add a new employee with personal information")
    public ResponseEntity<ApiResponse<Employee>> createEmployee(@Valid @RequestBody EmployeeRequest request) {
        Employee employee = employeeService.createEmployee(request);
        return ResponseEntity.ok(ApiResponse.success("Employee created successfully", employee));
    }

    @GetMapping
    @Operation(summary = "Get all employees")
    public ResponseEntity<ApiResponse<List<Employee>>> getAllEmployees() {
        List<Employee> employees = employeeService.getAllEmployees();
        return ResponseEntity.ok(ApiResponse.success("Employees retrieved", employees));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get employee by ID")
    public ResponseEntity<ApiResponse<Employee>> getEmployeeById(@PathVariable Long id) {
        Employee employee = employeeService.findEmployeeById(id);
        return ResponseEntity.ok(ApiResponse.success("Employee found", employee));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update employee")
    public ResponseEntity<ApiResponse<Employee>> updateEmployee(@PathVariable Long id,
                                                                  @Valid @RequestBody EmployeeRequest request) {
        Employee employee = employeeService.updateEmployee(id, request);
        return ResponseEntity.ok(ApiResponse.success("Employee updated successfully", employee));
    }

    @PostMapping("/{employeeId}/employment")
    @Operation(summary = "Add employment details", description = "Add professional/employment information for an employee")
    public ResponseEntity<ApiResponse<Employment>> addEmployment(@PathVariable Long employeeId,
                                                                    @Valid @RequestBody EmploymentRequest request) {
        Employment employment = employeeService.addEmployment(employeeId, request);
        return ResponseEntity.ok(ApiResponse.success("Employment added successfully", employment));
    }

    @PutMapping("/employment/{employmentId}")
    @Operation(summary = "Update employment details")
    public ResponseEntity<ApiResponse<Employment>> updateEmployment(@PathVariable Long employmentId,
                                                                       @Valid @RequestBody EmploymentRequest request) {
        Employment employment = employeeService.updateEmployment(employmentId, request);
        return ResponseEntity.ok(ApiResponse.success("Employment updated successfully", employment));
    }

    @GetMapping("/employments/active")
    @Operation(summary = "Get active employments")
    public ResponseEntity<ApiResponse<List<Employment>>> getActiveEmployments() {
        List<Employment> employments = employeeService.getActiveEmployments();
        return ResponseEntity.ok(ApiResponse.success("Active employments retrieved", employments));
    }
}
