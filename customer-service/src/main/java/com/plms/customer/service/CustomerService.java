package com.plms.customer.service;

import com.plms.customer.domain.CustomerProfile;
import com.plms.customer.dto.CustomerDtos.*;
import com.plms.customer.repository.CustomerProfileRepository;
import com.plms.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerProfileRepository repo;

    public CustomerService(CustomerProfileRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public ProfileResponse getOrCreateOwn(String userId) {
        CustomerProfile p = repo.findByUserId(userId)
                .orElseGet(() -> repo.save(new CustomerProfile(userId)));
        return toResponse(p);
    }

    @Transactional(readOnly = true)
    public ProfileResponse getByUserId(String userId) {
        CustomerProfile p = repo.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found."));
        return toResponse(p);
    }

    @Transactional
    public ProfileResponse updateOwn(String userId, UpdateProfileRequest req) {
        CustomerProfile p = repo.findByUserId(userId)
                .orElseGet(() -> new CustomerProfile(userId));
        p.setFullName(req.fullName());
        p.setDateOfBirth(req.dateOfBirth());
        p.setPhone(req.phone());
        p.setAddress(req.address());
        p.setEmploymentType(req.employmentType());
        p.setMonthlyIncome(req.monthlyIncome());
        p.setExistingMonthlyObligations(req.existingMonthlyObligations());
        p.touch();
        return toResponse(repo.save(p));
    }

    private ProfileResponse toResponse(CustomerProfile p) {
        return new ProfileResponse(p.getUserId(), p.getFullName(), p.getDateOfBirth(), p.getPhone(),
                p.getAddress(), p.getEmploymentType(), p.getMonthlyIncome(),
                p.getExistingMonthlyObligations(), completeness(p));
    }

    private int completeness(CustomerProfile p) {
        int total = 7, filled = 0;
        if (notBlank(p.getFullName())) filled++;
        if (p.getDateOfBirth() != null) filled++;
        if (notBlank(p.getPhone())) filled++;
        if (notBlank(p.getAddress())) filled++;
        if (notBlank(p.getEmploymentType())) filled++;
        if (p.getMonthlyIncome() != null) filled++;
        if (p.getExistingMonthlyObligations() != null) filled++;
        return (int) Math.round(100.0 * filled / total);
    }

    private boolean notBlank(String s) { return s != null && !s.isBlank(); }
}
