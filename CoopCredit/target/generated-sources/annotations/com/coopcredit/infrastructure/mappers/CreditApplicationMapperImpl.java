package com.coopcredit.infrastructure.mappers;

import com.coopcredit.domain.model.CreditApplication;
import com.coopcredit.domain.model.CreditApplicationStatus;
import com.coopcredit.domain.model.RiskEvaluation;
import com.coopcredit.infrastructure.entities.CreditApplicationEntity;
import com.coopcredit.infrastructure.web.dto.CreditApplicationRequest;
import com.coopcredit.infrastructure.web.dto.CreditApplicationResponse;
import java.math.BigDecimal;
import java.time.LocalDate;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-12-11T17:52:18-0500",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251118-1623, environment: Java 21.0.9 (Eclipse Adoptium)"
)
@Component
public class CreditApplicationMapperImpl implements CreditApplicationMapper {

    @Autowired
    private RiskEvaluationMapper riskEvaluationMapper;

    @Override
    public CreditApplicationEntity creditToEntity(CreditApplication credit) {
        if ( credit == null ) {
            return null;
        }

        CreditApplicationEntity creditApplicationEntity = new CreditApplicationEntity();

        creditApplicationEntity.setAffiliateId( credit.getAfiliateId() );
        if ( credit.getMontoSolicitado() != null ) {
            creditApplicationEntity.setAmount( credit.getMontoSolicitado().doubleValue() );
        }
        creditApplicationEntity.setTermMonths( credit.getPlazoMeses() );
        if ( credit.getTasaPropuesta() != null ) {
            creditApplicationEntity.setRate( credit.getTasaPropuesta().doubleValue() );
        }
        creditApplicationEntity.setRequestedAt( credit.getFechaSolicitud() );
        if ( credit.getEstado() != null ) {
            creditApplicationEntity.setStatus( credit.getEstado().name() );
        }
        creditApplicationEntity.setEvaluation( riskEvaluationMapper.riskToEntity( credit.getEvaluacion() ) );
        creditApplicationEntity.setId( credit.getId() );

        return creditApplicationEntity;
    }

    @Override
    public CreditApplication entityToCredit(CreditApplicationEntity entity) {
        if ( entity == null ) {
            return null;
        }

        Long afiliateId = null;
        BigDecimal montoSolicitado = null;
        int plazoMeses = 0;
        BigDecimal tasaPropuesta = null;
        LocalDate fechaSolicitud = null;
        CreditApplicationStatus estado = null;
        RiskEvaluation evaluacion = null;
        Long id = null;

        afiliateId = entity.getAffiliateId();
        if ( entity.getAmount() != null ) {
            montoSolicitado = BigDecimal.valueOf( entity.getAmount() );
        }
        if ( entity.getTermMonths() != null ) {
            plazoMeses = entity.getTermMonths();
        }
        if ( entity.getRate() != null ) {
            tasaPropuesta = BigDecimal.valueOf( entity.getRate() );
        }
        fechaSolicitud = entity.getRequestedAt();
        if ( entity.getStatus() != null ) {
            estado = Enum.valueOf( CreditApplicationStatus.class, entity.getStatus() );
        }
        evaluacion = riskEvaluationMapper.entityToRisk( entity.getEvaluation() );
        id = entity.getId();

        String motivoRechazo = null;

        CreditApplication creditApplication = new CreditApplication( id, afiliateId, montoSolicitado, plazoMeses, tasaPropuesta, fechaSolicitud, estado, evaluacion, motivoRechazo );

        return creditApplication;
    }

    @Override
    public CreditApplicationResponse creditToResponse(CreditApplication credit) {
        if ( credit == null ) {
            return null;
        }

        CreditApplicationResponse creditApplicationResponse = new CreditApplicationResponse();

        creditApplicationResponse.setAffiliateId( credit.getAfiliateId() );
        creditApplicationResponse.setAmount( credit.getMontoSolicitado() );
        creditApplicationResponse.setTermMonths( credit.getPlazoMeses() );
        if ( credit.getEstado() != null ) {
            creditApplicationResponse.setStatus( credit.getEstado().name() );
        }
        creditApplicationResponse.setId( credit.getId() );

        return creditApplicationResponse;
    }

    @Override
    public CreditApplication requestToCredit(CreditApplicationRequest request) {
        if ( request == null ) {
            return null;
        }

        Long afiliateId = null;

        afiliateId = request.getAfiliateId();

        Long id = null;
        BigDecimal montoSolicitado = null;
        int plazoMeses = 0;
        BigDecimal tasaPropuesta = null;
        LocalDate fechaSolicitud = null;
        CreditApplicationStatus estado = null;
        RiskEvaluation evaluacion = null;
        String motivoRechazo = null;

        CreditApplication creditApplication = new CreditApplication( id, afiliateId, montoSolicitado, plazoMeses, tasaPropuesta, fechaSolicitud, estado, evaluacion, motivoRechazo );

        return creditApplication;
    }
}
