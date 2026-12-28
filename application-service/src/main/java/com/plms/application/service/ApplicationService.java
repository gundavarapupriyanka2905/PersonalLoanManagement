package com.plms.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.plms.application.client.ProductClient;
import com.plms.application.client.ProductView;
import com.plms.application.domain.ApplicationStatus;
import com.plms.application.domain.ApplicationStatusHistory;
import com.plms.application.domain.LoanApplication;
import com.plms.application.dto.ApplicationDtos.*;
import com.plms.application.repository.ApplicationStatusHistoryRepository;
import com.plms.application.repository.LoanApplicationRepository;
import com.plms.common.exception.BusinessRuleException;
import com.plms.common.exception.ForbiddenException;
import com.plms.common.exception.InvalidStateTransitionException;
import com.plms.common.exception.ResourceNotFoundException;
import com.plms.common.security.AuthenticatedUser;
import com.plms.common.security.Roles;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ApplicationService {

    private static final Set<String> STAFF = Set.of(Roles.LOAN_OFFICER, Roles.CREDIT_ANALYST,
            Roles.DOCUMENT_VERIFIER, Roles.LOAN_APPROVER, Roles.FINANCE_OFFICER, Roles.ADMIN);

    private final LoanApplicationRepository repo;
    private final ApplicationStatusHistoryRepository historyRepo;
    private final ProductClient productClient;
    private final ObjectMapper objectMapper;

    public ApplicationService(LoanApplicationRepository repo, ApplicationStatusHistoryRepository historyRepo,
                              ProductClient productClient, ObjectMapper objectMapper) {
        this.repo = repo;
        this.historyRepo = historyRepo;
        this.productClient = productClient;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ApplicationResponse createDraft(String customerId, CreateApplicationRequest req) {
        ProductView product = fetchProduct(req.productId());
        if (!product.active()) {
            throw new BusinessRuleException("This product is not available for new applications.");
        }
        LoanApplication app = new LoanApplication(customerId, req.productId(),
                req.requestedAmount(), req.requestedMonths(), req.purpose());
        repo.save(app);
        record(app, null, ApplicationStatus.DRAFT, "Application draft created", customerId);
        return toResponse(app);
    }

    @Transactional
    public ApplicationResponse updateDraft(String id, String customerId, UpdateApplicationRequest req) {
        LoanApplication app = loadOwned(id, customerId);
        if (app.getStatus() != ApplicationStatus.DRAFT
                && app.getStatus() != ApplicationStatus.RETURNED_FOR_CORRECTION) {
            throw new InvalidStateTransitionException("Only a draft or returned application can be edited.");
        }
        if (req.productId() != null) app.setProductId(req.productId());
        if (req.requestedAmount() != null) app.setRequestedAmount(req.requestedAmount());
        if (req.requestedMonths() != null && req.requestedMonths() > 0) app.setRequestedMonths(req.requestedMonths());
        if (req.purpose() != null) app.setPurpose(req.purpose());
        return toResponse(repo.save(app));
    }

    @Transactional
    public ApplicationResponse submit(String id, String customerId) {
        LoanApplication app = loadOwned(id, customerId);
        if (!app.getStatus().canTransitionTo(ApplicationStatus.SUBMITTED)) {
            throw new InvalidStateTransitionException("This application cannot be submitted from its current state.");
        }
        ProductView product = fetchProduct(app.getProductId());
        if (!product.active()) {
            throw new BusinessRuleException("The selected product is no longer available.");
        }
        if (app.getRequestedAmount().compareTo(product.minAmount()) < 0
                || app.getRequestedAmount().compareTo(product.maxAmount()) > 0) {
            throw new BusinessRuleException("Requested amount is outside the product range.");
        }
        if (app.getRequestedMonths() < product.minMonths() || app.getRequestedMonths() > product.maxMonths()) {
            throw new BusinessRuleException("Requested tenure is outside the product range.");
        }
        app.setTermsSnapshot(snapshot(product));
        app.setPolicyVersion(product.policyVersion());
        ApplicationStatus from = app.getStatus();
        app.setStatus(ApplicationStatus.SUBMITTED);
        app.setSubmittedAt(Instant.now());
        repo.save(app);
        record(app, from.name(), ApplicationStatus.SUBMITTED, "Application submitted", customerId);
        return toResponse(app);
    }

    @Transactional
    public ApplicationResponse withdraw(String id, String customerId) {
        LoanApplication app = loadOwned(id, customerId);
        if (!app.getStatus().canTransitionTo(ApplicationStatus.WITHDRAWN)) {
            throw new InvalidStateTransitionException("This application can no longer be withdrawn.");
        }
        ApplicationStatus from = app.getStatus();
        app.setStatus(ApplicationStatus.WITHDRAWN);
        repo.save(app);
        record(app, from.name(), ApplicationStatus.WITHDRAWN, "Withdrawn by customer", customerId);
        return toResponse(app);
    }

    @Transactional
    public ApplicationResponse changeStatus(String id, AuthenticatedUser actor, StatusChangeRequest req) {
        ApplicationStatus target;
        try {
            target = ApplicationStatus.valueOf(req.toStatus().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException("Unknown status: " + req.toStatus());
        }
        if (target == ApplicationStatus.SUBMITTED || target == ApplicationStatus.WITHDRAWN
                || target == ApplicationStatus.DRAFT) {
            throw new BusinessRuleException("This status is managed through a dedicated action.");
        }
        requireRoleForTarget(actor, target);
        LoanApplication app = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));
        if (!app.getStatus().canTransitionTo(target)) {
            throw new InvalidStateTransitionException(
                    "Cannot move from " + app.getStatus() + " to " + target + ".");
        }
        ApplicationStatus from = app.getStatus();
        app.setStatus(target);
        repo.save(app);
        record(app, from.name(), target, req.note(), actor.userId());
        return toResponse(app);
    }

    @Transactional(readOnly = true)
    public ApplicationResponse get(String id, AuthenticatedUser user) {
        LoanApplication app = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));
        boolean staff = user.roles().stream().anyMatch(STAFF::contains);
        if (!staff && !app.getCustomerId().equals(user.userId())) {
            throw new ForbiddenException("You cannot view this application.");
        }
        return toResponse(app);
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> listMine(String customerId, Pageable pageable) {
        return repo.findByCustomerId(customerId, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ApplicationResponse> listByStatus(String status, Pageable pageable) {
        ApplicationStatus s;
        try {
            s = ApplicationStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException("Unknown status: " + status);
        }
        return repo.findByStatus(s, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<HistoryEntryResponse> history(String id, AuthenticatedUser user) {
        get(id, user);
        return historyRepo.findByApplicationIdOrderByChangedAtAsc(id).stream()
                .map(h -> new HistoryEntryResponse(h.getFromStatus(), h.getToStatus(), h.getNote(),
                        h.getActorId(), h.getChangedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public SummaryResponse summaryForCustomer(String customerId) {
        var all = repo.findByCustomerId(customerId, Pageable.unpaged()).getContent();
        long draft = all.stream().filter(a -> a.getStatus() == ApplicationStatus.DRAFT).count();
        long submitted = all.stream().filter(a -> a.getStatus() == ApplicationStatus.SUBMITTED).count();
        long review = all.stream().filter(a -> a.getStatus() == ApplicationStatus.UNDER_REVIEW).count();
        long approved = all.stream().filter(a -> a.getStatus() == ApplicationStatus.APPROVED).count();
        long active = all.stream().filter(a -> a.getStatus() == ApplicationStatus.ACTIVE).count();
        return new SummaryResponse(all.size(), draft, submitted, review, approved, active);
    }

    private void requireRoleForTarget(AuthenticatedUser actor, ApplicationStatus target) {
        Set<String> allowed = switch (target) {
            case UNDER_REVIEW -> Set.of(Roles.LOAN_OFFICER, Roles.CREDIT_ANALYST, Roles.ADMIN);
            case APPROVED, REJECTED, RETURNED_FOR_CORRECTION -> Set.of(Roles.LOAN_APPROVER, Roles.ADMIN);
            case DISBURSEMENT_PENDING -> Set.of(Roles.LOAN_APPROVER, Roles.FINANCE_OFFICER, Roles.ADMIN);
            case ACTIVE, CLOSED -> Set.of(Roles.FINANCE_OFFICER, Roles.ADMIN);
            default -> Set.of();
        };
        boolean ok = actor.roles().stream().anyMatch(allowed::contains);
        if (!ok) {
            throw new ForbiddenException("Your role cannot move an application to " + target + ".");
        }
    }

    private ProductView fetchProduct(String productId) {
        try {
            return productClient.getProduct(productId);
        } catch (Exception e) {
            throw new BusinessRuleException("Could not validate the loan product right now. Please try again.");
        }
    }

    private String snapshot(ProductView p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("productId", p.id());
        m.put("code", p.code());
        m.put("name", p.name());
        m.put("annualRate", p.annualRate());
        m.put("processingFeePercent", p.processingFeePercent());
        m.put("interestMethod", p.interestMethod());
        m.put("minAmount", p.minAmount());
        m.put("maxAmount", p.maxAmount());
        m.put("minMonths", p.minMonths());
        m.put("maxMonths", p.maxMonths());
        m.put("policyVersion", p.policyVersion());
        try {
            return objectMapper.writeValueAsString(m);
        } catch (Exception e) {
            throw new BusinessRuleException("Could not snapshot product terms.");
        }
    }

    private LoanApplication loadOwned(String id, String customerId) {
        LoanApplication app = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));
        if (!app.getCustomerId().equals(customerId)) {
            throw new ForbiddenException("You cannot modify this application.");
        }
        return app;
    }

    private void record(LoanApplication app, String from, ApplicationStatus to, String note, String actorId) {
        historyRepo.save(new ApplicationStatusHistory(app.getId(), from, to.name(), note, actorId));
    }

    private ApplicationResponse toResponse(LoanApplication a) {
        Object terms = null;
        if (a.getTermsSnapshot() != null) {
            try {
                terms = objectMapper.readValue(a.getTermsSnapshot(), Map.class);
            } catch (Exception ignored) {
                terms = a.getTermsSnapshot();
            }
        }
        return new ApplicationResponse(a.getId(), a.getCustomerId(), a.getProductId(), a.getRequestedAmount(),
                a.getRequestedMonths(), a.getPurpose(), a.getStatus().name(), a.getPolicyVersion(),
                terms, a.getSubmittedAt(), a.getCreatedAt(), a.getVersion());
    }
}
