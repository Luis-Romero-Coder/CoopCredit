package com.coopcredit.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

import com.coopcredit.domain.exception.ValidationException;

public class CreditApplication {
    private final UUID id;
    private final UUID affiliateId;
    private BigDecimal montoSolicitado;
    private int plazoMeses;
    private BigDecimal tasaPropuesta; // porcentaje, por ejemplo 12.5
    private final OffsetDateTime fechaSolicitud;
    private CreditApplicationStatus estado;
    private RiskEvaluation evaluacion;
    private String motivoRechazo;

    private CreditApplication(UUID id,
                            UUID affiliateId,
                            BigDecimal montoSolicitado,
                            int plazoMeses,
                            BigDecimal tasaPropuesta,
                            OffsetDateTime fechaSolicitud,
                            CreditApplicationStatus estado,
                            RiskEvaluation evaluacion,
                            String motivoRechazo) {
        if (affiliateId == null) throw new ValidationException("affiliateId es obligatorio.");
        this.id = id == null ? UUID.randomUUID() : id;
        this.affiliateId = affiliateId;
        setMontoSolicitado(montoSolicitado);
        setPlazoMeses(plazoMeses);
        setTasaPropuesta(tasaPropuesta);
        this.fechaSolicitud = fechaSolicitud == null ? OffsetDateTime.now() : fechaSolicitud;
        this.estado = estado == null ? CreditApplicationStatus.PENDIENTE : estado;
        this.evaluacion = evaluacion;
        this.motivoRechazo = motivoRechazo;
    }

    public static CreditApplication create(UUID affiliateId, BigDecimal montoSolicitado, int plazoMeses, BigDecimal tasaPropuesta) {
        return new CreditApplication(null, affiliateId, montoSolicitado, plazoMeses, tasaPropuesta, null, null, null, null);
    }

    public UUID getId() {
        return id;
    }

    public UUID getAffiliateId() {
        return affiliateId;
    }

    public BigDecimal getMontoSolicitado() {
        return montoSolicitado;
    }

    public void setMontoSolicitado(BigDecimal montoSolicitado) {
        if (montoSolicitado == null) throw new ValidationException("Monto solicitado es obligatorio.");
        if (montoSolicitado.compareTo(BigDecimal.ZERO) <= 0) throw new ValidationException("Monto debe ser mayor que 0.");
        this.montoSolicitado = montoSolicitado.setScale(2, RoundingMode.HALF_UP);
    }

    public int getPlazoMeses() {
        return plazoMeses;
    }

    public void setPlazoMeses(int plazoMeses) {
        if (plazoMeses <= 0) throw new ValidationException("Plazo debe ser mayor que 0.");
        this.plazoMeses = plazoMeses;
    }

    public BigDecimal getTasaPropuesta() {
        return tasaPropuesta;
    }

    public void setTasaPropuesta(BigDecimal tasaPropuesta) {
        if (tasaPropuesta == null) throw new ValidationException("Tasa propuesta es obligatoria.");
        if (tasaPropuesta.compareTo(BigDecimal.ZERO) < 0) throw new ValidationException("Tasa no puede ser negativa.");
        this.tasaPropuesta = tasaPropuesta.setScale(4, RoundingMode.HALF_UP);
    }

    public OffsetDateTime getFechaSolicitud() {
        return fechaSolicitud;
    }

    public CreditApplicationStatus getEstado() {
        return estado;
    }

    public RiskEvaluation getEvaluacion() {
        return evaluacion;
    }

    public String getMotivoRechazo() {
        return motivoRechazo;
    }

    /**
     * Calcula la cuota mensual simple (anual tasa / 12, fórmula de amortización básica).
     * Se asume tasaPropuesta en porcentaje anual (p. ej. 12.5).
     */
    public BigDecimal calcularCuotaMensual() {
        // Convertir tasa anual % a tasa mensual decimal
        BigDecimal tasaMensual = tasaPropuesta.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);

        if (tasaMensual.compareTo(BigDecimal.ZERO) == 0) {
            return montoSolicitado.divide(BigDecimal.valueOf(plazoMeses), 2, RoundingMode.HALF_UP);
        }

        // cuota = P * r / (1 - (1+r)^-n)
        BigDecimal onePlusRPowN = (BigDecimal.ONE.add(tasaMensual)).pow(plazoMeses);
        BigDecimal numerator = montoSolicitado.multiply(tasaMensual).multiply(onePlusRPowN);
        BigDecimal denominator = onePlusRPowN.subtract(BigDecimal.ONE);
        BigDecimal cuota = numerator.divide(denominator, 2, RoundingMode.HALF_UP);
        return cuota;
    }

    /**
     * Aplica una evaluación de riesgo y actualiza el estado de la solicitud
     * de acuerdo a la política pasada por parámetros o lógica del dominio.
     *
     * Ejemplo simple de decisión:
     * - Si nivel ALTO -> RECHAZADO
     * - Si MEDIO o BAJO -> decidir según relación cuota/ingreso y monto máximo
     *
     * La verificación de ingreso/antigüedad debe realizarla la capa de dominio/aplicación con datos del Afiliado.
     *
     * @param evaluacion evaluación de riesgo procedente de risk-central
     * @param aprobado si la política determinó aprobar (por la capa de aplicación)
     * @param motivo motivo del rechazo (si aplica)
     */
    public void applyEvaluation(RiskEvaluation evaluacion, boolean aprobado, String motivo) {
        if (evaluacion == null) throw new ValidationException("Evaluación no puede ser nula al aplicar evaluación.");
        this.evaluacion = evaluacion;
        if (aprobado) {
            this.estado = CreditApplicationStatus.APROBADO;
            this.motivoRechazo = null;
        } else {
            this.estado = CreditApplicationStatus.RECHAZADO;
            this.motivoRechazo = motivo == null ? "Rechazado por reglas de negocio" : motivo;
        }
    }

    /**
     * Marca la solicitud como pendiente (por ejemplo al crearla).
     */
    public void markPending() {
        this.estado = CreditApplicationStatus.PENDIENTE;
        this.motivoRechazo = null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        CreditApplication that = (CreditApplication) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "CreditApplication{" +
                "id=" + id +
                ", affiliateId=" + affiliateId +
                ", montoSolicitado=" + montoSolicitado +
                ", plazoMeses=" + plazoMeses +
                ", tasaPropuesta=" + tasaPropuesta +
                ", fechaSolicitud=" + fechaSolicitud +
                ", estado=" + estado +
                ", evaluacion=" + evaluacion +
                ", motivoRechazo='" + motivoRechazo + '\'' +
                '}';
    }
}
