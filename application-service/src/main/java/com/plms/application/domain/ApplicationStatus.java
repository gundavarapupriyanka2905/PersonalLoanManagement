package com.plms.application.domain;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

public enum ApplicationStatus {
    DRAFT, SUBMITTED, UNDER_REVIEW, RETURNED_FOR_CORRECTION,
    APPROVED, REJECTED, DISBURSEMENT_PENDING, ACTIVE, CLOSED, WITHDRAWN;

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> ALLOWED = new EnumMap<>(ApplicationStatus.class);
    static {
        ALLOWED.put(DRAFT, Set.of(SUBMITTED, WITHDRAWN));
        ALLOWED.put(SUBMITTED, Set.of(UNDER_REVIEW, WITHDRAWN));
        ALLOWED.put(UNDER_REVIEW, Set.of(APPROVED, REJECTED, RETURNED_FOR_CORRECTION));
        ALLOWED.put(RETURNED_FOR_CORRECTION, Set.of(SUBMITTED));
        ALLOWED.put(APPROVED, Set.of(DISBURSEMENT_PENDING));
        ALLOWED.put(DISBURSEMENT_PENDING, Set.of(ACTIVE));
        ALLOWED.put(ACTIVE, Set.of(CLOSED));
        ALLOWED.put(REJECTED, Set.of());
        ALLOWED.put(CLOSED, Set.of());
        ALLOWED.put(WITHDRAWN, Set.of());
    }

    public boolean canTransitionTo(ApplicationStatus target) {
        return ALLOWED.getOrDefault(this, Set.of()).contains(target);
    }
}
