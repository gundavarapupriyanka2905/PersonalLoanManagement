package com.plms.document.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "plms.documents")
public class DocumentProperties {
    private String storageDir = "./data/documents";
    private long maxBytes = 5_242_880; // 5 MB
    private List<String> allowedMimeTypes = List.of("application/pdf", "image/jpeg", "image/png");
    private List<String> allowedExtensions = List.of("pdf", "jpg", "jpeg", "png");

    public String getStorageDir() { return storageDir; }
    public void setStorageDir(String v) { this.storageDir = v; }
    public long getMaxBytes() { return maxBytes; }
    public void setMaxBytes(long v) { this.maxBytes = v; }
    public List<String> getAllowedMimeTypes() { return allowedMimeTypes; }
    public void setAllowedMimeTypes(List<String> v) { this.allowedMimeTypes = v; }
    public List<String> getAllowedExtensions() { return allowedExtensions; }
    public void setAllowedExtensions(List<String> v) { this.allowedExtensions = v; }
}
