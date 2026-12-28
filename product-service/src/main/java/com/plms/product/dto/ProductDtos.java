package com.plms.product.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class ProductDtos {
    private ProductDtos() {}

    public record ProductResponse(
            String id, String code, String name, String description,
            BigDecimal minAmount, BigDecimal maxAmount, int minMonths, int maxMonths,
            BigDecimal annualRate, BigDecimal processingFeePercent, String interestMethod,
            String policyVersion, boolean active) {}

    public record SaveProductRequest(
            @NotBlank @Size(max = 40) String code,
            @NotBlank @Size(max = 120) String name,
            @Size(max = 500) String description,
            @NotNull @DecimalMin(value = "1.00") BigDecimal minAmount,
            @NotNull @DecimalMin(value = "1.00") BigDecimal maxAmount,
            @Min(1) int minMonths,
            @Min(1) @Max(600) int maxMonths,
            @NotNull @DecimalMin("0.0") BigDecimal annualRate,
            @NotNull @DecimalMin("0.0") BigDecimal processingFeePercent,
            String interestMethod,
            LocalDate activeFrom,
            LocalDate activeTo,
            @NotBlank String policyVersion,
            boolean active) {}

    public record EmiQuoteRequest(
            String productId,
            @NotNull @DecimalMin(value = "1.00") BigDecimal amount,
            @Min(1) @Max(600) int months,
            BigDecimal annualRate) {}

    public record InstallmentRow(int installmentNo, String dueDate, BigDecimal principal,
                                 BigDecimal interest, BigDecimal total, BigDecimal balanceAfter) {}

    public record EmiQuoteResponse(
            BigDecimal principal, BigDecimal annualRate, int months,
            BigDecimal monthlyEmi, BigDecimal totalInterest, BigDecimal totalPayment,
            BigDecimal processingFee, BigDecimal netDisbursal,
            List<InstallmentRow> installments, String disclaimer) {}
}
