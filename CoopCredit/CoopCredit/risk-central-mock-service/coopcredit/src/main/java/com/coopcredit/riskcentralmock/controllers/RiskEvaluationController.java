package com.coopcredit.riskcentralmock.controller;

import com.coopcredit.riskcentralmock.service.RiskScoringService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.math.BigDecimal;

@RestController
@RequestMapping("/risk-evaluation")
public class RiskEvaluationController {

    private final RiskScoringService scoringService;

    public RiskEvaluationController(RiskScoringService scoringService) {
        this.scoringService = scoringService;
    }

    @PostMapping
    public ResponseEntity<RiskEvaluationResponse> evaluateRisk(@Valid @RequestBody RiskEvaluationRequest request) {
        RiskEvaluationResponse response = scoringService.evaluateRisk(
                request.getDocumento(),
                request.getMonto(),
                request.getPlazo()
        );
        return ResponseEntity.ok(response);
    }

    public static class RiskEvaluationRequest {
        private String documento;
        private Long monto;
        private Integer plazo;

        public String getDocumento() { return documento; }
        public void setDocumento(String documento) { this.documento = documento; }

        public Long getMonto() { return monto; }
        public void setMonto(Long monto) { this.monto = monto; }

        public Integer getPlazo() { return plazo; }
        public void setPlazo(Integer plazo) { this.plazo = plazo; }
    }

    public static class RiskEvaluationResponse {
        private String documento;
        private Integer score;
        private String nivelRiesgo;
        private String detalle;

        public RiskEvaluationResponse(String documento, Integer score, String nivelRiesgo, String detalle) {
            this.documento = documento;
            this.score = score;
            this.nivelRiesgo = nivelRiesgo;
            this.detalle = detalle;
        }

        public String getDocumento() { return documento; }
        public void setDocumento(String documento) { this.documento = documento; }

        public Integer getScore() { return score; }
        public void setScore(Integer score) { this.score = score; }

        public String getNivelRiesgo() { return nivelRiesgo; }
        public void setNivelRiesgo(String nivelRiesgo) { this.nivelRiesgo = nivelRiesgo; }

        public String getDetalle() { return detalle; }
        public void setDetalle(String detalle) { this.detalle = detalle; }
    }
}