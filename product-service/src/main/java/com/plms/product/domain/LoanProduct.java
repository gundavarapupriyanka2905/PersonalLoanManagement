package com.plms.product.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "loan_product")
public class LoanProduct {

    @Id
    @Column(length = 36)
    private String id;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "min_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal minAmount;

    @Column(name = "max_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal maxAmount;

    @Column(name = "min_months", nullable = false)
    private int minMonths;

    @Column(name = "max_months", nullable = false)
    private int maxMonths;

    @Column(name = "annual_rate", nullable = false, precision = 6, scale = 3)
    private BigDecimal annualRate;

    @Column(name = "processing_fee_percent", nullable = false, precision = 6, scale = 3)
    private BigDecimal processingFeePercent = BigDecimal.ZERO;

    @Column(name = "interest_method", nullable = false, length = 30)
    private String interestMethod = "REDUCING_BALANCE";

    @Column(name = "active_from")
    private LocalDate activeFrom;

    @Column(name = "active_to")
    private LocalDate activeTo;

    @Column(name = "policy_version", nullable = false, length = 40)
    private String policyVersion = "PERSONAL-2026.1";

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected LoanProduct() {}

    public LoanProduct(String code) {
        this.id = UUID.randomUUID().toString();
        this.code = code;
    }

    public boolean isCurrentlyActive() {
        LocalDate today = LocalDate.now();
        boolean afterStart = activeFrom == null || !today.isBefore(activeFrom);
        boolean beforeEnd = activeTo == null || !today.isAfter(activeTo);
        return active && afterStart && beforeEnd;
    }

    public String getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String v) { this.code = v; }
    public String getName() { return name; }
    public void setName(String v) { this.name = v; }
    public String getDescription() { return description; }
    public void setDescription(String v) { this.description = v; }
    public BigDecimal getMinAmount() { return minAmount; }
    public void setMinAmount(BigDecimal v) { this.minAmount = v; }
    public BigDecimal getMaxAmount() { return maxAmount; }
    public void setMaxAmount(BigDecimal v) { this.maxAmount = v; }
    public int getMinMonths() { return minMonths; }
    public void setMinMonths(int v) { this.minMonths = v; }
    public int getMaxMonths() { return maxMonths; }
    public void setMaxMonths(int v) { this.maxMonths = v; }
    public BigDecimal getAnnualRate() { return annualRate; }
    public void setAnnualRate(BigDecimal v) { this.annualRate = v; }
    public BigDecimal getProcessingFeePercent() { return processingFeePercent; }
    public void setProcessingFeePercent(BigDecimal v) { this.processingFeePercent = v; }
    public String getInterestMethod() { return interestMethod; }
    public void setInterestMethod(String v) { this.interestMethod = v; }
    public LocalDate getActiveFrom() { return activeFrom; }
    public void setActiveFrom(LocalDate v) { this.activeFrom = v; }
    public LocalDate getActiveTo() { return activeTo; }
    public void setActiveTo(LocalDate v) { this.activeTo = v; }
    public String getPolicyVersion() { return policyVersion; }
    public void setPolicyVersion(String v) { this.policyVersion = v; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { this.active = v; }
}
