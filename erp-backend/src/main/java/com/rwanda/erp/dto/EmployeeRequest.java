package com.rwanda.erp.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeRequest {

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    private String district;

    @NotBlank(message = "Mobile is required")
    private String mobile;

    @NotNull(message = "Date of birth is required")
    private String dateOfBirth;
}
