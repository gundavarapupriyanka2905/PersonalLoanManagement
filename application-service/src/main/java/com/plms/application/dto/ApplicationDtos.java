package com.plms.application.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;

public final class ApplicationDtos {
    private ApplicationDtos() {}

    public record CreateApplicationRequest(
            @NotBlank String productId,
            @NotNull @DecimalMin("1.00") BigDecimal requestedAmount,
            @Min(1) @Max(600) int requestedMonths,
            @NotBlank @Size(max = 120) String purpose) {}

    public record UpdateApplicationRequest(
            String productId,
            @DecimalMin("1.00") BigDecimal requestedAmount,
            @Min(0) @Max(600) Integer requestedMonths,
            @Size(max = 120) String purpose) {}

    public record ApplicationResponse(
            String id, String customerId, String productId, BigDecimal requestedAmount,
            int requestedMonths, String purpose, String status, String policyVersion,
            Object termsSnapshot, Instant submittedAt, Instant createdAt, long version) {}

    public record StatusChangeRequest(
            @NotBlank String toStatus,
            @Size(max = 255) String note) {}

    public record HistoryEntryResponse(String fromStatus, String toStatus, String note,
                                       String actorId, Instant changedAt) {}

    public record SummaryResponse(long total, long draft, long submitted, long underReview,
                                  long approved, long active) {}
}
