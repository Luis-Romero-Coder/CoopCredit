package com.coopcredit.riskcentralmock.service;

import com.coopcredit.riskcentralmock.controller.RiskEvaluationController;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class RiskScoringService {

    private static final Map<String, Integer> SCORE_CACHE = new HashMap<>();

    public RiskEvaluationController.RiskEvaluationResponse evaluateRisk(String documento, Long monto, Integer plazo) {
        // Genera un score consistente para cada documento
        Integer score = SCORE_CACHE.computeIfAbsent(documento, doc -> generateConsistentScore(doc));

        // Determine risk level based on score
        String nivelRiesgo = determineRiskLevel(score);
        String detalle = generateDetail(score, nivelRiesgo);

        return new RiskEvaluationController.RiskEvaluationResponse(documento, score, nivelRiesgo, detalle);
    }

    private Integer generateConsistentScore(String documento) {
        // Usa el documento como seed para generar un score consistente
        int seed = documento.hashCode() % 1000;
        if (seed < 0) seed += 1000;

        // Mapea el seed a un rango entre 300 y 950
        return 300 + (seed % 651);
    }

    private String determineRiskLevel(Integer score) {
        if (score <= 500) {
            return "ALTO";
        } else if (score <= 700) {
            return "MEDIO";
        } else {
            return "BAJO";
        }
    }

    private String generateDetail(Integer score, String nivelRiesgo) {
        return switch (nivelRiesgo) {
            case "ALTO" -> "Perfil de alto riesgo crediticio. Historial crediticio adverso.";
            case "MEDIO" -> "Perfil de riesgo moderado. Historial crediticio regular.";
            case "BAJO" -> "Perfil de bajo riesgo crediticio. Excelente historial crediticio.";
            default -> "Evaluación de riesgo indeterminada.";
        };
    }
}