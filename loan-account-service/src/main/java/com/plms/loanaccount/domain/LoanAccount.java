package com.plms.loanaccount.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "loan_account")
public class LoanAccount {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "application_id", nullable = false, unique = true, length = 36)
    private String applicationId;

    @Column(name = "customer_id", nullable = false, length = 36)
    private String customerId;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal principal;

    @Column(name = "annual_rate", nullable = false, precision = 6, scale = 3)
    private BigDecimal annualRate;

    @Column(name = "tenure_months", nullable = false)
    private int tenureMonths;

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

    @Column(name = "schedule_start_date", nullable = false)
    private LocalDate scheduleStartDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected LoanAccount() {}

    public LoanAccount(String applicationId, String customerId, BigDecimal principal,
                       BigDecimal annualRate, int tenureMonths, LocalDate scheduleStartDate) {
        this.id = UUID.randomUUID().toString();
        this.applicationId = applicationId;
        this.customerId = customerId;
        this.principal = principal;
        this.annualRate = annualRate;
        this.tenureMonths = tenureMonths;
        this.scheduleStartDate = scheduleStartDate;
        this.status = "ACTIVE";
        this.createdAt = Instant.now();
    }

    public String getId() { return id; }
    public String getApplicationId() { return applicationId; }
    public String getCustomerId() { return customerId; }
    public BigDecimal getPrincipal() { return principal; }
    public BigDecimal getAnnualRate() { return annualRate; }
    public int getTenureMonths() { return tenureMonths; }
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }
    public LocalDate getScheduleStartDate() { return scheduleStartDate; }
    public Instant getCreatedAt() { return createdAt; }
}
