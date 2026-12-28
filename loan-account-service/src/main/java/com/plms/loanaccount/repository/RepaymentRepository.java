package com.plms.loanaccount.repository;

import com.plms.loanaccount.domain.Repayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RepaymentRepository extends JpaRepository<Repayment, String> {
    Optional<Repayment> findByIdempotencyKey(String idempotencyKey);
    List<Repayment> findByLoanAccountIdOrderByCreatedAtDesc(String loanAccountId);
}
