package com.coopcredit.infrastructure.mappers;

import com.coopcredit.domain.model.Affiliate;
import com.coopcredit.infrastructure.entities.AffiliateEntity;
import com.coopcredit.infrastructure.web.dto.AffiliateRequest;
import com.coopcredit.infrastructure.web.dto.AffiliateResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AffiliateMapper {

    @Mapping(source = "nombre", target = "nombre")
    @Mapping(source = "documento", target = "documento")
    @Mapping(source = "salario", target = "salario")
    @Mapping(source = "fechaAfiliacion", target = "joinedAt")
    @Mapping(source = "estado", target = "status")
    AffiliateEntity affiliateToEntity(Affiliate affiliate);

    @Mapping(source = "nombre", target = "nombre")
    @Mapping(source = "documento", target = "documento")
    @Mapping(source = "salario", target = "salario")
    @Mapping(source = "joinedAt", target = "fechaAfiliacion")
    @Mapping(source = "status", target = "estado")
    Affiliate entityToAffiliate(AffiliateEntity entity);

    @Mapping(source = "nombre", target = "nombre")
    @Mapping(source = "documento", target = "documento")
    @Mapping(source = "salario", target = "salario")
    @Mapping(source = "joinedAt", target = "joinedAt")
    AffiliateResponse affiliateToResponse(Affiliate affiliate);

    Affiliate requestToAffiliate(AffiliateRequest request);
}