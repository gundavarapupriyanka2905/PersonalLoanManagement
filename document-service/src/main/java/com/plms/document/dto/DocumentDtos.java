package com.plms.document.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public final class DocumentDtos {
    private DocumentDtos() {}

    public record DecisionRequest(
            @NotBlank String decision,
            String reasonCode,
            String comment) {}

    public record DocumentResponse(
            String id, String applicationId, String category, String fileNameSafe, String mimeType,
            long sizeBytes, int version, String status, String reasonCode, String comment,
            Instant uploadedAt, Instant decidedAt) {}
}
