package com.plms.credit.repository;

import com.plms.credit.domain.CreditAssessment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CreditAssessmentRepository extends JpaRepository<CreditAssessment, String> {
    Optional<CreditAssessment> findFirstByApplicationIdOrderByAssessedAtDesc(String applicationId);
}
