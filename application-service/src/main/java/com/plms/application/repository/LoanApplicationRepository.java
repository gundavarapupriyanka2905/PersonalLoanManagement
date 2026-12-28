package com.plms.application.repository;

import com.plms.application.domain.ApplicationStatus;
import com.plms.application.domain.LoanApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, String> {
    Page<LoanApplication> findByCustomerId(String customerId, Pageable pageable);
    Page<LoanApplication> findByStatus(ApplicationStatus status, Pageable pageable);
}
