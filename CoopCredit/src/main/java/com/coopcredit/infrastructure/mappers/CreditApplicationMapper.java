package com.coopcredit.infrastructure.mappers;

import com.coopcredit.domain.model.CreditApplication;
import com.coopcredit.infrastructure.entities.CreditApplicationEntity;
import com.coopcredit.infrastructure.web.dto.CreditApplicationRequest;
import com.coopcredit.infrastructure.web.dto.CreditApplicationResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {RiskEvaluationMapper.class})
public interface CreditApplicationMapper {

    @Mapping(source = "affiliateId", target = "affiliateId")
    @Mapping(source = "montoSolicitado", target = "amount")
    @Mapping(source = "plazoMeses", target = "termMonths")
    @Mapping(source = "tasaPropuesta", target = "rate")
    @Mapping(source = "fechaSolicitud", target = "requestedAt")
    @Mapping(source = "estado", target = "status")
    @Mapping(source = "evaluacion", target = "evaluation")
    CreditApplicationEntity creditToEntity(CreditApplication credit);

    @Mapping(source = "affiliateId", target = "affiliateId")
    @Mapping(source = "amount", target = "montoSolicitado")
    @Mapping(source = "termMonths", target = "plazoMeses")
    @Mapping(source = "rate", target = "tasaPropuesta")
    @Mapping(source = "requestedAt", target = "fechaSolicitud")
    @Mapping(source = "status", target = "estado")
    @Mapping(source = "evaluation", target = "evaluacion")
    CreditApplication entityToCredit(CreditApplicationEntity entity);

    @Mapping(source = "affiliateId", target = "affiliateId")
    @Mapping(source = "montoSolicitado", target = "amount")
    @Mapping(source = "plazoMeses", target = "termMonths")
    @Mapping(source = "estado", target = "status")
    CreditApplicationResponse creditToResponse(CreditApplication credit);

    CreditApplication requestToCredit(CreditApplicationRequest request);
}