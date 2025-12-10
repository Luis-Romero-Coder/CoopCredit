package com.coopcredit.domain.ports.in;

import com.coopcredit.domain.model.Affiliate;

import java.util.Optional;
import java.util.UUID;

/**
 * Puertos de entrada (use cases) relacionados con Afiliados.
 *
 * Implementaciones: clases en application/usecases que orquestan repositorios (puertos out).
 */
public interface AffiliateUseCases {

    /**
     * Registra un nuevo afiliado. Debe validar unicidad de documento antes de persistir.
     * @param affiliate entidad de dominio con los datos del afiliado
     * @return afiliado persistido con id
     */
    Affiliate register(Affiliate affiliate);

    /**
     * Actualiza información básica del afiliado.
     */
    Affiliate update(Affiliate affiliate);

    /**
     * Busca afiliado por id.
     */
    Optional<Affiliate> findById(UUID id);

    /**
     * Busca afiliado por documento.
     */
    Optional<Affiliate> findByDocument(String documento);
}
