package com.coopcredit.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Affiliate Domain Model Tests")
class AffiliateTest {

    @Test
    @DisplayName("Should create affiliate with valid data")
    void testCreateAffiliateSuccess() {
        UUID id = UUID.randomUUID();
        String documento = "1017654311";
        String nombre = "Juan Perez";
        BigDecimal salario = new BigDecimal("2000000");
        LocalDate joinedAt = LocalDate.now().minusMonths(12);

        Affiliate affiliate = Affiliate.create(id, documento, nombre, salario, joinedAt);

        assertNotNull(affiliate);
        assertEquals(id, affiliate.getId());
        assertEquals(documento, affiliate.getDocumento());
        assertEquals(nombre, affiliate.getNombre());
        assertEquals(salario, affiliate.getSalario());
        assertEquals(AffiliateStatus.ACTIVE, affiliate.getStatus());
    }

    @Test
    @DisplayName("Should reject affiliate with invalid salary")
    void testCreateAffiliateWithInvalidSalary() {
        UUID id = UUID.randomUUID();
        String documento = "1017654311";
        String nombre = "Juan Perez";
        BigDecimal salario = new BigDecimal("-1000");

        assertThrows(IllegalArgumentException.class, () ->
                Affiliate.create(id, documento, nombre, salario, LocalDate.now())
        );
    }

    @Test
    @DisplayName("Should reject affiliate with empty document")
    void testCreateAffiliateWithEmptyDocument() {
        UUID id = UUID.randomUUID();
        String documento = "";
        String nombre = "Juan Perez";
        BigDecimal salario = new BigDecimal("2000000");

        assertThrows(IllegalArgumentException.class, () ->
                Affiliate.create(id, documento, nombre, salario, LocalDate.now())
        );
    }

    @Test
    @DisplayName("Should deactivate affiliate")
    void testDeactivateAffiliate() {
        Affiliate affiliate = Affiliate.create(
                UUID.randomUUID(),
                "1017654311",
                "Juan Perez",
                new BigDecimal("2000000"),
                LocalDate.now()
        );

        affiliate.deactivate();

        assertEquals(AffiliateStatus.INACTIVE, affiliate.getStatus());
    }

    @Test
    @DisplayName("Should check if affiliate is eligible for credit")
    void testIsEligibleForCredit() {
        Affiliate active = Affiliate.create(
                UUID.randomUUID(),
                "1017654311",
                "Juan Perez",
                new BigDecimal("2000000"),
                LocalDate.now()
        );

        assertTrue(active.isEligibleForCredit());

        active.deactivate();
        assertFalse(active.isEligibleForCredit());
    }

    @Test
    @DisplayName("Should verify minimum affiliation period")
    void testMinimumAffiliationPeriod() {
        LocalDate recentJoin = LocalDate.now().minusMonths(2);
        Affiliate affiliate = Affiliate.create(
                UUID.randomUUID(),
                "1017654311",
                "Juan Perez",
                new BigDecimal("2000000"),
                recentJoin
        );

        assertFalse(affiliate.hasMinimumAffiliationPeriod(6));
    }
}