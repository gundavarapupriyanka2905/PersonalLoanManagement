package com.plms.eligibility.service;

import com.plms.common.exception.ResourceNotFoundException;
import com.plms.eligibility.config.EligibilityPolicy;
import com.plms.eligibility.domain.Assessment;
import com.plms.eligibility.domain.RuleResult;
import com.plms.eligibility.dto.EligibilityDtos.*;
import com.plms.eligibility.repository.AssessmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** Evaluates versioned, configurable eligibility rules. Eligibility is an assessment, not an approval. */
@Service
public class EligibilityService {

    private final AssessmentRepository repo;
    private final EligibilityPolicy policy;

    public EligibilityService(AssessmentRepository repo, EligibilityPolicy policy) {
        this.repo = repo;
        this.policy = policy;
    }

    @Transactional
    public AssessmentResponse evaluate(EvaluationRequest req) {
        String version = req.policyVersion() != null ? req.policyVersion() : policy.getPolicyVersion();
        Assessment assessment = new Assessment(req.applicationId(), version);

        // PRODUCT_RANGE
        boolean amountOk = req.requestedAmount().compareTo(req.productMinAmount()) >= 0
                && req.requestedAmount().compareTo(req.productMaxAmount()) <= 0;
        boolean monthsOk = req.requestedMonths() >= req.productMinMonths()
                && req.requestedMonths() <= req.productMaxMonths();
        if (amountOk && monthsOk) {
            assessment.addRule(new RuleResult("PRODUCT_RANGE", "PASS", "WITHIN_LIMITS",
                    "Requested amount and tenure are within product limits."));
        } else {
            assessment.addRule(new RuleResult("PRODUCT_RANGE", "FAIL", "OUT_OF_LIMITS",
                    "Requested amount or tenure is outside the product limits."));
        }

        // MIN_INCOME
        if (req.monthlyIncome().compareTo(policy.getMinIncome()) >= 0) {
            assessment.addRule(new RuleResult("MIN_INCOME", "PASS", "MEETS_MINIMUM",
                    "Monthly income meets the configured minimum."));
        } else {
            assessment.addRule(new RuleResult("MIN_INCOME", "FAIL", "BELOW_MINIMUM",
                    "Monthly income is below the configured minimum."));
        }

        // AFFORDABILITY
        if (req.monthlyIncome().signum() > 0) {
            BigDecimal ratio = req.existingMonthlyObligations().add(req.estimatedEmi())
                    .divide(req.monthlyIncome(), 4, RoundingMode.HALF_UP);
            double r = ratio.doubleValue();
            String pct = ratio.multiply(BigDecimal.valueOf(100)).setScale(1, RoundingMode.HALF_UP) + "%";
            if (r <= policy.getAffordabilityPassRatio()) {
                assessment.addRule(new RuleResult("AFFORDABILITY", "PASS", "WITHIN_BAND",
                        "Obligations plus new EMI are " + pct + " of income."));
            } else if (r <= policy.getAffordabilityReviewRatio()) {
                assessment.addRule(new RuleResult("AFFORDABILITY", "REVIEW", "BORDERLINE",
                        "Obligations plus new EMI are " + pct + " of income; manual review suggested."));
            } else {
                assessment.addRule(new RuleResult("AFFORDABILITY", "FAIL", "OVER_BAND",
                        "Obligations plus new EMI are " + pct + " of income; above the configured band."));
            }
        } else {
            assessment.addRule(new RuleResult("AFFORDABILITY", "FAIL", "NO_INCOME",
                    "No income provided."));
        }

        // EMPLOYMENT
        if (policy.getAllowedEmployment().contains(req.employmentType().toUpperCase())) {
            assessment.addRule(new RuleResult("EMPLOYMENT", "PASS", "ELIGIBLE_TYPE",
                    "Employment type is eligible."));
        } else {
            assessment.addRule(new RuleResult("EMPLOYMENT", "REVIEW", "NEEDS_REVIEW",
                    "Employment type requires manual review."));
        }

        // CREDIT_DATA
        if (req.creditScore() == null) {
            assessment.addRule(new RuleResult("CREDIT_DATA", "PENDING", "PROVIDER_PENDING",
                    "Credit score not yet available; awaiting provider."));
        } else if (req.creditScore() >= policy.getCreditPassScore()) {
            assessment.addRule(new RuleResult("CREDIT_DATA", "PASS", "GOOD_SCORE",
                    "Credit score meets the configured band."));
        } else if (req.creditScore() >= policy.getCreditReviewScore()) {
            assessment.addRule(new RuleResult("CREDIT_DATA", "REVIEW", "BORDERLINE_SCORE",
                    "Credit score is in the manual-review band."));
        } else {
            assessment.addRule(new RuleResult("CREDIT_DATA", "FAIL", "LOW_SCORE",
                    "Credit score is below the configured band."));
        }

        assessment.setOutcome(aggregate(assessment));
        repo.save(assessment);
        return toResponse(assessment);
    }

    @Transactional(readOnly = true)
    public AssessmentResponse get(String id) {
        return toResponse(repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment not found.")));
    }

    @Transactional(readOnly = true)
    public AssessmentResponse latestForApplication(String applicationId) {
        return toResponse(repo.findFirstByApplicationIdOrderByCreatedAtDesc(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("No assessment for this application yet.")));
    }

    private String aggregate(Assessment a) {
        List<RuleResult> rules = a.getRules();
        if (rules.stream().anyMatch(r -> "FAIL".equals(r.getResult()))) return "NOT_ELIGIBLE";
        if (rules.stream().anyMatch(r -> "PENDING".equals(r.getResult()))) return "MANUAL_REVIEW";
        if (rules.stream().anyMatch(r -> "REVIEW".equals(r.getResult()))) return "MANUAL_REVIEW";
        return "ELIGIBLE";
    }

    private AssessmentResponse toResponse(Assessment a) {
        List<RuleResultView> rules = new ArrayList<>();
        for (RuleResult r : a.getRules()) {
            rules.add(new RuleResultView(r.getRuleCode(), r.getResult(), r.getReasonCode(), r.getReason()));
        }
        return new AssessmentResponse(a.getId(), a.getApplicationId(), a.getPolicyVersion(),
                a.getOutcome(), rules, a.getCreatedAt());
    }
}
