package com.rwanda.erp.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayslipResponse {
    private Long id;
    private String employeeId;
    private String firstName;
    private String lastName;
    private Double baseSalary;
    private Double houseAmount;
    private Double transportAmount;
    private Double grossSalary;
    private Double taxAmount;
    private Double pansionAmount;
    private Double medicalInsuranceAmount;
    private Double otherAmount;
    private Double netSalary;
    private String status;
    private Integer month;
    private Integer year;
}
