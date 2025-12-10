package com.coopcredit.application.usecases;

import com.coopcredit.domain.model.Affiliate;
import com.coopcredit.domain.model.CreditApplication;
import com.coopcredit.domain.model.RiskLevel;
import com.coopcredit.domain.ports.in.CreditApplicationUseCases;
import com.coopcredit.domain.ports.out.AffiliateRepositoryPort;
import com.coopcredit.domain.ports.out.CreditApplicationRepositoryPort;
import com.coopcredit.domain.ports.out.RiskCentralPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("Create Credit Application Use Case Tests")
class CreateCreditApplicationUseCaseTest {

    @Mock
    private AffiliateRepositoryPort affiliateRepository;

    @Mock
    private CreditApplicationRepositoryPort creditRepository;

    @Mock
    private RiskCentralPort riskCentralPort;

    private CreditApplicationUseCases creditApplicationUseCases;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        creditApplicationUseCases = new CreateCreditApplicationUseCaseImpl(
                affiliateRepository,
                creditRepository,
                riskCentralPort
        );
    }

    @Test
    @DisplayName("Should create credit application successfully")
    void testCreateCreditApplicationSuccess() {
        UUID affiliateId = UUID.randomUUID();
        Affiliate affiliate = Affiliate.create(
                affiliateId,
                "1017654311",
                "Juan Perez",
                new BigDecimal("2000000"),
                LocalDate.now().minusMonths(12)
        );

        when(affiliateRepository.findById(affiliateId)).thenReturn(Optional.of(affiliate));
        when(creditRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        CreditApplication result = creditApplicationUseCases.createCreditApplication(
                affiliateId,
                new BigDecimal("5000000"),
                36,
                new BigDecimal("5.5")
        );

        assertNotNull(result);
        assertEquals(affiliateId, result.getAffiliate().getId());
        verify(affiliateRepository, times(1)).findById(affiliateId);
        verify(creditRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("Should throw exception when affiliate not found")
    void testCreateCreditApplicationAffiliateNotFound() {
        UUID affiliateId = UUID.randomUUID();

        when(affiliateRepository.findById(affiliateId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                creditApplicationUseCases.createCreditApplication(
                        affiliateId,
                        new BigDecimal("5000000"),
                        36,
                        new BigDecimal("5.5")
                )
        );

        verify(affiliateRepository, times(1)).findById(affiliateId);
        verify(creditRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when affiliate is inactive")
    void testCreateCreditApplicationAffiliateInactive() {
        UUID affiliateId = UUID.randomUUID();
        Affiliate affiliate = Affiliate.create(
                affiliateId,
                "1017654311",
                "Juan Perez",
                new BigDecimal("2000000"),
                LocalDate.now().minusMonths(12)
        );
        affiliate.deactivate();

        when(affiliateRepository.findById(affiliateId)).thenReturn(Optional.of(affiliate));

        assertThrows(IllegalArgumentException.class, () ->
                creditApplicationUseCases.createCreditApplication(
                        affiliateId,
                        new BigDecimal("5000000"),
                        36,
                        new BigDecimal("5.5")
                )
        );
    }
}