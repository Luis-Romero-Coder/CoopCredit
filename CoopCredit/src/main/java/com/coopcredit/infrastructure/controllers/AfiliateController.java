package com.coopcredit.infrastructure.controllers;

import com.coopcredit.domain.model.Afiliate;
import com.coopcredit.domain.ports.in.AfiliateUseCases;
import com.coopcredit.infrastructure.mappers.AfiliateMapper;
import com.coopcredit.infrastructure.web.dto.AfiliateRequest;
import com.coopcredit.infrastructure.web.dto.AfiliateResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/afiliates")
@PreAuthorize("hasAnyRole('ADMIN', 'ANALISTA', 'AFILIADO')")
public class AfiliateController {

    private final AfiliateUseCases afiliateUseCases;
    private final AfiliateMapper mapper;

    public AfiliateController(AfiliateUseCases afiliateUseCases, AfiliateMapper mapper) {
        this.afiliateUseCases = afiliateUseCases;
        this.mapper = mapper;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<AfiliateResponse> createAfiliate(@Valid @RequestBody AfiliateRequest request) {
        Afiliate afiliate = mapper.requestToAfiliate(request);
        Afiliate created = afiliateUseCases.register(afiliate);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.afiliateToResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<AfiliateResponse> updateAfiliate(@PathVariable String id, @Valid @RequestBody AfiliateRequest request) {
        Afiliate afiliate = mapper.requestToAfiliate(request);
        Afiliate updated = afiliateUseCases.update(afiliate);
        return ResponseEntity.ok(mapper.afiliateToResponse(updated));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AfiliateResponse> getAfiliate(@PathVariable Long id) {
        return afiliateUseCases.findById(id)
                .map(a -> ResponseEntity.ok(mapper.afiliateToResponse(a)))
                .orElse(ResponseEntity.notFound().build());
    }
}