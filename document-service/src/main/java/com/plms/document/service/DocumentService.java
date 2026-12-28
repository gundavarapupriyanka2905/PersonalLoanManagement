package com.plms.document.service;

import com.plms.common.exception.BusinessRuleException;
import com.plms.common.exception.ForbiddenException;
import com.plms.common.exception.ResourceNotFoundException;
import com.plms.common.security.AuthenticatedUser;
import com.plms.common.security.Roles;
import com.plms.document.config.DocumentProperties;
import com.plms.document.domain.DocumentMetadata;
import com.plms.document.dto.DocumentDtos.*;
import com.plms.document.repository.DocumentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Service
public class DocumentService {

    private static final Set<String> STAFF = Set.of(Roles.DOCUMENT_VERIFIER, Roles.LOAN_OFFICER,
            Roles.CREDIT_ANALYST, Roles.LOAN_APPROVER, Roles.ADMIN);
    private static final Set<String> DECISIONS = Set.of("VERIFIED", "REJECTED", "RESUBMISSION_REQUIRED");

    private final DocumentRepository repo;
    private final StorageService storage;
    private final DocumentProperties props;

    public DocumentService(DocumentRepository repo, StorageService storage, DocumentProperties props) {
        this.repo = repo;
        this.storage = storage;
        this.props = props;
    }

    @Transactional
    public DocumentResponse upload(String applicationId, String category, MultipartFile file, String uploaderId) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("No file was provided.");
        }
        if (file.getSize() > props.getMaxBytes()) {
            throw new BusinessRuleException("File exceeds the maximum allowed size.");
        }
        String original = file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename();
        String ext = extensionOf(original);
        if (!props.getAllowedExtensions().contains(ext)) {
            throw new BusinessRuleException("Unsupported file type. Allowed: " + props.getAllowedExtensions());
        }
        String mime = file.getContentType() == null ? "application/octet-stream" : file.getContentType();
        if (!props.getAllowedMimeTypes().contains(mime)) {
            throw new BusinessRuleException("Unsupported content type.");
        }

        StorageService.Stored stored = storage.store(file, ext);
        int version = repo.countByApplicationIdAndCategory(applicationId, category) + 1;

        DocumentMetadata doc = new DocumentMetadata(applicationId, category, uploaderId);
        doc.setObjectKey(stored.objectKey());
        doc.setFileNameSafe(safeName(original));
        doc.setMimeType(mime);
        doc.setSizeBytes(stored.size());
        doc.setChecksum(stored.checksum());
        doc.setVersion(version);
        doc.setStatus("PENDING_REVIEW");
        repo.save(doc);
        return toResponse(doc);
    }

    @Transactional
    public DocumentResponse decide(String id, DecisionRequest req, String verifierId) {
        String decision = req.decision() == null ? "" : req.decision().trim().toUpperCase();
        if (!DECISIONS.contains(decision)) {
            throw new BusinessRuleException("Decision must be one of " + DECISIONS);
        }
        if (!"VERIFIED".equals(decision) && (req.reasonCode() == null || req.reasonCode().isBlank())) {
            throw new BusinessRuleException("A reason code is required when rejecting or requesting resubmission.");
        }
        DocumentMetadata doc = load(id);
        doc.setStatus(decision);
        doc.setDecidedBy(verifierId);
        doc.setDecisionReasonCode(req.reasonCode());
        doc.setDecisionComment(req.comment());
        doc.setDecidedAt(Instant.now());
        return toResponse(repo.save(doc));
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> listForApplication(String applicationId) {
        return repo.findByApplicationIdOrderByUploadedAtDesc(applicationId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Page<DocumentResponse> queue(String status, Pageable pageable) {
        return repo.findByStatus(status, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public DocumentMetadata loadForDownload(String id, AuthenticatedUser user) {
        DocumentMetadata doc = load(id);
        boolean staff = user.roles().stream().anyMatch(STAFF::contains);
        if (!staff && !doc.getUploadedBy().equals(user.userId())) {
            throw new ForbiddenException("You cannot access this document.");
        }
        return doc;
    }

    public java.nio.file.Path path(DocumentMetadata doc) {
        return storage.resolve(doc.getObjectKey());
    }

    private DocumentMetadata load(String id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Document not found."));
    }

    private String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        return dot >= 0 ? name.substring(dot + 1).toLowerCase() : "";
    }

    private String safeName(String name) {
        String base = name.replaceAll("[^a-zA-Z0-9._-]", "_");
        return base.length() > 180 ? base.substring(base.length() - 180) : base;
    }

    private DocumentResponse toResponse(DocumentMetadata d) {
        return new DocumentResponse(d.getId(), d.getApplicationId(), d.getCategory(), d.getFileNameSafe(),
                d.getMimeType(), d.getSizeBytes(), d.getVersion(), d.getStatus(),
                d.getDecisionReasonCode(), d.getDecisionComment(), d.getUploadedAt(), d.getDecidedAt());
    }
}
