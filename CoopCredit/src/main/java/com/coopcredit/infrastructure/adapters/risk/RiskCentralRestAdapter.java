package com.coopcredit.infrastructure.adapters.risk;

import com.coopcredit.domain.model.RiskEvaluation;
import com.coopcredit.domain.model.RiskLevel;
import com.coopcredit.domain.ports.out.RiskCentralPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

@Service
public class RiskCentralRestAdapter implements RiskCentralPort {

    @Value("${app.risk-central.url:http://risk-central:8081}")
    private String riskCentralUrl;

    private final RestTemplate restTemplate;

    public RiskCentralRestAdapter(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public RiskEvaluation evaluateRisk(String documento, BigDecimal monto, int plazo) {
        RiskEvaluationRequest request = new RiskEvaluationRequest(documento, monto.longValue(), plazo);

        try {
            RiskEvaluationResponse response = restTemplate.postForObject(
                    riskCentralUrl + "/risk-evaluation",
                    request,
                    RiskEvaluationResponse.class);

            if (response == null) {
                throw new RuntimeException("Empty response from risk central");
            }

            return RiskEvaluation.of(
                    documento,
                    response.getScore(),
                    RiskLevel.valueOf(response.getNivelRiesgo()),
                    response.getDetalle());
        } catch (Exception e) {
            throw new RuntimeException("Error evaluating risk: " + e.getMessage(), e);
        }
    }

    // DTOs para comunicación con risk-central
    public static class RiskEvaluationRequest {
        private String documento;
        private Long monto;
        private Integer plazo;

        public RiskEvaluationRequest(String documento, Long monto, Integer plazo) {
            this.documento = documento;
            this.monto = monto;
            this.plazo = plazo;
        }

        public String getDocumento() {
            return documento;
        }

        public Long getMonto() {
            return monto;
        }

        public Integer getPlazo() {
            return plazo;
        }
    }

    public static class RiskEvaluationResponse {
        private String documento;
        private Integer score;
        private String nivelRiesgo;
        private String detalle;

        public String getDocumento() {
            return documento;
        }

        public void setDocumento(String documento) {
            this.documento = documento;
        }

        public Integer getScore() {
            return score;
        }

        public void setScore(Integer score) {
            this.score = score;
        }

        public String getNivelRiesgo() {
            return nivelRiesgo;
        }

        public void setNivelRiesgo(String nivelRiesgo) {
            this.nivelRiesgo = nivelRiesgo;
        }

        public String getDetalle() {
            return detalle;
        }

        public void setDetalle(String detalle) {
            this.detalle = detalle;
        }
    }
}