package com.plms.customer.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class CustomerDtos {
    private CustomerDtos() {}

    public record ProfileResponse(
            String userId, String fullName, LocalDate dateOfBirth, String phone, String address,
            String employmentType, BigDecimal monthlyIncome, BigDecimal existingMonthlyObligations,
            int completeness) {}

    public record UpdateProfileRequest(
            @NotBlank @Size(max = 120) String fullName,
            @NotNull @Past LocalDate dateOfBirth,
            @NotBlank @Pattern(regexp = "^[0-9+\\-\\s]{7,20}$", message = "Enter a valid phone number")
            String phone,
            @NotBlank @Size(max = 255) String address,
            @NotBlank String employmentType,
            @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal monthlyIncome,
            @NotNull @DecimalMin("0.0") BigDecimal existingMonthlyObligations) {}
}
