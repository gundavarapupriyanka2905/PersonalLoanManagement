package com.plms.loanaccount.repository;

import com.plms.loanaccount.domain.EmiSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EmiScheduleRepository extends JpaRepository<EmiSchedule, String> {
    List<EmiSchedule> findByLoanAccountIdOrderByInstallmentNoAsc(String loanAccountId);
    Optional<EmiSchedule> findByLoanAccountIdAndInstallmentNo(String loanAccountId, int installmentNo);
    List<EmiSchedule> findByStatusInAndDueDateBefore(List<String> statuses, LocalDate date);
    long countByLoanAccountIdAndStatusNot(String loanAccountId, String status);
}
