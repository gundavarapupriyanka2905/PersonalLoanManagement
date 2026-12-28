package com.plms.eligibility.repository;

import com.plms.eligibility.domain.Assessment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssessmentRepository extends JpaRepository<Assessment, String> {
    List<Assessment> findByApplicationIdOrderByCreatedAtDesc(String applicationId);
    Optional<Assessment> findFirstByApplicationIdOrderByCreatedAtDesc(String applicationId);
}
