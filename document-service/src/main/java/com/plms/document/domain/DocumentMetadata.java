package com.plms.document.domain;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "document_metadata")
public class DocumentMetadata {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "application_id", nullable = false, length = 36)
    private String applicationId;

    @Column(nullable = false, length = 40)
    private String category;

    @Column(name = "object_key", nullable = false, length = 200)
    private String objectKey;

    @Column(name = "file_name_safe", nullable = false, length = 200)
    private String fileNameSafe;

    @Column(name = "mime_type", nullable = false, length = 100)
    private String mimeType;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @Column(nullable = false, length = 100)
    private String checksum;

    @Column(nullable = false)
    private int version = 1;

    @Column(nullable = false, length = 30)
    private String status = "PENDING_REVIEW";

    @Column(name = "uploaded_by", nullable = false, length = 36)
    private String uploadedBy;

    @Column(name = "uploaded_at", nullable = false, updatable = false)
    private Instant uploadedAt = Instant.now();

    @Column(name = "decided_by", length = 36)
    private String decidedBy;

    @Column(name = "decision_reason_code", length = 60)
    private String decisionReasonCode;

    @Column(name = "decision_comment", length = 255)
    private String decisionComment;

    @Column(name = "decided_at")
    private Instant decidedAt;

    protected DocumentMetadata() {}

    public DocumentMetadata(String applicationId, String category, String uploadedBy) {
        this.id = UUID.randomUUID().toString();
        this.applicationId = applicationId;
        this.category = category;
        this.uploadedBy = uploadedBy;
        this.uploadedAt = Instant.now();
    }

    public String getId() { return id; }
    public String getApplicationId() { return applicationId; }
    public String getCategory() { return category; }
    public String getObjectKey() { return objectKey; }
    public void setObjectKey(String v) { this.objectKey = v; }
    public String getFileNameSafe() { return fileNameSafe; }
    public void setFileNameSafe(String v) { this.fileNameSafe = v; }
    public String getMimeType() { return mimeType; }
    public void setMimeType(String v) { this.mimeType = v; }
    public long getSizeBytes() { return sizeBytes; }
    public void setSizeBytes(long v) { this.sizeBytes = v; }
    public String getChecksum() { return checksum; }
    public void setChecksum(String v) { this.checksum = v; }
    public int getVersion() { return version; }
    public void setVersion(int v) { this.version = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }
    public String getUploadedBy() { return uploadedBy; }
    public Instant getUploadedAt() { return uploadedAt; }
    public String getDecidedBy() { return decidedBy; }
    public void setDecidedBy(String v) { this.decidedBy = v; }
    public String getDecisionReasonCode() { return decisionReasonCode; }
    public void setDecisionReasonCode(String v) { this.decisionReasonCode = v; }
    public String getDecisionComment() { return decisionComment; }
    public void setDecisionComment(String v) { this.decisionComment = v; }
    public Instant getDecidedAt() { return decidedAt; }
    public void setDecidedAt(Instant v) { this.decidedAt = v; }
}
