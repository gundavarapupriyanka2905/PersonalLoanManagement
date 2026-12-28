package com.plms.loanaccount.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "emi_schedule")
public class EmiSchedule {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "loan_account_id", nullable = false, length = 36)
    private String loanAccountId;

    @Column(name = "installment_no", nullable = false)
    private int installmentNo;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "principal_due", nullable = false, precision = 15, scale = 2)
    private BigDecimal principalDue;

    @Column(name = "interest_due", nullable = false, precision = 15, scale = 2)
    private BigDecimal interestDue;

    @Column(name = "total_due", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalDue;

    @Column(name = "principal_balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal principalBalance;

    @Column(nullable = false, length = 24)
    private String status = "DUE";

    protected EmiSchedule() {}

    public EmiSchedule(String loanAccountId, int installmentNo, LocalDate dueDate, BigDecimal principalDue,
                       BigDecimal interestDue, BigDecimal totalDue, BigDecimal principalBalance) {
        this.id = UUID.randomUUID().toString();
        this.loanAccountId = loanAccountId;
        this.installmentNo = installmentNo;
        this.dueDate = dueDate;
        this.principalDue = principalDue;
        this.interestDue = interestDue;
        this.totalDue = totalDue;
        this.principalBalance = principalBalance;
        this.status = "DUE";
    }

    public String getId() { return id; }
    public String getLoanAccountId() { return loanAccountId; }
    public int getInstallmentNo() { return installmentNo; }
    public LocalDate getDueDate() { return dueDate; }
    public BigDecimal getPrincipalDue() { return principalDue; }
    public BigDecimal getInterestDue() { return interestDue; }
    public BigDecimal getTotalDue() { return totalDue; }
    public BigDecimal getPrincipalBalance() { return principalBalance; }
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }
}
