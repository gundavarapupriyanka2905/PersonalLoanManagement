package com.plms.application.client;

import java.math.BigDecimal;

public record ProductView(
        String id, String code, String name,
        BigDecimal minAmount, BigDecimal maxAmount, int minMonths, int maxMonths,
        BigDecimal annualRate, BigDecimal processingFeePercent, String interestMethod,
        String policyVersion, boolean active) {}
