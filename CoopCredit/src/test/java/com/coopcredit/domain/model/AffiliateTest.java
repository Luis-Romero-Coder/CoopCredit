package com.coopcredit.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


import java.math.BigDecimal;
import java.time.LocalDate;


import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Afiliate Domain Model Tests")
class AfiliateTest {

    @Test
    @DisplayName("Should create afiliate with valid data")
    void testCreateAfiliateSuccess() {
        Long id = 1L;
        String documento = "1017654311";
        String nombre = "Juan Perez";
        BigDecimal salario = new BigDecimal("2000000");
        LocalDate joinedAt = LocalDate.now().minusMonths(12);

        Afiliate afiliate = Afiliate.create(id, documento, nombre, salario, joinedAt);

        assertNotNull(afiliate);
        assertEquals(id, afiliate.getId());
        assertEquals(documento, afiliate.getDocumento());
        assertEquals(nombre, afiliate.getNombre());
        assertEquals(salario, afiliate.getSalario());
        assertEquals(AffiliateStatus.ACTIVO, afiliate.getEstado());
    }

    @Test
    @DisplayName("Should reject afiliate with invalid salary")
    void testCreateAfiliateWithInvalidSalary() {
        Long id = 1L;
        String documento = "1017654311";
        String nombre = "Juan Perez";
        BigDecimal salario = new BigDecimal("-1000");

        assertThrows(IllegalArgumentException.class, () ->
                Afiliate.create(id, documento, nombre, salario, LocalDate.now())
        );
    }

    @Test
    @DisplayName("Should reject afiliate with empty document")
    void testCreateAfiliateWithEmptyDocument() {
        Long id = 1L;
        String documento = "";
        String nombre = "Juan Perez";
        BigDecimal salario = new BigDecimal("2000000");

        assertThrows(IllegalArgumentException.class, () ->
                Afiliate.create(id, documento, nombre, salario, LocalDate.now())
        );
    }
}



