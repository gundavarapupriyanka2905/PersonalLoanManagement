package com.plms.disbursement.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;

public final class DisbursementDtos {
    private DisbursementDtos() {}

    public record DisbursementRequest(
            @NotBlank String applicationId,
            @NotNull @DecimalMin("1.00") BigDecimal grossAmount,
            @NotNull @DecimalMin("0.00") BigDecimal feeAmount) {}

    public record DisbursementResponse(
            String id, String applicationId, BigDecimal grossAmount, BigDecimal feeAmount,
            BigDecimal netAmount, String status, String transactionRef, Instant createdAt) {}
}
