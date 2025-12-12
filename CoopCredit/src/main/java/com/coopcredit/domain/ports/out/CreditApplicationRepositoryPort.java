package com.coopcredit.domain.ports.out;

import com.coopcredit.domain.model.CreditApplication;
import java.util.List;
import java.util.Optional;


public interface CreditApplicationRepositoryPort {
    CreditApplication save(CreditApplication application);
    CreditApplication update(CreditApplication application);
    Optional<CreditApplication> findById(Long id);
    List<CreditApplication> findByAfiliateId(Long afiliateId);
}