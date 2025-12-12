package com.coopcredit.infrastructure.repositories;

import com.coopcredit.infrastructure.entities.AfiliateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AfiliateJpaRepository extends JpaRepository<AfiliateEntity, Long> {
    Optional<AfiliateEntity> findByDocument(String document);
}
