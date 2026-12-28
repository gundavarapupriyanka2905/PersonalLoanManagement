package com.plms.credit.domain;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "credit_assessment")
public class CreditAssessment {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "application_id", nullable = false, length = 36)
    private String applicationId;

    @Column(name = "provider_code", nullable = false, length = 40)
    private String providerCode;

    @Column(name = "provider_reference", length = 60)
    private String providerReference;

    @Column
    private Integer score;

    @Column(name = "score_band", length = 20)
    private String scoreBand;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "assessed_at", nullable = false, updatable = false)
    private Instant assessedAt = Instant.now();

    protected CreditAssessment() {}

    public CreditAssessment(String applicationId, String providerCode) {
        this.id = UUID.randomUUID().toString();
        this.applicationId = applicationId;
        this.providerCode = providerCode;
        this.assessedAt = Instant.now();
    }

    public String getId() { return id; }
    public String getApplicationId() { return applicationId; }
    public String getProviderCode() { return providerCode; }
    public String getProviderReference() { return providerReference; }
    public void setProviderReference(String v) { this.providerReference = v; }
    public Integer getScore() { return score; }
    public void setScore(Integer v) { this.score = v; }
    public String getScoreBand() { return scoreBand; }
    public void setScoreBand(String v) { this.scoreBand = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }
    public Instant getAssessedAt() { return assessedAt; }
}
