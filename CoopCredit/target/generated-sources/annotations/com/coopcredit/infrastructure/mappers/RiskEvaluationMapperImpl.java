package com.coopcredit.infrastructure.mappers;

import com.coopcredit.domain.model.RiskEvaluation;
import com.coopcredit.domain.model.RiskLevel;
import com.coopcredit.infrastructure.entities.RiskEvaluationEntity;
import java.time.LocalDate;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-12-11T17:52:18-0500",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251118-1623, environment: Java 21.0.9 (Eclipse Adoptium)"
)
@Component
public class RiskEvaluationMapperImpl implements RiskEvaluationMapper {

    @Override
    public RiskEvaluationEntity riskToEntity(RiskEvaluation risk) {
        if ( risk == null ) {
            return null;
        }

        RiskEvaluationEntity riskEvaluationEntity = new RiskEvaluationEntity();

        if ( risk.getNivelRiesgo() != null ) {
            riskEvaluationEntity.setRiskLevel( risk.getNivelRiesgo().name() );
        }
        riskEvaluationEntity.setDetail( risk.getDetalle() );
        riskEvaluationEntity.setId( risk.getId() );
        riskEvaluationEntity.setScore( risk.getScore() );

        return riskEvaluationEntity;
    }

    @Override
    public RiskEvaluation entityToRisk(RiskEvaluationEntity entity) {
        if ( entity == null ) {
            return null;
        }

        RiskLevel nivelRiesgo = null;
        String detalle = null;
        Long id = null;
        int score = 0;

        if ( entity.getRiskLevel() != null ) {
            nivelRiesgo = Enum.valueOf( RiskLevel.class, entity.getRiskLevel() );
        }
        detalle = entity.getDetail();
        id = entity.getId();
        if ( entity.getScore() != null ) {
            score = entity.getScore();
        }

        String documento = null;
        LocalDate evaluatedAt = null;

        RiskEvaluation riskEvaluation = new RiskEvaluation( id, documento, score, nivelRiesgo, detalle, evaluatedAt );

        return riskEvaluation;
    }
}
