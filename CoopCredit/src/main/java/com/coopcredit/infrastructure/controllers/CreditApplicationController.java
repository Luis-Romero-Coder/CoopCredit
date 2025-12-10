package com.coopcredit.infrastructure.controllers;

import com.coopcredit.domain.model.CreditApplication;
import com.coopcredit.domain.ports.in.CreditApplicationUseCases;
import com.coopcredit.infrastructure.mappers.CreditApplicationMapper;
import com.coopcredit.infrastructure.web.dto.CreditApplicationRequest;
import com.coopcredit.infrastructure.web.dto.CreditApplicationResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.UUID;

@RestController
@RequestMapping("/api/credit-applications")
public class CreditApplicationController {

    private final CreditApplicationUseCases creditUseCases;
    private final CreditApplicationMapper mapper;

    public CreditApplicationController(CreditApplicationUseCases creditUseCases, CreditApplicationMapper mapper) {
        this.creditUseCases = creditUseCases;
        this.mapper = mapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('AFILIADO')")
    public ResponseEntity<CreditApplicationResponse> createApplication(@Valid @RequestBody CreditApplicationRequest request) {
        CreditApplication app = creditUseCases.createCreditApplication(
                request.getAffiliateId(),
                request.getAmount(),
                request.getTermMonths(),
                request.getRate()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.creditToResponse(app));
    }

    @PostMapping("/{id}/evaluate")
    @PreAuthorize("hasRole('ANALISTA')")
    public ResponseEntity<CreditApplicationResponse> evaluateApplication(@PathVariable UUID id) {
        CreditApplication app = creditUseCases.evaluateCreditApplication(id);
        return ResponseEntity.ok(mapper.creditToResponse(app));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CreditApplicationResponse> getApplication(@PathVariable UUID id) {
        return creditUseCases.findById(id)
                .map(a -> ResponseEntity.ok(mapper.creditToResponse(a)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/affiliate/{affiliateId}")
    public ResponseEntity<?> getApplicationsByAffiliate(@PathVariable UUID affiliateId) {
        return ResponseEntity.ok(creditUseCases.findByAffiliateId(affiliateId)
                .stream()
                .map(mapper::creditToResponse)
                .toList());
    }
}