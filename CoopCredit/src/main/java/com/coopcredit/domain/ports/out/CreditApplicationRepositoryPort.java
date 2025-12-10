package com.coopcredit.domain.ports.out;

import com.coopcredit.domain.model.CreditApplication;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CreditApplicationRepositoryPort {
    CreditApplication save(CreditApplication application);
    CreditApplication update(CreditApplication application);
    Optional<CreditApplication> findById(UUID id);
    List<CreditApplication> findByAffiliateId(UUID affiliateId);
}