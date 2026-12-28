package com.plms.credit.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public final class CreditDtos {
    private CreditDtos() {}

    public record CreditRequest(@NotBlank String applicationId) {}

    public record CreditResponse(
            String assessmentId, String applicationId, String providerCode, String providerReference,
            Integer score, String scoreBand, String status, Instant assessedAt) {}
}
