package com.plms.disbursement.repository;

import com.plms.disbursement.domain.Disbursement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DisbursementRepository extends JpaRepository<Disbursement, String> {
    Optional<Disbursement> findByIdempotencyKey(String idempotencyKey);
    List<Disbursement> findByApplicationIdOrderByCreatedAtDesc(String applicationId);
}
