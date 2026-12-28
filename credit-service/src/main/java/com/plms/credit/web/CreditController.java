package com.plms.credit.web;

import com.plms.credit.dto.CreditDtos.*;
import com.plms.credit.service.CreditService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/credit-assessments")
public class CreditController {

    private final CreditService service;

    public CreditController(CreditService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('CREDIT_ANALYST','LOAN_OFFICER','ADMIN')")
    public ResponseEntity<CreditResponse> assess(@Valid @RequestBody CreditRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.assess(req));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CREDIT_ANALYST','LOAN_OFFICER','LOAN_APPROVER','ADMIN')")
    public CreditResponse latest(@RequestParam String applicationId) {
        return service.latest(applicationId);
    }
}
