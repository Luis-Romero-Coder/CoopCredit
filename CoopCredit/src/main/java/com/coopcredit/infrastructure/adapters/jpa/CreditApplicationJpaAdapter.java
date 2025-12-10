package com.coopcredit.infrastructure.adapters.jpa;

import com.coopcredit.domain.model.CreditApplication;
import com.coopcredit.domain.ports.out.CreditApplicationRepositoryPort;
import com.coopcredit.infrastructure.entities.CreditApplicationEntity;
import com.coopcredit.infrastructure.mappers.CreditApplicationMapper;
import com.coopcredit.infrastructure.repositories.CreditApplicationJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class CreditApplicationJpaAdapter implements CreditApplicationRepositoryPort {

    private final CreditApplicationJpaRepository repo;
    private final CreditApplicationMapper mapper;

    public CreditApplicationJpaAdapter(CreditApplicationJpaRepository repo, CreditApplicationMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    public CreditApplication save(CreditApplication application) {
        CreditApplicationEntity entity = mapper.creditToEntity(application);
        CreditApplicationEntity saved = repo.save(entity);
        return mapper.entityToCredit(saved);
    }

    @Override
    public CreditApplication update(CreditApplication application) {
        CreditApplicationEntity entity = mapper.creditToEntity(application);
        CreditApplicationEntity updated = repo.save(entity);
        return mapper.entityToCredit(updated);
    }

    @Override
    public Optional<CreditApplication> findById(UUID id) {
        return repo.findById(id.toString().isEmpty() ? 0L : Long.parseLong(id.toString().split("-")[0]))
                .map(mapper::entityToCredit);
    }

    @Override
    public List<CreditApplication> findByAffiliateId(UUID affiliateId) {
        return repo.findByAffiliateId(Long.parseLong(affiliateId.toString().split("-")[0]))
                .stream()
                .map(mapper::entityToCredit)
                .toList();
    }
}