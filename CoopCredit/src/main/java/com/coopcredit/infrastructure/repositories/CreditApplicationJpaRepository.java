package com.coopcredit.infrastructure.repositories;

import com.coopcredit.infrastructure.entities.CreditApplicationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CreditApplicationJpaRepository extends JpaRepository<CreditApplicationEntity, Long> {
    List<CreditApplicationEntity> findByAffiliateId(Long affiliateId);
}