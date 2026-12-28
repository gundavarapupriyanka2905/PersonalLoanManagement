package com.plms.eligibility.domain;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "rule_result")
public class RuleResult {

    @Id
    @Column(length = 36)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assessment_id", nullable = false)
    private Assessment assessment;

    @Column(name = "rule_code", nullable = false, length = 40)
    private String ruleCode;

    @Column(nullable = false, length = 20)
    private String result;

    @Column(name = "reason_code", length = 60)
    private String reasonCode;

    @Column(length = 255)
    private String reason;

    protected RuleResult() {}

    public RuleResult(String ruleCode, String result, String reasonCode, String reason) {
        this.id = UUID.randomUUID().toString();
        this.ruleCode = ruleCode;
        this.result = result;
        this.reasonCode = reasonCode;
        this.reason = reason;
    }

    public void setAssessment(Assessment a) { this.assessment = a; }
    public String getRuleCode() { return ruleCode; }
    public String getResult() { return result; }
    public String getReasonCode() { return reasonCode; }
    public String getReason() { return reason; }
}
