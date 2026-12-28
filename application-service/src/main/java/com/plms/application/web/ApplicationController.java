package com.plms.application.web;

import com.plms.application.dto.ApplicationDtos.*;
import com.plms.application.service.ApplicationService;
import com.plms.common.security.CurrentUser;
import com.plms.common.web.PageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/applications")
public class ApplicationController {

    private final ApplicationService service;

    public ApplicationController(ApplicationService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApplicationResponse> create(@Valid @RequestBody CreateApplicationRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createDraft(CurrentUser.id(), req));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ApplicationResponse update(@PathVariable String id, @Valid @RequestBody UpdateApplicationRequest req) {
        return service.updateDraft(id, CurrentUser.id(), req);
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ApplicationResponse submit(@PathVariable String id) {
        return service.submit(id, CurrentUser.id());
    }

    @PostMapping("/{id}/withdraw")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ApplicationResponse withdraw(@PathVariable String id) {
        return service.withdraw(id, CurrentUser.id());
    }

    @PostMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER','CREDIT_ANALYST','LOAN_APPROVER','FINANCE_OFFICER','ADMIN')")
    public ApplicationResponse changeStatus(@PathVariable String id, @Valid @RequestBody StatusChangeRequest req) {
        return service.changeStatus(id, CurrentUser.get(), req);
    }

    @GetMapping("/{id}")
    public ApplicationResponse get(@PathVariable String id) {
        return service.get(id, CurrentUser.get());
    }

    @GetMapping("/{id}/history")
    public List<HistoryEntryResponse> history(@PathVariable String id) {
        return service.history(id, CurrentUser.get());
    }

    @GetMapping
    public PageResponse<ApplicationResponse> list(
            @RequestParam(required = false, defaultValue = "false") boolean mine,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, Math.min(size, 50), Sort.by(Sort.Direction.DESC, "createdAt"));
        if (mine) {
            return PageResponse.from(service.listMine(CurrentUser.id(), pageable));
        }
        if (!CurrentUser.hasAnyRole("LOAN_OFFICER", "CREDIT_ANALYST", "LOAN_APPROVER",
                "FINANCE_OFFICER", "DOCUMENT_VERIFIER", "ADMIN")) {
            // customers must scope to their own data
            return PageResponse.from(service.listMine(CurrentUser.id(), pageable));
        }
        String queueStatus = status == null ? "SUBMITTED" : status;
        return PageResponse.from(service.listByStatus(queueStatus, pageable));
    }

    @GetMapping("/me/summary")
    @PreAuthorize("hasRole('CUSTOMER')")
    public SummaryResponse mySummary() {
        return service.summaryForCustomer(CurrentUser.id());
    }
}
