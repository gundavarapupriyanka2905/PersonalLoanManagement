package com.plms.disbursement.service;

import org.springframework.stereotype.Component;

/** Simulated bank transfer. Deterministic per idempotency key, including failure and timeout cases. */
@Component
public class SimulatedBankAdapter {

    public record TransferResult(String status, String reference) {}

    public TransferResult transfer(String idempotencyKey) {
        int hash = Math.abs(idempotencyKey.hashCode());
        int bucket = hash % 20;
        if (bucket == 0) {
            return new TransferResult("FAILED", null);
        }
        if (bucket == 1) {
            // Unknown outcome (timeout): a reference may exist and must be reconciled before retry.
            return new TransferResult("UNKNOWN", "SIM-UNK-" + Integer.toHexString(hash).toUpperCase());
        }
        return new TransferResult("SUCCEEDED", "SIM-TXN-" + Integer.toHexString(hash).toUpperCase());
    }
}
