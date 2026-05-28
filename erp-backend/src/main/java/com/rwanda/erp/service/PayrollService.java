package com.rwanda.erp.service;

import com.rwanda.erp.dto.PayrollRequest;
import com.rwanda.erp.dto.PayslipResponse;
import com.rwanda.erp.entity.*;
import com.rwanda.erp.entity.Employment.EmploymentStatus;
import com.rwanda.erp.entity.Payslip.PayslipStatus;
import com.rwanda.erp.exception.BadRequestException;
import com.rwanda.erp.exception.ResourceNotFoundException;
import com.rwanda.erp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PayrollService {

    private final PayslipRepository payslipRepository;
    private final EmploymentRepository employmentRepository;
    private final DeductionRepository deductionRepository;
    private final MessageRepository messageRepository;

    private static final String DEDUCTION_EMPLOYEE_TAX = "EmployeeTax";
    private static final String DEDUCTION_PANSION = "Pansion";
    private static final String DEDUCTION_MEDICAL_INSURANCE = "MedicalInsurance";
    private static final String DEDUCTION_OTHERS = "Others";
    private static final String DEDUCTION_HOUSE = "House";
    private static final String DEDUCTION_TRANSPORT = "Transport";

    @Transactional
    public List<PayslipResponse> processPayroll(PayrollRequest request) {
        List<Employment> activeEmployments = employmentRepository.findByStatus(EmploymentStatus.ACTIVE);

        if (activeEmployments.isEmpty()) {
            throw new BadRequestException("No active employees found for payroll processing");
        }

        BigDecimal houseRate = getDeductionRate(DEDUCTION_HOUSE);
        BigDecimal transportRate = getDeductionRate(DEDUCTION_TRANSPORT);
        BigDecimal taxRate = getDeductionRate(DEDUCTION_EMPLOYEE_TAX);
        BigDecimal pansionRate = getDeductionRate(DEDUCTION_PANSION);
        BigDecimal medicalRate = getDeductionRate(DEDUCTION_MEDICAL_INSURANCE);
        BigDecimal otherRate = getDeductionRate(DEDUCTION_OTHERS);

        return activeEmployments.stream().map(employment -> {
            Long employeeDbId = employment.getEmployee().getId();

            if (payslipRepository.existsByEmployeeIdAndMonthAndYear(employeeDbId, request.getMonth(), request.getYear())) {
                throw new BadRequestException(
                    "Payslip already exists for employee " + employment.getEmployeeId()
                    + " for " + request.getMonth() + "/" + request.getYear());
            }

            BigDecimal baseSalary = employment.getBaseSalary();
            BigDecimal houseAmount = baseSalary.multiply(houseRate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal transportAmount = baseSalary.multiply(transportRate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal grossSalary = baseSalary.add(houseAmount).add(transportAmount);

            BigDecimal taxAmount = baseSalary.multiply(taxRate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal pansionAmount = baseSalary.multiply(pansionRate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal medicalAmount = baseSalary.multiply(medicalRate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal otherAmount = baseSalary.multiply(otherRate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            BigDecimal totalDeductions = taxAmount.add(pansionAmount).add(medicalAmount).add(otherAmount);

            if (totalDeductions.compareTo(grossSalary) > 0) {
                throw new BadRequestException(
                    "Total deductions exceed gross salary for employee " + employment.getEmployeeId());
            }

            BigDecimal netSalary = baseSalary.subtract(totalDeductions);

            if (netSalary.compareTo(BigDecimal.ZERO) < 0) {
                netSalary = BigDecimal.ZERO;
            }

            Payslip payslip = Payslip.builder()
                    .employee(employment.getEmployee())
                    .baseSalary(baseSalary)
                    .houseAmount(houseAmount)
                    .transportAmount(transportAmount)
                    .grossSalary(grossSalary)
                    .taxAmount(taxAmount)
                    .pansionAmount(pansionAmount)
                    .medicalInsuranceAmount(medicalAmount)
                    .otherAmount(otherAmount)
                    .netSalary(netSalary)
                    .status(PayslipStatus.PENDING)
                    .month(request.getMonth())
                    .year(request.getYear())
                    .build();

            Payslip saved = payslipRepository.save(payslip);
            return mapToPayslipResponse(saved);
        }).collect(Collectors.toList());
    }

    @Transactional
    public List<PayslipResponse> approvePayroll(PayrollRequest request) {
        List<Payslip> pendingPayslips = payslipRepository.findByMonthAndYear(request.getMonth(), request.getYear())
                .stream()
                .filter(p -> p.getStatus() == PayslipStatus.PENDING)
                .toList();

        if (pendingPayslips.isEmpty()) {
            throw new BadRequestException("No pending payslips found for " + request.getMonth() + "/" + request.getYear());
        }

        pendingPayslips.forEach(payslip -> {
            payslip.setStatus(PayslipStatus.PAID);
            payslipRepository.save(payslip);

            Message message = Message.builder()
                    .employee(payslip.getEmployee())
                    .message(formatMessage(payslip))
                    .monthYear(String.format("%02d/%d", payslip.getMonth(), payslip.getYear()))
                    .sentAt(LocalDateTime.now())
                    .build();
            messageRepository.save(message);
        });

        return pendingPayslips.stream().map(this::mapToPayslipResponse).collect(Collectors.toList());
    }

    private String formatMessage(Payslip payslip) {
        Employee emp = payslip.getEmployee();
        String monthYear = String.format("%02d/%d", payslip.getMonth(), payslip.getYear());
        return String.format(
            "Dear %s Your salary of %s from RCA %s FRW has been credited to your %s account Successfully.",
            emp.getFirstName(),
            monthYear,
            payslip.getNetSalary().toString(),
            emp.getEmployment() != null ? emp.getEmployment().getEmployeeId() : "N/A"
        );
    }

    public List<PayslipResponse> getPayslipsByMonthYear(Integer month, Integer year) {
        return payslipRepository.findByMonthAndYear(month, year).stream()
                .map(this::mapToPayslipResponse)
                .collect(Collectors.toList());
    }

    public List<PayslipResponse> getMyPayslips(Long employeeId) {
        return payslipRepository.findByEmployeeId(employeeId).stream()
                .map(this::mapToPayslipResponse)
                .collect(Collectors.toList());
    }

    public List<PayslipResponse> getMyPendingPayslips(Long employeeId) {
        return payslipRepository.findByEmployeeIdAndStatus(employeeId, PayslipStatus.PENDING).stream()
                .map(this::mapToPayslipResponse)
                .collect(Collectors.toList());
    }

    public PayslipResponse getPayslipById(Long id) {
        Payslip payslip = payslipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payslip not found with id: " + id));
        return mapToPayslipResponse(payslip);
    }

    private BigDecimal getDeductionRate(String name) {
        return deductionRepository.findByDeductionName(name)
                .orElseThrow(() -> new BadRequestException("Deduction " + name + " not configured"))
                .getPercentage();
    }

    private PayslipResponse mapToPayslipResponse(Payslip payslip) {
        Employment emp = payslip.getEmployee().getEmployment();
        return PayslipResponse.builder()
                .id(payslip.getId())
                .employeeId(emp != null ? emp.getEmployeeId() : "N/A")
                .firstName(payslip.getEmployee().getFirstName())
                .lastName(payslip.getEmployee().getLastName())
                .baseSalary(payslip.getBaseSalary().doubleValue())
                .houseAmount(payslip.getHouseAmount().doubleValue())
                .transportAmount(payslip.getTransportAmount().doubleValue())
                .grossSalary(payslip.getGrossSalary().doubleValue())
                .taxAmount(payslip.getTaxAmount().doubleValue())
                .pansionAmount(payslip.getPansionAmount().doubleValue())
                .medicalInsuranceAmount(payslip.getMedicalInsuranceAmount().doubleValue())
                .otherAmount(payslip.getOtherAmount().doubleValue())
                .netSalary(payslip.getNetSalary().doubleValue())
                .status(payslip.getStatus().name())
                .month(payslip.getMonth())
                .year(payslip.getYear())
                .build();
    }
}
