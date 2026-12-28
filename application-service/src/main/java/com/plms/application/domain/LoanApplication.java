package com.plms.application.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "loan_application")
public class LoanApplication {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "customer_id", nullable = false, length = 36)
    private String customerId;

    @Column(name = "product_id", nullable = false, length = 36)
    private String productId;

    @Column(name = "requested_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal requestedAmount;

    @Column(name = "requested_months", nullable = false)
    private int requestedMonths;

    @Column(nullable = false, length = 120)
    private String purpose;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ApplicationStatus status = ApplicationStatus.DRAFT;

    @Column(name = "policy_version", length = 40)
    private String policyVersion;

    @Lob
    @Column(name = "terms_snapshot", columnDefinition = "TEXT")
    private String termsSnapshot;

    @Version
    private long version;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected LoanApplication() {}

    public LoanApplication(String customerId, String productId, BigDecimal requestedAmount,
                           int requestedMonths, String purpose) {
        this.id = UUID.randomUUID().toString();
        this.customerId = customerId;
        this.productId = productId;
        this.requestedAmount = requestedAmount;
        this.requestedMonths = requestedMonths;
        this.purpose = purpose;
        this.status = ApplicationStatus.DRAFT;
        this.createdAt = Instant.now();
    }

    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public String getProductId() { return productId; }
    public void setProductId(String v) { this.productId = v; }
    public BigDecimal getRequestedAmount() { return requestedAmount; }
    public void setRequestedAmount(BigDecimal v) { this.requestedAmount = v; }
    public int getRequestedMonths() { return requestedMonths; }
    public void setRequestedMonths(int v) { this.requestedMonths = v; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String v) { this.purpose = v; }
    public ApplicationStatus getStatus() { return status; }
    public void setStatus(ApplicationStatus v) { this.status = v; }
    public String getPolicyVersion() { return policyVersion; }
    public void setPolicyVersion(String v) { this.policyVersion = v; }
    public String getTermsSnapshot() { return termsSnapshot; }
    public void setTermsSnapshot(String v) { this.termsSnapshot = v; }
    public long getVersion() { return version; }
    public Instant getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(Instant v) { this.submittedAt = v; }
    public Instant getCreatedAt() { return createdAt; }
}
