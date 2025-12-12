package com.coopcredit.infrastructure.mappers;

import com.coopcredit.domain.model.AffiliateStatus;
import com.coopcredit.domain.model.Afiliate;
import com.coopcredit.infrastructure.entities.AfiliateEntity;
import com.coopcredit.infrastructure.web.dto.AfiliateRequest;
import com.coopcredit.infrastructure.web.dto.AfiliateResponse;
import java.math.BigDecimal;
import java.time.LocalDate;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-12-11T17:52:18-0500",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251118-1623, environment: Java 21.0.9 (Eclipse Adoptium)"
)
@Component
public class AfiliateMapperImpl implements AfiliateMapper {

    @Override
    public AfiliateEntity afiliateToEntity(Afiliate afiliate) {
        if ( afiliate == null ) {
            return null;
        }

        AfiliateEntity afiliateEntity = new AfiliateEntity();

        afiliateEntity.setName( afiliate.getNombre() );
        afiliateEntity.setDocument( afiliate.getDocumento() );
        if ( afiliate.getSalario() != null ) {
            afiliateEntity.setSalary( afiliate.getSalario().doubleValue() );
        }
        afiliateEntity.setJoinedAt( afiliate.getFechaAfiliacion() );
        if ( afiliate.getEstado() != null ) {
            afiliateEntity.setStatus( afiliate.getEstado().name() );
        }
        afiliateEntity.setId( afiliate.getId() );

        return afiliateEntity;
    }

    @Override
    public Afiliate entityToAfiliate(AfiliateEntity entity) {
        if ( entity == null ) {
            return null;
        }

        String nombre = null;
        String documento = null;
        BigDecimal salario = null;
        LocalDate fechaAfiliacion = null;
        AffiliateStatus estado = null;
        Long id = null;

        nombre = entity.getName();
        documento = entity.getDocument();
        if ( entity.getSalary() != null ) {
            salario = BigDecimal.valueOf( entity.getSalary() );
        }
        fechaAfiliacion = entity.getJoinedAt();
        if ( entity.getStatus() != null ) {
            estado = Enum.valueOf( AffiliateStatus.class, entity.getStatus() );
        }
        id = entity.getId();

        Afiliate afiliate = new Afiliate( id, documento, nombre, salario, fechaAfiliacion, estado );

        return afiliate;
    }

    @Override
    public AfiliateResponse afiliateToResponse(Afiliate afiliate) {
        if ( afiliate == null ) {
            return null;
        }

        AfiliateResponse afiliateResponse = new AfiliateResponse();

        afiliateResponse.setNombre( afiliate.getNombre() );
        afiliateResponse.setDocumento( afiliate.getDocumento() );
        afiliateResponse.setSalario( afiliate.getSalario() );
        afiliateResponse.setJoinedAt( afiliate.getFechaAfiliacion() );
        if ( afiliate.getEstado() != null ) {
            afiliateResponse.setStatus( afiliate.getEstado().name() );
        }
        afiliateResponse.setId( afiliate.getId() );

        return afiliateResponse;
    }

    @Override
    public Afiliate requestToAfiliate(AfiliateRequest request) {
        if ( request == null ) {
            return null;
        }

        String nombre = null;
        String documento = null;
        BigDecimal salario = null;
        LocalDate fechaAfiliacion = null;

        nombre = request.getNombre();
        documento = request.getDocumento();
        salario = request.getSalario();
        fechaAfiliacion = request.getJoinedAt();

        Long id = null;
        AffiliateStatus estado = null;

        Afiliate afiliate = new Afiliate( id, documento, nombre, salario, fechaAfiliacion, estado );

        return afiliate;
    }
}
