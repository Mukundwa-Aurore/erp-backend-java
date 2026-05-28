package com.rwanda.erp.controller;

import com.rwanda.erp.dto.ApiResponse;
import com.rwanda.erp.dto.PayrollRequest;
import com.rwanda.erp.dto.PayslipResponse;
import com.rwanda.erp.entity.Message;
import com.rwanda.erp.security.UserDetailsImpl;
import com.rwanda.erp.service.MessageService;
import com.rwanda.erp.service.PayrollService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payroll")
@RequiredArgsConstructor
@Tag(name = "Payroll Management", description = "Payroll processing and payslip APIs")
public class PayrollController {

    private final PayrollService payrollService;
    private final MessageService messageService;

    @PostMapping("/process")
    @PreAuthorize("hasRole('MANAGER')")
    @Operation(summary = "Process payroll", description = "Generate payslips for all active employees for a given month/year")
    public ResponseEntity<ApiResponse<List<PayslipResponse>>> processPayroll(@Valid @RequestBody PayrollRequest request) {
        List<PayslipResponse> payslips = payrollService.processPayroll(request);
        return ResponseEntity.ok(ApiResponse.success("Payroll processed successfully", payslips));
    }

    @PostMapping("/approve")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Approve payroll", description = "Approve pending payslips and send notification messages")
    public ResponseEntity<ApiResponse<List<PayslipResponse>>> approvePayroll(@Valid @RequestBody PayrollRequest request) {
        List<PayslipResponse> payslips = payrollService.approvePayroll(request);
        return ResponseEntity.ok(ApiResponse.success("Payroll approved and messages sent", payslips));
    }

    @GetMapping("/payslips")
    @Operation(summary = "Get payslips by month/year")
    public ResponseEntity<ApiResponse<List<PayslipResponse>>> getPayslipsByMonthYear(
            @RequestParam Integer month, @RequestParam Integer year) {
        List<PayslipResponse> payslips = payrollService.getPayslipsByMonthYear(month, year);
        return ResponseEntity.ok(ApiResponse.success("Payslips retrieved", payslips));
    }

    @GetMapping("/payslip/{id}")
    @Operation(summary = "Get payslip by ID")
    public ResponseEntity<ApiResponse<PayslipResponse>> getPayslipById(@PathVariable Long id) {
        PayslipResponse payslip = payrollService.getPayslipById(id);
        return ResponseEntity.ok(ApiResponse.success("Payslip found", payslip));
    }

    @GetMapping("/my-payslips")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @Operation(summary = "Get my payslips", description = "Employee views their own payslips")
    public ResponseEntity<ApiResponse<List<PayslipResponse>>> getMyPayslips(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<PayslipResponse> payslips = payrollService.getMyPayslips(userDetails.getEmployeeId());
        return ResponseEntity.ok(ApiResponse.success("Your payslips retrieved", payslips));
    }

    @GetMapping("/my-pending")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @Operation(summary = "Get my pending payslips", description = "Employee views their pending salary payments")
    public ResponseEntity<ApiResponse<List<PayslipResponse>>> getMyPendingPayslips(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<PayslipResponse> payslips = payrollService.getMyPendingPayslips(userDetails.getEmployeeId());
        return ResponseEntity.ok(ApiResponse.success("Pending payslips retrieved", payslips));
    }

    @GetMapping("/messages/my-messages")
    @PreAuthorize("hasRole('EMPLOYEE')")
    @Operation(summary = "Get my messages", description = "Employee views their salary notification messages")
    public ResponseEntity<ApiResponse<List<Message>>> getMyMessages(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<Message> messages = messageService.getMyMessages(userDetails.getEmployeeId());
        return ResponseEntity.ok(ApiResponse.success("Messages retrieved", messages));
    }
}
