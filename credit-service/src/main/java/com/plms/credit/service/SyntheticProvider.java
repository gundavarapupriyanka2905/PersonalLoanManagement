package com.plms.credit.service;

import org.springframework.stereotype.Component;

/** Deterministic synthetic credit bureau. Repeatable per application, with simulated outages. */
@Component
public class SyntheticProvider {

    public record ProviderResult(boolean available, Integer score, String reference) {}

    public ProviderResult assess(String applicationId) {
        int hash = Math.abs(applicationId.hashCode());
        // Simulate an unavailable provider roughly 1 in 10 requests, deterministically.
        if (hash % 10 == 0) {
            return new ProviderResult(false, null, null);
        }
        int score = 600 + (hash % 250); // 600..849
        String reference = "SYN-" + Integer.toHexString(hash).toUpperCase();
        return new ProviderResult(true, score, reference);
    }
}
