package com.plms.eligibility.web;

import com.plms.eligibility.dto.EligibilityDtos.*;
import com.plms.eligibility.service.EligibilityService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/eligibility")
public class EligibilityController {

    private final EligibilityService service;

    public EligibilityController(EligibilityService service) {
        this.service = service;
    }

    @PostMapping("/evaluations")
    @PreAuthorize("hasAnyRole('CUSTOMER','LOAN_OFFICER','CREDIT_ANALYST','ADMIN')")
    public ResponseEntity<AssessmentResponse> evaluate(@Valid @RequestBody EvaluationRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.evaluate(req));
    }

    @GetMapping("/assessments/{id}")
    public AssessmentResponse get(@PathVariable String id) {
        return service.get(id);
    }

    @GetMapping("/assessments")
    public AssessmentResponse latest(@RequestParam String applicationId) {
        return service.latestForApplication(applicationId);
    }
}
