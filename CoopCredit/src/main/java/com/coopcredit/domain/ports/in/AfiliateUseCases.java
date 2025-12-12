package com.coopcredit.domain.ports.in;

import com.coopcredit.domain.model.Afiliate;

import java.util.Optional;



public interface AfiliateUseCases {

    
    Afiliate register(Afiliate affiliate);

    
    Afiliate update(Afiliate affiliate);

    
    Optional<Afiliate> findById(Long id);

    
    Optional<Afiliate> findByDocument(String documento);
}
