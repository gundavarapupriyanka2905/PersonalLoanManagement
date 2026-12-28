package com.plms.loanaccount.service;

import org.springframework.stereotype.Component;

/** Simulated payment gateway. Deterministic per idempotency key. */
@Component
public class SimulatedPaymentAdapter {

    public record PaymentResult(String status, String reference) {}

    public PaymentResult pay(String idempotencyKey) {
        int hash = Math.abs(idempotencyKey.hashCode());
        if (hash % 15 == 0) {
            return new PaymentResult("FAILED", null);
        }
        return new PaymentResult("SUCCESS", "SIM-PAY-" + Integer.toHexString(hash).toUpperCase());
    }
}
