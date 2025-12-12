package com.coopcredit.domain.ports.out;

import com.coopcredit.domain.model.Afiliate;
import java.util.Optional;


public interface AfiliateRepositoryPort {
    Afiliate save(Afiliate afiliate);
    Afiliate update(Afiliate afiliate);
    Optional<Afiliate> findById(Long id);
    Optional<Afiliate> findByDocument(String document);
}