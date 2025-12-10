package com.coopcredit.infrastructure.repositories;

import com.coopcredit.infrastructure.entities.AffiliateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AffiliateJpaRepository extends JpaRepository<AffiliateEntity, Long> {
    Optional<AffiliateEntity> findByDocument(String document);
}
