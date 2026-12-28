package com.plms.loanaccount.repository;

import com.plms.loanaccount.domain.LoanAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoanAccountRepository extends JpaRepository<LoanAccount, String> {
    Optional<LoanAccount> findByApplicationId(String applicationId);
    List<LoanAccount> findByCustomerId(String customerId);
}
