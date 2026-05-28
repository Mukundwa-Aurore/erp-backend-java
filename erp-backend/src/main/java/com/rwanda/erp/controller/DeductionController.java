package com.rwanda.erp.controller;

import com.rwanda.erp.dto.ApiResponse;
import com.rwanda.erp.dto.DeductionRequest;
import com.rwanda.erp.entity.Deduction;
import com.rwanda.erp.service.DeductionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/deductions")
@RequiredArgsConstructor
@Tag(name = "Deductions Management", description = "Tax and deductions management APIs")
public class DeductionController {

    private final DeductionService deductionService;

    @PostMapping
    @Operation(summary = "Create deduction", description = "Add a new deduction/tax with percentage")
    public ResponseEntity<ApiResponse<Deduction>> createDeduction(@Valid @RequestBody DeductionRequest request) {
        Deduction deduction = deductionService.createDeduction(request);
        return ResponseEntity.ok(ApiResponse.success("Deduction created successfully", deduction));
    }

    @GetMapping
    @Operation(summary = "Get all deductions")
    public ResponseEntity<ApiResponse<List<Deduction>>> getAllDeductions() {
        List<Deduction> deductions = deductionService.getAllDeductions();
        return ResponseEntity.ok(ApiResponse.success("Deductions retrieved", deductions));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get deduction by ID")
    public ResponseEntity<ApiResponse<Deduction>> getDeductionById(@PathVariable Long id) {
        Deduction deduction = deductionService.getDeductionById(id);
        return ResponseEntity.ok(ApiResponse.success("Deduction found", deduction));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update deduction")
    public ResponseEntity<ApiResponse<Deduction>> updateDeduction(@PathVariable Long id,
                                                                     @Valid @RequestBody DeductionRequest request) {
        Deduction deduction = deductionService.updateDeduction(id, request);
        return ResponseEntity.ok(ApiResponse.success("Deduction updated successfully", deduction));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete deduction")
    public ResponseEntity<ApiResponse<Void>> deleteDeduction(@PathVariable Long id) {
        deductionService.deleteDeduction(id);
        return ResponseEntity.ok(ApiResponse.success("Deduction deleted successfully", null));
    }
}
