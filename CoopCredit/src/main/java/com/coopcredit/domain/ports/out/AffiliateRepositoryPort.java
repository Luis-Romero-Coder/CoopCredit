package com.coopcredit.domain.ports.out;

import com.coopcredit.domain.model.Affiliate;
import java.util.Optional;
import java.util.UUID;

public interface AffiliateRepositoryPort {
    Affiliate save(Affiliate affiliate);
    Affiliate update(Affiliate affiliate);
    Optional<Affiliate> findById(UUID id);
    Optional<Affiliate> findByDocument(String document);
}