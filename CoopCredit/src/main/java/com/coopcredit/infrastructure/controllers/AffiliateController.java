package com.coopcredit.infrastructure.controllers;

import com.coopcredit.application.usecases.CreateAffiliateUseCase;
import com.coopcredit.domain.model.Affiliate;
import com.coopcredit.domain.ports.in.AffiliateUseCases;
import com.coopcredit.infrastructure.mappers.AffiliateMapper;
import com.coopcredit.infrastructure.web.dto.AffiliateRequest;
import com.coopcredit.infrastructure.web.dto.AffiliateResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/affiliates")
@PreAuthorize("hasAnyRole('ADMIN', 'ANALISTA', 'AFILIADO')")
public class AffiliateController {

    private final AffiliateUseCases affiliateUseCases;
    private final AffiliateMapper mapper;

    public AffiliateController(AffiliateUseCases affiliateUseCases, AffiliateMapper mapper) {
        this.affiliateUseCases = affiliateUseCases;
        this.mapper = mapper;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<AffiliateResponse> createAffiliate(@Valid @RequestBody AffiliateRequest request) {
        Affiliate affiliate = mapper.requestToAffiliate(request);
        Affiliate created = affiliateUseCases.register(affiliate);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.affiliateToResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<AffiliateResponse> updateAffiliate(@PathVariable String id, @Valid @RequestBody AffiliateRequest request) {
        Affiliate affiliate = mapper.requestToAffiliate(request);
        Affiliate updated = affiliateUseCases.update(affiliate);
        return ResponseEntity.ok(mapper.affiliateToResponse(updated));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AffiliateResponse> getAffiliate(@PathVariable String id) {
        return affiliateUseCases.findById(java.util.UUID.fromString(id))
                .map(a -> ResponseEntity.ok(mapper.affiliateToResponse(a)))
                .orElse(ResponseEntity.notFound().build());
    }
}