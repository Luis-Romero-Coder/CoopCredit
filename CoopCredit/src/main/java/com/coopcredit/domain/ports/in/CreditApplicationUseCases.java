package com.coopcredit.domain.ports.in;

import com.coopcredit.domain.model.CreditApplication;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Puertos de entrada (use cases) para Solicitudes de Crédito.
 */
public interface CreditApplicationUseCases {

    /**
     * Crea una nueva solicitud (estado PENDIENTE).
     * La implementación debe:
     * - validar que el afiliado exista y está activo
     * - persistir la solicitud en estado PENDIENTE
     * - devolver la solicitud creada
     */
    CreditApplication createCreditApplication(UUID affiliateId,
                                            BigDecimal montoSolicitado,
                                            int plazoMeses,
                                            BigDecimal tasaPropuesta);

    /**
     * Ejecuta la evaluación completa de la solicitud:
     * - invoca al RiskCentral via RiskCentralPort
     * - aplica políticas de negocio (cuota/ingreso, monto max según salario, antigüedad)
     * - persiste evaluación y actualiza estado de la solicitud (todo en una transacción)
     *
     * Retorna la solicitud actualizada.
     */
    CreditApplication evaluateCreditApplication(UUID applicationId);

    /**
     * Obtiene la solicitud por id.
     */
    Optional<CreditApplication> findById(UUID id);

    /**
     * Lista solicitudes por afiliado.
     */
    List<CreditApplication> findByAffiliateId(UUID affiliateId);
}
