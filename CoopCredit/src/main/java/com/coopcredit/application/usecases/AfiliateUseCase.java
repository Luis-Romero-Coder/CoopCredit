package com.coopcredit.application.usecases;

import com.coopcredit.domain.model.Afiliate;
import com.coopcredit.domain.ports.in.AfiliateUseCases;
import com.coopcredit.domain.ports.out.AfiliateRepositoryPort;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AfiliateUseCase implements AfiliateUseCases {

    private final AfiliateRepositoryPort repository;

    public AfiliateUseCase(AfiliateRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public Afiliate register(Afiliate affiliate) {
        // Business logic could be added here (e.g. check duplicate document)
        // For now just delegate to port
        return repository.save(affiliate);
    }

    @Override
    public Afiliate update(Afiliate affiliate) {
        return repository.update(affiliate);
    }

    @Override
    public Optional<Afiliate> findById(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<Afiliate> findByDocument(String documento) {
        return repository.findByDocument(documento);
    }
}
