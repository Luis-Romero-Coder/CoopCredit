package com.coopcredit.application.usecases;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coopcredit.domain.exception.NotFoundException;
import com.coopcredit.domain.exception.ValidationException;
import com.coopcredit.domain.model.Affiliate;
import com.coopcredit.domain.model.CreditApplication;
import com.coopcredit.domain.model.CreditApplicationStatus;
import com.coopcredit.domain.model.RiskEvaluation;
import com.coopcredit.domain.model.RiskLevel;
import com.coopcredit.domain.ports.in.CreditApplicationUseCases;
import com.coopcredit.domain.ports.out.AffiliateRepositoryPort;
import com.coopcredit.domain.ports.out.CreditApplicationRepositoryPort;
import com.coopcredit.domain.ports.out.RiskCentralPort;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/**
 * Caso de uso completo: evaluación de solicitudes de crédito.
 *
 * Flujo principal:
 * 1. Buscar solicitud -> validar que exista y esté en estado PENDIENTE.
 * 2. Buscar afiliado -> validar que esté ACTIVO.
 * 3. Llamar a la central de riesgo (RiskCentralPort).
 * 4. Aplicar reglas de negocio:
 *      - Score alto o nivel de riesgo ALTO => rechazo inmediato
 *      - Validar antigüedad mínima (>= 6 meses)
 *      - Validar capacidad de pago (cuota mensual <= 35% del salario)
 *      - Validar monto máximo según salario (ejemplo: hasta 10 salarios)
 * 5. Actualizar estado (APROBADO/RECHAZADO) y persistir en una transacción.
 */
@Service
public class EvaluateCreditApplicationUseCase implements CreditApplicationUseCases {

    private final CreditApplicationRepositoryPort creditRepo;
    private final AffiliateRepositoryPort affiliateRepo;
    private final RiskCentralPort riskCentral;

    public EvaluateCreditApplicationUseCase(CreditApplicationRepositoryPort creditRepo,
                                            AffiliateRepositoryPort affiliateRepo,
                                            RiskCentralPort riskCentral) {
        this.creditRepo = creditRepo;
        this.affiliateRepo = affiliateRepo;
        this.riskCentral = riskCentral;
    }

    // ======================================================================
    // =============== Métodos del contrato CreditApplicationUseCases ========
    // ======================================================================

    @Override
    @Transactional
    public CreditApplication evaluateCreditApplication(UUID applicationId) {

        // 1. Buscar solicitud
        CreditApplication application = creditRepo.findById(applicationId)
                .orElseThrow(() -> new NotFoundException("Solicitud no encontrada: " + applicationId));

        if (application.getEstado() != CreditApplicationStatus.PENDIENTE) {
            throw new ValidationException("La solicitud no está en estado PENDIENTE.");
        }

        // 2. Buscar afiliado
        Affiliate affiliate = affiliateRepo.findById(application.getAffiliateId())
                .orElseThrow(() -> new NotFoundException("Afiliado no encontrado: " + application.getAffiliateId()));

        if (!affiliate.isActive()) {
            throw new ValidationException("El afiliado está INACTIVO y no puede ser evaluado.");
        }

        // 3. Llamar a central de riesgo
        RiskEvaluation evaluation = riskCentral.evaluateRisk(
                affiliate.getDocumento(),
                application.getMontoSolicitado(),
                application.getPlazoMeses()
        );

        // 4. Aplicar reglas de negocio
        EvaluationDecision decision = applyBusinessRules(affiliate, application, evaluation);

        // 5. Aplicar evaluación al dominio
        application.applyEvaluation(evaluation, decision.approved, decision.reason);

        // 6. Persistir actualización
        creditRepo.update(application);

        return application;
    }

    // ======================================================================
    // ============================ REGLAS DE NEGOCIO ========================
    // ======================================================================

    /**
     * Conjunto de reglas de negocio aplicadas durante la evaluación.
     *
     * @return objeto con (approved, reason)
     */
    private EvaluationDecision applyBusinessRules(Affiliate affiliate,
                                                CreditApplication application,
                                                RiskEvaluation evaluation) {

        // REGRA 1: Nivel de riesgo ALTO => rechazo inmediato
        if (evaluation.getNivelRiesgo() == RiskLevel.ALTO) {
            return EvaluationDecision.reject("Riesgo alto según central de riesgo.");
        }

        // REGRA 2: Score mínimo requerido
        if (evaluation.getScore() < 450) {
            return EvaluationDecision.reject("Score muy bajo (mínimo 450).");
        }

        // REGRA 3: Antigüedad mínima (ejemplo: >= 6 meses)
        int monthsAffiliated = affiliate.monthsSinceAffiliation(null);
        if (monthsAffiliated < 6) {
            return EvaluationDecision.reject("Afiliado con antigüedad menor a 6 meses.");
        }

        // REGRA 4: Capacidad de pago: cuota <= 35% salario
        BigDecimal cuota = application.calcularCuotaMensual();
        BigDecimal maxCuota = affiliate.getSalario().multiply(BigDecimal.valueOf(0.35));

        if (cuota.compareTo(maxCuota) > 0) {
            return EvaluationDecision.reject("Capacidad de pago insuficiente (cuota supera el 35% del salario).");
        }

        // REGRA 5: Monto máximo permitido (ejemplo: <= 10 salarios)
        BigDecimal maxMonto = affiliate.getSalario().multiply(BigDecimal.valueOf(10));

        if (application.getMontoSolicitado().compareTo(maxMonto) > 0) {
            return EvaluationDecision.reject("Monto solicitado excede el máximo permitido (10 salarios).");
        }

        // Si pasó todas las reglas -> APROBADO
        return EvaluationDecision.approve();
    }

    // ======================================================================
    // ========================== Métodos auxiliares =========================
    // ======================================================================

    @Override
    public CreditApplication createCreditApplication(UUID affiliateId,
                                                    BigDecimal montoSolicitado,
                                                    int plazoMeses,
                                                    BigDecimal tasaPropuesta) {

        Affiliate affiliate = affiliateRepo.findById(affiliateId)
                .orElseThrow(() -> new NotFoundException("Afiliado no encontrado: " + affiliateId));

        if (!affiliate.isActive()) {
            throw new ValidationException("Afiliado inactivo. No puede generar solicitudes.");
        }

        CreditApplication app = CreditApplication.create(affiliateId, montoSolicitado, plazoMeses, tasaPropuesta);
        return creditRepo.save(app);
    }

    @Override
    public Optional<CreditApplication> findById(UUID id) {
        return creditRepo.findById(id);
    }

    @Override
    public java.util.List<CreditApplication> findByAffiliateId(UUID affiliateId) {
        return creditRepo.findByAffiliateId(affiliateId);
    }

    // ======================================================================
    // ======================== Clase interna Decision =======================
    // ======================================================================

    /**
     * Contenedor simple para decisiones de evaluación.
     */
    private static class EvaluationDecision {
        final boolean approved;
        final String reason;

        private EvaluationDecision(boolean approved, String reason) {
            this.approved = approved;
            this.reason = reason;
        }

        static EvaluationDecision approve() {
            return new EvaluationDecision(true, null);
        }

        static EvaluationDecision reject(String reason) {
            return new EvaluationDecision(false, reason);
        }
    }
}