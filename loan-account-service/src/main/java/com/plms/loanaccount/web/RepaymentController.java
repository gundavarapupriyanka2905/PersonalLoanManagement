package com.plms.loanaccount.web;

import com.plms.common.security.CurrentUser;
import com.plms.loanaccount.dto.LoanAccountDtos.*;
import com.plms.loanaccount.service.LoanAccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/repayments")
public class RepaymentController {

    private final LoanAccountService service;

    public RepaymentController(LoanAccountService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('CUSTOMER','FINANCE_OFFICER','ADMIN')")
    public ResponseEntity<RepaymentResponse> repay(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody RepaymentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.repay(idempotencyKey, req, CurrentUser.get()));
    }
}
