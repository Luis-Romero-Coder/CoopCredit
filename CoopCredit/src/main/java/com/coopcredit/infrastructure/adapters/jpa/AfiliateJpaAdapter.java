package com.coopcredit.infrastructure.adapters.jpa;

import com.coopcredit.domain.model.Afiliate;
import com.coopcredit.domain.ports.out.AfiliateRepositoryPort;
import com.coopcredit.infrastructure.entities.AfiliateEntity;
import com.coopcredit.infrastructure.mappers.AfiliateMapper;
import com.coopcredit.infrastructure.repositories.AfiliateJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class AfiliateJpaAdapter implements AfiliateRepositoryPort {

    private final AfiliateJpaRepository repo;
    private final AfiliateMapper mapper;

    public AfiliateJpaAdapter(AfiliateJpaRepository repo, AfiliateMapper mapper) {
        this.repo = repo;
        this.mapper = mapper;
    }

    @Override
    public Afiliate save(Afiliate afiliate) {
        AfiliateEntity entity = mapper.afiliateToEntity(afiliate);
        AfiliateEntity saved = repo.save(entity);
        return mapper.entityToAfiliate(saved);
    }

    @Override
    public Afiliate update(Afiliate afiliate) {
        AfiliateEntity entity = mapper.afiliateToEntity(afiliate);
        AfiliateEntity updated = repo.save(entity);
        return mapper.entityToAfiliate(updated);
    }

    @Override
    public Optional<Afiliate> findById(Long id) {
        return repo.findById(id.toString().isEmpty() ? 0L : Long.parseLong(id.toString().split("-")[0]))
                .map(mapper::entityToAfiliate);
    }

    @Override
    public Optional<Afiliate> findByDocument(String document) {
        return repo.findByDocument(document)
                .map(mapper::entityToAfiliate);
    }
}