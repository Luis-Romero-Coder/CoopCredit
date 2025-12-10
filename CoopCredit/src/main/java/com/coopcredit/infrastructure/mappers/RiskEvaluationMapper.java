package com.coopcredit.infrastructure.mappers;

import com.coopcredit.domain.model.RiskEvaluation;
import com.coopcredit.infrastructure.entities.RiskEvaluationEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RiskEvaluationMapper {

    @Mapping(source = "nivelRiesgo", target = "riskLevel")
    @Mapping(source = "detalle", target = "detail")
    RiskEvaluationEntity riskToEntity(RiskEvaluation risk);

    @Mapping(source = "riskLevel", target = "nivelRiesgo")
    @Mapping(source = "detail", target = "detalle")
    RiskEvaluation entityToRisk(RiskEvaluationEntity entity);
}