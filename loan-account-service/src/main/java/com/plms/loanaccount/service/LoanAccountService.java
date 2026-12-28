package com.plms.loanaccount.service;

import com.plms.common.exception.BusinessRuleException;
import com.plms.common.exception.ForbiddenException;
import com.plms.common.exception.InvalidStateTransitionException;
import com.plms.common.exception.ResourceNotFoundException;
import com.plms.common.finance.EmiCalculator;
import com.plms.common.security.AuthenticatedUser;
import com.plms.common.security.Roles;
import com.plms.loanaccount.domain.EmiSchedule;
import com.plms.loanaccount.domain.LoanAccount;
import com.plms.loanaccount.domain.Repayment;
import com.plms.loanaccount.dto.LoanAccountDtos.*;
import com.plms.loanaccount.repository.EmiScheduleRepository;
import com.plms.loanaccount.repository.LoanAccountRepository;
import com.plms.loanaccount.repository.RepaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;

@Service
public class LoanAccountService {

    private static final Set<String> STAFF = Set.of(Roles.FINANCE_OFFICER, Roles.LOAN_OFFICER,
            Roles.LOAN_APPROVER, Roles.ADMIN);

    private final LoanAccountRepository accounts;
    private final EmiScheduleRepository schedules;
    private final RepaymentRepository repayments;
    private final SimulatedPaymentAdapter payment;

    public LoanAccountService(LoanAccountRepository accounts, EmiScheduleRepository schedules,
                              RepaymentRepository repayments, SimulatedPaymentAdapter payment) {
        this.accounts = accounts;
        this.schedules = schedules;
        this.repayments = repayments;
        this.payment = payment;
    }

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest req) {
        var existing = accounts.findByApplicationId(req.applicationId());
        if (existing.isPresent()) {
            return toResponse(existing.get());
        }
        LocalDate start = req.scheduleStartDate() != null ? req.scheduleStartDate()
                : LocalDate.now().plusMonths(1);
        LoanAccount account = new LoanAccount(req.applicationId(), req.customerId(), req.principal(),
                req.annualRate(), req.tenureMonths(), start);
        accounts.save(account);

        EmiCalculator.Schedule s = EmiCalculator.schedule(req.principal(), req.annualRate(),
                req.tenureMonths(), start);
        for (EmiCalculator.Installment i : s.installments()) {
            schedules.save(new EmiSchedule(account.getId(), i.installmentNo(), i.dueDate(),
                    i.principal(), i.interest(), i.total(), i.balanceAfter()));
        }
        return toResponse(account);
    }

    @Transactional(readOnly = true)
    public AccountResponse get(String id, AuthenticatedUser user) {
        LoanAccount a = load(id);
        authorize(a, user);
        return toResponse(a);
    }

    @Transactional(readOnly = true)
    public List<ScheduleRow> schedule(String id, AuthenticatedUser user) {
        LoanAccount a = load(id);
        authorize(a, user);
        return scheduleRows(a.getId());
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> listForCustomer(String customerId) {
        return accounts.findByCustomerId(customerId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public RepaymentResponse repay(String idempotencyKey, RepaymentRequest req, AuthenticatedUser user) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new BusinessRuleException("An Idempotency-Key header is required.");
        }
        var existing = repayments.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return toRepaymentResponse(existing.get());
        }
        LoanAccount account = load(req.loanAccountId());
        authorize(account, user);
        EmiSchedule installment = schedules
                .findByLoanAccountIdAndInstallmentNo(account.getId(), req.installmentNo())
                .orElseThrow(() -> new ResourceNotFoundException("Installment not found."));
        if ("PAID".equals(installment.getStatus())) {
            throw new InvalidStateTransitionException("This installment is already paid.");
        }
        if (req.amount().compareTo(installment.getTotalDue()) != 0) {
            throw new BusinessRuleException("Amount must equal the installment due of " + installment.getTotalDue() + ".");
        }

        Repayment repayment = new Repayment(account.getId(), idempotencyKey, req.installmentNo(), req.amount());
        SimulatedPaymentAdapter.PaymentResult result = payment.pay(idempotencyKey);
        if (!"SUCCESS".equals(result.status())) {
            repayment.setStatus("FAILED");
            repayments.save(repayment);
            // Failure leaves the installment outstanding; principal is not reduced.
            return toRepaymentResponse(repayment);
        }
        // Allocate: fees (none here), then interest, then principal.
        repayment.setStatus("SUCCESS");
        repayment.setReference(result.reference());
        repayment.setFee(BigDecimal.ZERO);
        repayment.setInterest(installment.getInterestDue());
        repayment.setPrincipal(installment.getPrincipalDue());
        repayments.save(repayment);

        installment.setStatus("PAID");
        schedules.save(installment);
        return toRepaymentResponse(repayment);
    }

    @Transactional(readOnly = true)
    public List<RepaymentResponse> repayments(String id, AuthenticatedUser user) {
        LoanAccount a = load(id);
        authorize(a, user);
        return repayments.findByLoanAccountIdOrderByCreatedAtDesc(id).stream()
                .map(this::toRepaymentResponse).toList();
    }

    @Transactional
    public List<OverdueRow> overdue() {
        LocalDate today = LocalDate.now();
        return schedules.findByStatusInAndDueDateBefore(List.of("DUE", "OVERDUE"), today).stream()
                .map(s -> {
                    if ("DUE".equals(s.getStatus())) {
                        s.setStatus("OVERDUE");
                    }
                    LoanAccount a = accounts.findById(s.getLoanAccountId()).orElse(null);
                    String customerId = a != null ? a.getCustomerId() : null;
                    long days = ChronoUnit.DAYS.between(s.getDueDate(), today);
                    return new OverdueRow(s.getLoanAccountId(), customerId, s.getInstallmentNo(),
                            s.getDueDate(), s.getTotalDue(), days);
                })
                .toList();
    }

    @Transactional
    public AccountResponse close(String id) {
        LoanAccount a = load(id);
        long outstanding = schedules.countByLoanAccountIdAndStatusNot(id, "PAID");
        if (outstanding > 0) {
            throw new BusinessRuleException("Cannot close: " + outstanding + " installment(s) are still outstanding.");
        }
        if ("CLOSED".equals(a.getStatus())) {
            return toResponse(a);
        }
        a.setStatus("CLOSED");
        accounts.save(a);
        return toResponse(a);
    }

    private void authorize(LoanAccount a, AuthenticatedUser user) {
        boolean staff = user.roles().stream().anyMatch(STAFF::contains);
        if (!staff && !a.getCustomerId().equals(user.userId())) {
            throw new ForbiddenException("You cannot access this loan account.");
        }
    }

    private List<ScheduleRow> scheduleRows(String accountId) {
        return schedules.findByLoanAccountIdOrderByInstallmentNoAsc(accountId).stream()
                .map(s -> new ScheduleRow(s.getInstallmentNo(), s.getDueDate(), s.getPrincipalDue(),
                        s.getInterestDue(), s.getTotalDue(), s.getPrincipalBalance(), s.getStatus()))
                .toList();
    }

    private LoanAccount load(String id) {
        return accounts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan account not found."));
    }

    private AccountResponse toResponse(LoanAccount a) {
        List<ScheduleRow> rows = scheduleRows(a.getId());
        BigDecimal outstanding = rows.stream()
                .filter(r -> !"PAID".equals(r.status()))
                .map(ScheduleRow::totalDue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal emi = rows.isEmpty() ? BigDecimal.ZERO : rows.get(0).totalDue();
        return new AccountResponse(a.getId(), a.getApplicationId(), a.getCustomerId(), a.getPrincipal(),
                a.getAnnualRate(), a.getTenureMonths(), a.getStatus(), a.getScheduleStartDate(),
                emi, outstanding, rows);
    }

    private RepaymentResponse toRepaymentResponse(Repayment r) {
        return new RepaymentResponse(r.getId(), r.getLoanAccountId(), r.getInstallmentNo(), r.getAmount(),
                r.getStatus(), r.getReference(), r.getPrincipal(), r.getInterest(), r.getFee(), r.getCreatedAt());
    }
}
