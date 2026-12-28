package com.plms.disbursement.service;

import com.plms.common.exception.BusinessRuleException;
import com.plms.common.exception.ResourceNotFoundException;
import com.plms.disbursement.domain.Disbursement;
import com.plms.disbursement.dto.DisbursementDtos.*;
import com.plms.disbursement.repository.DisbursementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DisbursementService {

    private final DisbursementRepository repo;
    private final SimulatedBankAdapter bank;

    public DisbursementService(DisbursementRepository repo, SimulatedBankAdapter bank) {
        this.repo = repo;
        this.bank = bank;
    }

    @Transactional
    public DisbursementResponse create(String idempotencyKey, DisbursementRequest req) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new BusinessRuleException("An Idempotency-Key header is required.");
        }
        // Idempotency: return the original result for a repeated key.
        var existing = repo.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return toResponse(existing.get());
        }
        if (req.feeAmount().compareTo(req.grossAmount()) > 0) {
            throw new BusinessRuleException("Fee cannot exceed the gross amount.");
        }
        var net = req.grossAmount().subtract(req.feeAmount());
        if (net.signum() < 0) {
            throw new BusinessRuleException("Net amount cannot be negative.");
        }

        Disbursement d = new Disbursement(req.applicationId(), idempotencyKey);
        d.setGrossAmount(req.grossAmount());
        d.setFeeAmount(req.feeAmount());
        d.setNetAmount(net);

        SimulatedBankAdapter.TransferResult result = bank.transfer(idempotencyKey);
        d.setStatus(result.status());
        d.setTransactionRef(result.reference());
        repo.save(d);
        return toResponse(d);
    }

    @Transactional(readOnly = true)
    public List<DisbursementResponse> listForApplication(String applicationId) {
        return repo.findByApplicationIdOrderByCreatedAtDesc(applicationId).stream()
                .map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public DisbursementResponse get(String id) {
        return toResponse(repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Disbursement not found.")));
    }

    private DisbursementResponse toResponse(Disbursement d) {
        return new DisbursementResponse(d.getId(), d.getApplicationId(), d.getGrossAmount(), d.getFeeAmount(),
                d.getNetAmount(), d.getStatus(), d.getTransactionRef(), d.getCreatedAt());
    }
}
