package com.plms.application.repository;

import com.plms.application.domain.ApplicationStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationStatusHistoryRepository extends JpaRepository<ApplicationStatusHistory, String> {
    List<ApplicationStatusHistory> findByApplicationIdOrderByChangedAtAsc(String applicationId);
}
