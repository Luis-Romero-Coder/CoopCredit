package com.coopcredit.domain.model;


import java.time.LocalDate;
import java.util.Objects;


import com.coopcredit.domain.exception.ValidationException;

public class RiskEvaluation {
    private final Long id;
    private final String documento;
    private final int score;
    private final RiskLevel nivelRiesgo;
    private final String detalle;
    private final LocalDate evaluatedAt;

    public RiskEvaluation(Long id, String documento, int score, RiskLevel nivelRiesgo, String detalle, LocalDate evaluatedAt) {
        validate(documento, score, nivelRiesgo);
        this.id = id;
        this.documento = documento;
        this.score = score;
        this.nivelRiesgo = nivelRiesgo;
        this.detalle = detalle == null ? "" : detalle;
        this.evaluatedAt = evaluatedAt == null ? LocalDate.now() : evaluatedAt;
    }

    public static RiskEvaluation of(String documento, int score, RiskLevel nivelRiesgo, String detalle) {
        return new RiskEvaluation(null, documento, score, nivelRiesgo, detalle, null);
    }

    public static RiskEvaluation of(Long id, String documento, int score, RiskLevel nivelRiesgo, String detalle, LocalDate evaluatedAt) {
        return new RiskEvaluation(id, documento, score, nivelRiesgo, detalle, evaluatedAt);
    }

    private void validate(String documento, int score, RiskLevel nivelRiesgo) {
        if (documento == null || documento.isBlank()) {
            throw new ValidationException("Documento de evaluación es obligatorio.");
        }
        if (score < 300 || score > 950) {
            throw new ValidationException("Score debe estar entre 300 y 950.");
        }
        if (nivelRiesgo == null) {
            throw new ValidationException("Nivel de riesgo es obligatorio.");
        }
    }

    public Long getId() {
        return id;
    }

    public String getDocumento() {
        return documento;
    }

    public int getScore() {
        return score;
    }

    public RiskLevel getNivelRiesgo() {
        return nivelRiesgo;
    }

    public String getDetalle() {
        return detalle;
    }

    public LocalDate getEvaluatedAt() {
        return evaluatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        RiskEvaluation that = (RiskEvaluation) o;
        return score == that.score && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, score);
    }

    @Override
    public String toString() {
        return "RiskEvaluation{" +
                "id=" + id +
                ", documento='" + documento + '\'' +
                ", score=" + score +
                ", nivelRiesgo=" + nivelRiesgo +
                ", detalle='" + detalle + '\'' +
                ", evaluatedAt=" + evaluatedAt +
                '}';
    }
}