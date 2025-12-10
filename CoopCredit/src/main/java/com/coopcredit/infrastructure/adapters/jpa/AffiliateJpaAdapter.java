package com.coopcredit.infrastructure.adapters.jpa;

import com.coopcredit.domain.model.Affiliate;
import com.coopcredit.domain.ports.out.AffiliateRepositoryPort;
import com.coopcredit.infrastructure.entities.AffiliateEntity;
import com.coopcredit.infrastructure.mappers.AffiliateMapper;
import com.coopcredit.infrastructure.repositories.AffiliateJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class AffiliateJpaAdapter implements AffiliateRepositoryPort {

    private final AffiliateJpaRepository repo;
    private final AffiliateMapper mapper;

    public AffiliateJpaAdapter(AffiliateJpaRepository repo, AffiliateMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    public Affiliate save(Affiliate affiliate) {
        AffiliateEntity entity = mapper.affiliateToEntity(affiliate);
        AffiliateEntity saved = repo.save(entity);
        return mapper.entityToAffiliate(saved);
    }

    @Override
    public Affiliate update(Affiliate affiliate) {
        AffiliateEntity entity = mapper.affiliateToEntity(affiliate);
        AffiliateEntity updated = repo.save(entity);
        return mapper.entityToAffiliate(updated);
    }

    @Override
    public Optional<Affiliate> findById(UUID id) {
        return repo.findById(id.toString().isEmpty() ? 0L : Long.parseLong(id.toString().split("-")[0]))
                .map(mapper::entityToAffiliate);
    }

    @Override
    public Optional<Affiliate> findByDocument(String document) {
        return repo.findByDocument(document)
                .map(mapper::entityToAffiliate);
    }
}