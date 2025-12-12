package com.coopcredit.application.usecases;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coopcredit.domain.exception.NotFoundException;
import com.coopcredit.domain.exception.ValidationException;
import com.coopcredit.domain.model.Afiliate;
import com.coopcredit.domain.model.CreditApplication;
import com.coopcredit.domain.model.CreditApplicationStatus;
import com.coopcredit.domain.model.RiskEvaluation;
import com.coopcredit.domain.model.RiskLevel;
import com.coopcredit.domain.ports.in.CreditApplicationUseCases;
import com.coopcredit.domain.ports.out.AfiliateRepositoryPort;
import com.coopcredit.domain.ports.out.CreditApplicationRepositoryPort;
import com.coopcredit.domain.ports.out.RiskCentralPort;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;



@Service
public class EvaluateCreditApplicationUseCase implements CreditApplicationUseCases {

    private final CreditApplicationRepositoryPort creditRepo;
    private final AfiliateRepositoryPort afiliateRepo;
    private final RiskCentralPort riskCentral;

    public EvaluateCreditApplicationUseCase(CreditApplicationRepositoryPort creditRepo,
                                            AfiliateRepositoryPort afiliateRepo,
                                            RiskCentralPort riskCentral) {
        this.creditRepo = creditRepo;
        this.afiliateRepo = afiliateRepo;
        this.riskCentral = riskCentral;
    }

    

    @Override
    @Transactional
    public CreditApplication evaluateCreditApplication(Long applicationId) {

        
        CreditApplication application = creditRepo.findById(applicationId)
                .orElseThrow(() -> new NotFoundException("Solicitud no encontrada: " + applicationId));

        if (application.getEstado() != CreditApplicationStatus.PENDIENTE) {
            throw new ValidationException("La solicitud no está en estado PENDIENTE.");
        }

        
        Afiliate afiliate = afiliateRepo.findById(application.getAfiliateId())
                .orElseThrow(() -> new NotFoundException("Afiliado no encontrado: " + application.getAfiliateId()));

        if (!afiliate.isActive()) {
            throw new ValidationException("El afiliado está INACTIVO y no puede ser evaluado.");
        }

        
        RiskEvaluation evaluation = riskCentral.evaluateRisk(
                afiliate.getDocumento(),
                application.getMontoSolicitado(),
                application.getPlazoMeses()
        );

        
        EvaluationDecision decision = applyBusinessRules(afiliate, application, evaluation);

        
        application.applyEvaluation(evaluation, decision.approved, decision.reason);

        
        creditRepo.update(application);

        return application;
    }

    

    
    private EvaluationDecision applyBusinessRules(Afiliate afiliate,
                                                CreditApplication application,
                                                RiskEvaluation evaluation) {

        
        if (evaluation.getNivelRiesgo() == RiskLevel.ALTO) {
            return EvaluationDecision.reject("Riesgo alto según central de riesgo.");
        }

        
        if (evaluation.getScore() < 450) {
            return EvaluationDecision.reject("Score muy bajo (mínimo 450).");
        }

        
        int monthsAfiliated = afiliate.monthsSinceAffiliation(null);
        if (monthsAfiliated < 6) {
            return EvaluationDecision.reject("Afiliado con antigüedad menor a 6 meses.");
        }

        
        BigDecimal cuota = application.calcularCuotaMensual();
        BigDecimal maxCuota = afiliate.getSalario().multiply(BigDecimal.valueOf(0.35));

        if (cuota.compareTo(maxCuota) > 0) {
            return EvaluationDecision.reject("Capacidad de pago insuficiente (cuota supera el 35% del salario).");
        }

        
        BigDecimal maxMonto = afiliate.getSalario().multiply(BigDecimal.valueOf(10));

        if (application.getMontoSolicitado().compareTo(maxMonto) > 0) {
            return EvaluationDecision.reject("Monto solicitado excede el máximo permitido (10 salarios).");
        }

        
        return EvaluationDecision.approve();
    }

    @Override
    public CreditApplication createCreditApplication(Long afiliateId,
                                                    BigDecimal montoSolicitado,
                                                    int plazoMeses,
                                                    BigDecimal tasaPropuesta) {

        Afiliate afiliate = afiliateRepo.findById(afiliateId)
                .orElseThrow(() -> new NotFoundException("Afiliado no encontrado: " + afiliateId));

        if (!afiliate.isActive()) {
            throw new ValidationException("Afiliado inactivo. No puede generar solicitudes.");
        }

        CreditApplication app = CreditApplication.create(afiliateId, montoSolicitado, plazoMeses, tasaPropuesta);
        return creditRepo.save(app);
    }

    @Override
    public Optional<CreditApplication> findById(Long id) {
        return creditRepo.findById(id);
    }

    @Override
    public List<CreditApplication> findByAfiliateId(Long afiliateId) {
        return creditRepo.findByAfiliateId(afiliateId);
    }

    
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