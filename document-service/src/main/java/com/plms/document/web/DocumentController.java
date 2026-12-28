package com.plms.document.web;

import com.plms.common.security.CurrentUser;
import com.plms.common.web.PageResponse;
import com.plms.document.domain.DocumentMetadata;
import com.plms.document.dto.DocumentDtos.*;
import com.plms.document.service.DocumentService;
import jakarta.validation.Valid;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {

    private final DocumentService service;

    public DocumentController(DocumentService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<DocumentResponse> upload(@RequestParam String applicationId,
                                                   @RequestParam String category,
                                                   @RequestParam("file") MultipartFile file) {
        var res = service.upload(applicationId, category, file, CurrentUser.id());
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @PostMapping("/{id}/decision")
    @PreAuthorize("hasAnyRole('DOCUMENT_VERIFIER','ADMIN')")
    public DocumentResponse decide(@PathVariable String id, @Valid @RequestBody DecisionRequest req) {
        return service.decide(id, req, CurrentUser.id());
    }

    @GetMapping
    public List<DocumentResponse> forApplication(@RequestParam String applicationId) {
        return service.listForApplication(applicationId);
    }

    @GetMapping("/queue")
    @PreAuthorize("hasAnyRole('DOCUMENT_VERIFIER','ADMIN')")
    public PageResponse<DocumentResponse> queue(@RequestParam(defaultValue = "PENDING_REVIEW") String status,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, Math.min(size, 50), Sort.by("uploadedAt").descending());
        return PageResponse.from(service.queue(status, pageable));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable String id) {
        DocumentMetadata doc = service.loadForDownload(id, CurrentUser.get());
        Resource resource = new FileSystemResource(service.path(doc));
        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(doc.getMimeType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + doc.getFileNameSafe() + "\"")
                .body(resource);
    }
}
