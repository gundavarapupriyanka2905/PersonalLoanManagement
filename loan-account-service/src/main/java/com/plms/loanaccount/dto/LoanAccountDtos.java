package com.plms.loanaccount.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class LoanAccountDtos {
    private LoanAccountDtos() {}

    public record CreateAccountRequest(
            @NotBlank String applicationId,
            @NotBlank String customerId,
            @NotNull @DecimalMin("1.00") BigDecimal principal,
            @NotNull @DecimalMin("0.0") BigDecimal annualRate,
            @Min(1) @Max(600) int tenureMonths,
            LocalDate scheduleStartDate) {}

    public record RepaymentRequest(
            @NotBlank String loanAccountId,
            @Min(1) int installmentNo,
            @NotNull @DecimalMin("1.00") BigDecimal amount,
            String paymentMethod) {}

    public record ScheduleRow(int installmentNo, LocalDate dueDate, BigDecimal principalDue,
                              BigDecimal interestDue, BigDecimal totalDue, BigDecimal principalBalance,
                              String status) {}

    public record AccountResponse(
            String id, String applicationId, String customerId, BigDecimal principal,
            BigDecimal annualRate, int tenureMonths, String status, LocalDate scheduleStartDate,
            BigDecimal monthlyEmi, BigDecimal outstandingBalance, List<ScheduleRow> schedule) {}

    public record RepaymentResponse(
            String repaymentId, String loanAccountId, int installmentNo, BigDecimal amount,
            String status, String reference, BigDecimal principal, BigDecimal interest,
            BigDecimal fee, Instant createdAt) {}

    public record OverdueRow(String loanAccountId, String customerId, int installmentNo,
                             LocalDate dueDate, BigDecimal totalDue, long daysOverdue) {}
}
