package com.plms.customer.web;

import com.plms.customer.dto.CustomerDtos.*;
import com.plms.customer.service.CustomerService;
import com.plms.common.security.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ProfileResponse myProfile() {
        return service.getOrCreateOwn(CurrentUser.id());
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ProfileResponse updateMyProfile(@Valid @RequestBody UpdateProfileRequest req) {
        return service.updateOwn(CurrentUser.id(), req);
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasAnyRole('LOAN_OFFICER','CREDIT_ANALYST','LOAN_APPROVER','ADMIN')")
    public ProfileResponse profileByUserId(@PathVariable String userId) {
        return service.getByUserId(userId);
    }
}
