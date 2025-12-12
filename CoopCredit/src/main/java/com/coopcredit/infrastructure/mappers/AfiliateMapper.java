package com.coopcredit.infrastructure.mappers;

import com.coopcredit.domain.model.Afiliate;
import com.coopcredit.infrastructure.entities.AfiliateEntity;
import com.coopcredit.infrastructure.web.dto.AfiliateRequest;
import com.coopcredit.infrastructure.web.dto.AfiliateResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AfiliateMapper {

    @Mapping(source = "nombre", target = "name")
    @Mapping(source = "documento", target = "document")
    @Mapping(source = "salario", target = "salary")
    @Mapping(source = "fechaAfiliacion", target = "joinedAt")
    @Mapping(source = "estado", target = "status")
    AfiliateEntity afiliateToEntity(Afiliate afiliate);

    @Mapping(source = "name", target = "nombre")
    @Mapping(source = "document", target = "documento")
    @Mapping(source = "salary", target = "salario")
    @Mapping(source = "joinedAt", target = "fechaAfiliacion")
    @Mapping(source = "status", target = "estado")
    Afiliate entityToAfiliate(AfiliateEntity entity);

    @Mapping(source = "nombre", target = "nombre")
    @Mapping(source = "documento", target = "documento")
    @Mapping(source = "salario", target = "salario")
    @Mapping(source = "fechaAfiliacion", target = "joinedAt")
    @Mapping(source = "estado", target = "status")
    AfiliateResponse afiliateToResponse(Afiliate afiliate);

    @Mapping(source = "nombre", target = "nombre")
    @Mapping(source = "documento", target = "documento")
    @Mapping(source = "salario", target = "salario")
    @Mapping(source = "joinedAt", target = "fechaAfiliacion")
    Afiliate requestToAfiliate(AfiliateRequest request);
    
}