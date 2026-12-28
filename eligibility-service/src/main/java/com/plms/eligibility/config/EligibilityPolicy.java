package com.plms.eligibility.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.List;

@ConfigurationProperties(prefix = "plms.eligibility")
public class EligibilityPolicy {
    private String policyVersion = "PERSONAL-2026.1";
    private BigDecimal minIncome = new BigDecimal("25000");
    private double affordabilityPassRatio = 0.40;
    private double affordabilityReviewRatio = 0.55;
    private List<String> allowedEmployment = List.of("SALARIED", "SELF_EMPLOYED");
    private int creditPassScore = 700;
    private int creditReviewScore = 650;

    public String getPolicyVersion() { return policyVersion; }
    public void setPolicyVersion(String v) { this.policyVersion = v; }
    public BigDecimal getMinIncome() { return minIncome; }
    public void setMinIncome(BigDecimal v) { this.minIncome = v; }
    public double getAffordabilityPassRatio() { return affordabilityPassRatio; }
    public void setAffordabilityPassRatio(double v) { this.affordabilityPassRatio = v; }
    public double getAffordabilityReviewRatio() { return affordabilityReviewRatio; }
    public void setAffordabilityReviewRatio(double v) { this.affordabilityReviewRatio = v; }
    public List<String> getAllowedEmployment() { return allowedEmployment; }
    public void setAllowedEmployment(List<String> v) { this.allowedEmployment = v; }
    public int getCreditPassScore() { return creditPassScore; }
    public void setCreditPassScore(int v) { this.creditPassScore = v; }
    public int getCreditReviewScore() { return creditReviewScore; }
    public void setCreditReviewScore(int v) { this.creditReviewScore = v; }
}
