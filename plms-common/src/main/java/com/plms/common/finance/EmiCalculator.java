package com.plms.common.finance;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Reducing-balance EMI maths with BigDecimal and an explicit rounding policy. */
public final class EmiCalculator {

    private static final MathContext MC = new MathContext(20, RoundingMode.HALF_UP);
    private static final int MONEY_SCALE = 2;

    private EmiCalculator() {}

    public record Installment(int installmentNo, LocalDate dueDate, BigDecimal principal,
                              BigDecimal interest, BigDecimal total, BigDecimal balanceAfter) {}

    public record Schedule(BigDecimal monthlyEmi, BigDecimal totalInterest, BigDecimal totalPayment,
                           List<Installment> installments) {}

    public static BigDecimal monthlyEmi(BigDecimal principal, BigDecimal annualRatePercent, int months) {
        if (principal == null || principal.signum() <= 0) {
            throw new IllegalArgumentException("Principal must be positive.");
        }
        if (months <= 0) {
            throw new IllegalArgumentException("Tenure must be a positive number of months.");
        }
        if (annualRatePercent == null || annualRatePercent.signum() < 0) {
            throw new IllegalArgumentException("Annual rate must be zero or positive.");
        }
        BigDecimal r = annualRatePercent.divide(BigDecimal.valueOf(1200), MC);
        if (r.signum() == 0) {
            return principal.divide(BigDecimal.valueOf(months), MONEY_SCALE, RoundingMode.HALF_UP);
        }
        BigDecimal onePlusR = BigDecimal.ONE.add(r);
        BigDecimal factor = onePlusR.pow(months, MC);
        BigDecimal emi = principal.multiply(r, MC).multiply(factor, MC)
                .divide(factor.subtract(BigDecimal.ONE), MC);
        return emi.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    /** Builds a full amortization schedule; the final installment absorbs the rounding residue. */
    public static Schedule schedule(BigDecimal principal, BigDecimal annualRatePercent, int months,
                                    LocalDate startDate) {
        BigDecimal emi = monthlyEmi(principal, annualRatePercent, months);
        BigDecimal r = annualRatePercent.divide(BigDecimal.valueOf(1200), MC);
        BigDecimal balance = principal.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        BigDecimal totalInterest = BigDecimal.ZERO;
        List<Installment> list = new ArrayList<>();
        LocalDate due = startDate;

        for (int i = 1; i <= months; i++) {
            BigDecimal interest = balance.multiply(r, MC).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
            BigDecimal principalPart;
            BigDecimal payment;
            if (i == months) {
                principalPart = balance;
                payment = balance.add(interest);
            } else {
                principalPart = emi.subtract(interest);
                payment = emi;
            }
            balance = balance.subtract(principalPart).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
            if (balance.signum() < 0) balance = BigDecimal.ZERO;
            totalInterest = totalInterest.add(interest);
            list.add(new Installment(i, due, principalPart, interest, payment, balance));
            due = due.plusMonths(1);
        }
        BigDecimal totalPayment = principal.add(totalInterest).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        return new Schedule(emi, totalInterest.setScale(MONEY_SCALE, RoundingMode.HALF_UP), totalPayment, list);
    }
}
