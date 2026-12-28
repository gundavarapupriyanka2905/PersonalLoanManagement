package com.plms.credit.service;

import com.plms.common.exception.ResourceNotFoundException;
import com.plms.credit.domain.CreditAssessment;
import com.plms.credit.dto.CreditDtos.*;
import com.plms.credit.repository.CreditAssessmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreditService {

    private static final String PROVIDER = "SYNTHETIC-BUREAU";

    private final CreditAssessmentRepository repo;
    private final SyntheticProvider provider;

    public CreditService(CreditAssessmentRepository repo, SyntheticProvider provider) {
        this.repo = repo;
        this.provider = provider;
    }

    @Transactional
    public CreditResponse assess(CreditRequest req) {
        CreditAssessment a = new CreditAssessment(req.applicationId(), PROVIDER);
        SyntheticProvider.ProviderResult r = provider.assess(req.applicationId());
        if (!r.available()) {
            a.setStatus("PENDING");
            a.setScoreBand("UNAVAILABLE");
        } else {
            a.setScore(r.score());
            a.setProviderReference(r.reference());
            a.setScoreBand(band(r.score()));
            a.setStatus("COMPLETED");
        }
        repo.save(a);
        return toResponse(a);
    }

    @Transactional(readOnly = true)
    public CreditResponse latest(String applicationId) {
        return toResponse(repo.findFirstByApplicationIdOrderByAssessedAtDesc(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("No credit assessment for this application yet.")));
    }

    private String band(int score) {
        if (score >= 750) return "EXCELLENT";
        if (score >= 700) return "GOOD";
        if (score >= 650) return "FAIR";
        return "POOR";
    }

    private CreditResponse toResponse(CreditAssessment a) {
        return new CreditResponse(a.getId(), a.getApplicationId(), a.getProviderCode(),
                a.getProviderReference(), a.getScore(), a.getScoreBand(), a.getStatus(), a.getAssessedAt());
    }
}
