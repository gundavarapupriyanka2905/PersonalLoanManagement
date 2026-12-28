package com.plms.document.repository;

import com.plms.document.domain.DocumentMetadata;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentRepository extends JpaRepository<DocumentMetadata, String> {
    List<DocumentMetadata> findByApplicationIdOrderByUploadedAtDesc(String applicationId);
    Page<DocumentMetadata> findByStatus(String status, Pageable pageable);
    int countByApplicationIdAndCategory(String applicationId, String category);
}
