package com.plms.loanaccount.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "repayment")
public class Repayment {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "loan_account_id", nullable = false, length = 36)
    private String loanAccountId;

    @Column(name = "idempotency_key", nullable = false, unique = true, length = 100)
    private String idempotencyKey;

    @Column(name = "installment_no", nullable = false)
    private int installmentNo;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(length = 100)
    private String reference;

    @Column(precision = 15, scale = 2)
    private BigDecimal principal;

    @Column(precision = 15, scale = 2)
    private BigDecimal interest;

    @Column(precision = 15, scale = 2)
    private BigDecimal fee = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Repayment() {}

    public Repayment(String loanAccountId, String idempotencyKey, int installmentNo, BigDecimal amount) {
        this.id = UUID.randomUUID().toString();
        this.loanAccountId = loanAccountId;
        this.idempotencyKey = idempotencyKey;
        this.installmentNo = installmentNo;
        this.amount = amount;
        this.createdAt = Instant.now();
    }

    public String getId() { return id; }
    public String getLoanAccountId() { return loanAccountId; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public int getInstallmentNo() { return installmentNo; }
    public BigDecimal getAmount() { return amount; }
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }
    public String getReference() { return reference; }
    public void setReference(String v) { this.reference = v; }
    public BigDecimal getPrincipal() { return principal; }
    public void setPrincipal(BigDecimal v) { this.principal = v; }
    public BigDecimal getInterest() { return interest; }
    public void setInterest(BigDecimal v) { this.interest = v; }
    public BigDecimal getFee() { return fee; }
    public void setFee(BigDecimal v) { this.fee = v; }
    public Instant getCreatedAt() { return createdAt; }
}
