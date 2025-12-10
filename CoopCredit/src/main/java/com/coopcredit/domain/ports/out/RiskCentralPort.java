package com.coopcredit.domain.ports.out;

import com.coopcredit.domain.model.RiskEvaluation;
import java.math.BigDecimal;

public interface RiskCentralPort {
    RiskEvaluation evaluateRisk(String documento, BigDecimal monto, int plazo);
}