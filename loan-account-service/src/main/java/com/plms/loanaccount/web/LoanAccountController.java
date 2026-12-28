package com.plms.loanaccount.web;

import com.plms.common.security.CurrentUser;
import com.plms.loanaccount.dto.LoanAccountDtos.*;
import com.plms.loanaccount.service.LoanAccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/loan-accounts")
public class LoanAccountController {

    private final LoanAccountService service;

    public LoanAccountController(LoanAccountService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('FINANCE_OFFICER','ADMIN')")
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody CreateAccountRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createAccount(req));
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<AccountResponse> mine() {
        return service.listForCustomer(CurrentUser.id());
    }

    @GetMapping("/overdue")
    @PreAuthorize("hasAnyRole('FINANCE_OFFICER','ADMIN')")
    public List<OverdueRow> overdue() {
        return service.overdue();
    }

    @GetMapping("/{id}")
    public AccountResponse get(@PathVariable String id) {
        return service.get(id, CurrentUser.get());
    }

    @GetMapping("/{id}/schedule")
    public List<ScheduleRow> schedule(@PathVariable String id) {
        return service.schedule(id, CurrentUser.get());
    }

    @GetMapping("/{id}/repayments")
    public List<RepaymentResponse> repayments(@PathVariable String id) {
        return service.repayments(id, CurrentUser.get());
    }

    @PostMapping("/{id}/closure")
    @PreAuthorize("hasAnyRole('FINANCE_OFFICER','ADMIN')")
    public AccountResponse close(@PathVariable String id) {
        return service.close(id);
    }
}
