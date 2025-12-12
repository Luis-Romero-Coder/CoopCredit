package com.coopcredit.domain.ports.in;

import com.coopcredit.domain.model.CreditApplication;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;



public interface CreditApplicationUseCases {

    
    CreditApplication createCreditApplication(Long afiliateId,
                                            BigDecimal montoSolicitado,
                                            int plazoMeses,
                                            BigDecimal tasaPropuesta);

    
    CreditApplication evaluateCreditApplication(Long applicationId);

    
    Optional<CreditApplication> findById(Long id);

    
    List<CreditApplication> findByAfiliateId(Long afiliateId);
}
