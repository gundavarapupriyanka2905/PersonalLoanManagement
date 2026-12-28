package com.plms.product.service;

import com.plms.common.exception.BusinessRuleException;
import com.plms.common.exception.ResourceNotFoundException;
import com.plms.common.finance.EmiCalculator;
import com.plms.product.domain.LoanProduct;
import com.plms.product.dto.ProductDtos.*;
import com.plms.product.repository.LoanProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Service
public class ProductService {

    private final LoanProductRepository repo;

    public ProductService(LoanProductRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> listActive(Pageable pageable) {
        return repo.findByActiveTrue(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ProductResponse get(String id) {
        return toResponse(load(id));
    }

    @Transactional
    public ProductResponse create(SaveProductRequest req) {
        validateBounds(req);
        LoanProduct p = new LoanProduct(req.code());
        apply(p, req);
        return toResponse(repo.save(p));
    }

    @Transactional
    public ProductResponse update(String id, SaveProductRequest req) {
        validateBounds(req);
        LoanProduct p = load(id);
        apply(p, req);
        return toResponse(repo.save(p));
    }

    @Transactional
    public void deactivate(String id) {
        LoanProduct p = load(id);
        p.setActive(false);
        repo.save(p);
    }

    @Transactional(readOnly = true)
    public EmiQuoteResponse quote(EmiQuoteRequest req) {
        BigDecimal rate;
        BigDecimal feePercent = BigDecimal.ZERO;
        String disclaimer = "Estimate only; final approved terms may differ.";
        if (req.productId() != null && !req.productId().isBlank()) {
            LoanProduct p = load(req.productId());
            if (!p.isCurrentlyActive()) {
                throw new BusinessRuleException("This product is not available for new applications.");
            }
            if (req.amount().compareTo(p.getMinAmount()) < 0 || req.amount().compareTo(p.getMaxAmount()) > 0) {
                throw new BusinessRuleException("Amount is outside the product range "
                        + p.getMinAmount() + " to " + p.getMaxAmount() + ".");
            }
            if (req.months() < p.getMinMonths() || req.months() > p.getMaxMonths()) {
                throw new BusinessRuleException("Tenure is outside the product range "
                        + p.getMinMonths() + " to " + p.getMaxMonths() + " months.");
            }
            rate = p.getAnnualRate();
            feePercent = p.getProcessingFeePercent();
        } else {
            if (req.annualRate() == null) {
                throw new BusinessRuleException("Provide a product or an annual rate.");
            }
            rate = req.annualRate();
        }

        EmiCalculator.Schedule s = EmiCalculator.schedule(req.amount(), rate, req.months(), LocalDate.now().plusMonths(1));
        BigDecimal fee = req.amount().multiply(feePercent).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal net = req.amount().subtract(fee);
        var rows = s.installments().stream()
                .map(i -> new InstallmentRow(i.installmentNo(), i.dueDate().toString(), i.principal(),
                        i.interest(), i.total(), i.balanceAfter()))
                .toList();
        return new EmiQuoteResponse(req.amount(), rate, req.months(), s.monthlyEmi(), s.totalInterest(),
                s.totalPayment(), fee, net, rows, disclaimer);
    }

    private void validateBounds(SaveProductRequest req) {
        if (req.maxAmount().compareTo(req.minAmount()) < 0) {
            throw new BusinessRuleException("Max amount must be greater than or equal to min amount.");
        }
        if (req.maxMonths() < req.minMonths()) {
            throw new BusinessRuleException("Max tenure must be greater than or equal to min tenure.");
        }
    }

    private void apply(LoanProduct p, SaveProductRequest req) {
        p.setCode(req.code());
        p.setName(req.name());
        p.setDescription(req.description());
        p.setMinAmount(req.minAmount());
        p.setMaxAmount(req.maxAmount());
        p.setMinMonths(req.minMonths());
        p.setMaxMonths(req.maxMonths());
        p.setAnnualRate(req.annualRate());
        p.setProcessingFeePercent(req.processingFeePercent());
        if (req.interestMethod() != null) p.setInterestMethod(req.interestMethod());
        p.setActiveFrom(req.activeFrom());
        p.setActiveTo(req.activeTo());
        p.setPolicyVersion(req.policyVersion());
        p.setActive(req.active());
    }

    private LoanProduct load(String id) {
        return repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Loan product not found."));
    }

    private ProductResponse toResponse(LoanProduct p) {
        return new ProductResponse(p.getId(), p.getCode(), p.getName(), p.getDescription(),
                p.getMinAmount(), p.getMaxAmount(), p.getMinMonths(), p.getMaxMonths(),
                p.getAnnualRate(), p.getProcessingFeePercent(), p.getInterestMethod(),
                p.getPolicyVersion(), p.isActive());
    }
}
