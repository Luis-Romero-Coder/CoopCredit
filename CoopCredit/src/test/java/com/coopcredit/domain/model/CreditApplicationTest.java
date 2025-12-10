package com.coopcredit.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Credit Application Domain Model Tests")
class CreditApplicationTest {

    private Affiliate createTestAffiliate() {
        return Affiliate.create(
                UUID.randomUUID(),
                "1017654311",
                "Juan Perez",
                new BigDecimal("2000000"),
                LocalDate.now().minusMonths(12)
        );
    }

    @Test
    @DisplayName("Should create credit application with valid data")
    void testCreateCreditApplicationSuccess() {
        UUID id = UUID.randomUUID();
        Affiliate affiliate = createTestAffiliate();
        BigDecimal amount = new BigDecimal("5000000");
        int termMonths = 36;
        BigDecimal rate = new BigDecimal("5.5");

        CreditApplication app = CreditApplication.create(id, affiliate, amount, termMonths, rate);

        assertNotNull(app);
        assertEquals(id, app.getId());
        assertEquals(affiliate, app.getAffiliate());
        assertEquals(amount, app.getMontoSolicitado());
        assertEquals(termMonths, app.getPlazoMeses());
        assertEquals(ApplicationStatus.PENDIENTE, app.getStatus());
    }

    @Test
    @DisplayName("Should reject credit application with zero amount")
    void testCreateCreditApplicationWithZeroAmount() {
        Affiliate affiliate = createTestAffiliate();
        BigDecimal amount = BigDecimal.ZERO;

        assertThrows(IllegalArgumentException.class, () ->
                CreditApplication.create(UUID.randomUUID(), affiliate, amount, 36, new BigDecimal("5.5"))
        );
    }

    @Test
    @DisplayName("Should reject credit application with invalid term")
    void testCreateCreditApplicationWithInvalidTerm() {
        Affiliate affiliate = createTestAffiliate();
        BigDecimal amount = new BigDecimal("5000000");

        assertThrows(IllegalArgumentException.class, () ->
                CreditApplication.create(UUID.randomUUID(), affiliate, amount, 5, new BigDecimal("5.5"))
        );
    }

    @Test
    @DisplayName("Should approve credit application")
    void testApproveCreditApplication() {
        CreditApplication app = CreditApplication.create(
                UUID.randomUUID(),
                createTestAffiliate(),
                new BigDecimal("5000000"),
                36,
                new BigDecimal("5.5")
        );

        RiskEvaluation evaluation = RiskEvaluation.of(
                "1017654311",
                750,
                RiskLevel.LOW,
                "Excellent credit profile"
        );

        app.approve(evaluation);

        assertEquals(ApplicationStatus.APROBADO, app.getStatus());
        assertNotNull(app.getEvaluacion());
    }

    @Test
    @DisplayName("Should reject credit application")
    void testRejectCreditApplication() {
        CreditApplication app = CreditApplication.create(
                UUID.randomUUID(),
                createTestAffiliate(),
                new BigDecimal("5000000"),
                36,
                new BigDecimal("5.5")
        );

        RiskEvaluation evaluation = RiskEvaluation.of(
                "1017654311",
                350,
                RiskLevel.HIGH,
                "High credit risk profile"
        );

        app.reject(evaluation, "Insufficient credit history");

        assertEquals(ApplicationStatus.RECHAZADO, app.getStatus());
        assertEquals("Insufficient credit history", app.getRejectionReason());
    }

    @Test
    @DisplayName("Should calculate monthly payment")
    void testCalculateMonthlyPayment() {
        CreditApplication app = CreditApplication.create(
                UUID.randomUUID(),
                createTestAffiliate(),
                new BigDecimal("3600000"),
                36,
                new BigDecimal("5.5")
        );

        BigDecimal monthlyPayment = app.calculateMonthlyPayment();

        assertEquals(new BigDecimal("100000"), monthlyPayment);
    }
}