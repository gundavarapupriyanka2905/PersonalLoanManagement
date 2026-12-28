package com.plms.disbursement.web;

import com.plms.disbursement.dto.DisbursementDtos.*;
import com.plms.disbursement.service.DisbursementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/disbursements")
public class DisbursementController {

    private final DisbursementService service;

    public DisbursementController(DisbursementService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('FINANCE_OFFICER','ADMIN')")
    public ResponseEntity<DisbursementResponse> create(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody DisbursementRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(idempotencyKey, req));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('FINANCE_OFFICER','LOAN_APPROVER','ADMIN')")
    public List<DisbursementResponse> list(@RequestParam String applicationId) {
        return service.listForApplication(applicationId);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('FINANCE_OFFICER','LOAN_APPROVER','ADMIN')")
    public DisbursementResponse get(@PathVariable String id) {
        return service.get(id);
    }
}
