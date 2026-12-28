package com.plms.eligibility.domain;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "assessment")
public class Assessment {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "application_id", nullable = false, length = 36)
    private String applicationId;

    @Column(name = "policy_version", nullable = false, length = 40)
    private String policyVersion;

    @Column(nullable = false, length = 30)
    private String outcome;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "assessment", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<RuleResult> rules = new ArrayList<>();

    protected Assessment() {}

    public Assessment(String applicationId, String policyVersion) {
        this.id = UUID.randomUUID().toString();
        this.applicationId = applicationId;
        this.policyVersion = policyVersion;
        this.createdAt = Instant.now();
    }

    public void addRule(RuleResult r) {
        r.setAssessment(this);
        rules.add(r);
    }

    public String getId() { return id; }
    public String getApplicationId() { return applicationId; }
    public String getPolicyVersion() { return policyVersion; }
    public String getOutcome() { return outcome; }
    public void setOutcome(String outcome) { this.outcome = outcome; }
    public Instant getCreatedAt() { return createdAt; }
    public List<RuleResult> getRules() { return rules; }
}
