package com.plms.document.service;

import com.plms.common.exception.BusinessRuleException;
import com.plms.document.config.DocumentProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.UUID;

/** Writes uploaded files to a private directory outside any web-served path. */
@Service
public class StorageService {

    private final DocumentProperties props;

    public StorageService(DocumentProperties props) {
        this.props = props;
    }

    public record Stored(String objectKey, String checksum, long size) {}

    public Stored store(MultipartFile file, String extension) {
        try {
            Path dir = Paths.get(props.getStorageDir());
            Files.createDirectories(dir);
            String objectKey = UUID.randomUUID() + "." + extension;
            Path target = dir.resolve(objectKey).normalize();
            if (!target.startsWith(dir.normalize())) {
                throw new BusinessRuleException("Invalid storage path.");
            }
            byte[] bytes = file.getBytes();
            Files.write(target, bytes, StandardOpenOption.CREATE_NEW);
            return new Stored(objectKey, checksum(bytes), bytes.length);
        } catch (IOException e) {
            throw new BusinessRuleException("Could not store the uploaded file.");
        }
    }

    public Path resolve(String objectKey) {
        Path dir = Paths.get(props.getStorageDir()).normalize();
        Path target = dir.resolve(objectKey).normalize();
        if (!target.startsWith(dir)) {
            throw new BusinessRuleException("Invalid object key.");
        }
        return target;
    }

    private String checksum(byte[] bytes) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(md.digest(bytes));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
