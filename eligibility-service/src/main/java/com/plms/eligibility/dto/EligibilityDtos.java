package com.plms.eligibility.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class EligibilityDtos {
    private EligibilityDtos() {}

    public record EvaluationRequest(
            @NotBlank String applicationId,
            String policyVersion,
            @NotNull @DecimalMin("0.0") BigDecimal monthlyIncome,
            @NotNull @DecimalMin("0.0") BigDecimal existingMonthlyObligations,
            @NotNull @DecimalMin("0.0") BigDecimal estimatedEmi,
            @NotBlank String employmentType,
            @NotNull @DecimalMin("0.0") BigDecimal requestedAmount,
            @Min(1) int requestedMonths,
            @NotNull BigDecimal productMinAmount,
            @NotNull BigDecimal productMaxAmount,
            @Min(1) int productMinMonths,
            @Min(1) int productMaxMonths,
            Integer creditScore) {}

    public record RuleResultView(String code, String result, String reasonCode, String reason) {}

    public record AssessmentResponse(
            String assessmentId, String applicationId, String policyVersion, String outcome,
            List<RuleResultView> rules, Instant evaluatedAt) {}
}
