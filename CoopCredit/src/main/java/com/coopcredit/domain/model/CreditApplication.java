package com.coopcredit.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

import com.coopcredit.domain.exception.ValidationException;

public class CreditApplication {
    private final Long id;
    private final Long afiliateId;
    private BigDecimal montoSolicitado;
    private int plazoMeses;
    private BigDecimal tasaPropuesta;
    private final LocalDate fechaSolicitud;
    private CreditApplicationStatus estado;
    private RiskEvaluation evaluacion;
    private String motivoRechazo;

    public CreditApplication(Long id,
            Long afiliateId,
            BigDecimal montoSolicitado,
            int plazoMeses,
            BigDecimal tasaPropuesta,
            LocalDate fechaSolicitud,
            CreditApplicationStatus estado,
            RiskEvaluation evaluacion,
            String motivoRechazo) {
        if (afiliateId == null)
            throw new ValidationException("afiliateId es obligatorio.");
        this.id = id;
        this.afiliateId = afiliateId;
        setMontoSolicitado(montoSolicitado);
        setPlazoMeses(plazoMeses);
        setTasaPropuesta(tasaPropuesta);
        this.fechaSolicitud = fechaSolicitud;
        this.estado = estado == null ? CreditApplicationStatus.PENDIENTE : estado;
        this.evaluacion = evaluacion;
        this.motivoRechazo = motivoRechazo;
    }

    public static CreditApplication create(Long afiliateId, BigDecimal montoSolicitado, int plazoMeses,
            BigDecimal tasaPropuesta) {
        return new CreditApplication(null, afiliateId, montoSolicitado, plazoMeses, tasaPropuesta, LocalDate.now(),
                null, null, null);
    }

    public Long getId() {
        return id;
    }

    public Long getAfiliateId() {
        return afiliateId;
    }

    public BigDecimal getMontoSolicitado() {
        return montoSolicitado;
    }

    public void setMontoSolicitado(BigDecimal montoSolicitado) {
        if (montoSolicitado == null)
            throw new ValidationException("Monto solicitado es obligatorio.");
        if (montoSolicitado.compareTo(BigDecimal.ZERO) <= 0)
            throw new ValidationException("Monto debe ser mayor que 0.");
        this.montoSolicitado = montoSolicitado.setScale(2, RoundingMode.HALF_UP);
    }

    public int getPlazoMeses() {
        return plazoMeses;
    }

    public void setPlazoMeses(int plazoMeses) {
        if (plazoMeses <= 0)
            throw new ValidationException("Plazo debe ser mayor que 0.");
        this.plazoMeses = plazoMeses;
    }

    public BigDecimal getTasaPropuesta() {
        return tasaPropuesta;
    }

    public void setTasaPropuesta(BigDecimal tasaPropuesta) {
        if (tasaPropuesta == null)
            throw new ValidationException("Tasa propuesta es obligatoria.");
        if (tasaPropuesta.compareTo(BigDecimal.ZERO) < 0)
            throw new ValidationException("Tasa no puede ser negativa.");
        this.tasaPropuesta = tasaPropuesta.setScale(4, RoundingMode.HALF_UP);
    }

    public LocalDate getFechaSolicitud() {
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

    public BigDecimal calcularCuotaMensual() {

        BigDecimal tasaMensual = tasaPropuesta.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);

        if (tasaMensual.compareTo(BigDecimal.ZERO) == 0) {
            return montoSolicitado.divide(BigDecimal.valueOf(plazoMeses), 2, RoundingMode.HALF_UP);
        }

        BigDecimal onePlusRPowN = (BigDecimal.ONE.add(tasaMensual)).pow(plazoMeses);
        BigDecimal numerator = montoSolicitado.multiply(tasaMensual).multiply(onePlusRPowN);
        BigDecimal denominator = onePlusRPowN.subtract(BigDecimal.ONE);
        BigDecimal cuota = numerator.divide(denominator, 2, RoundingMode.HALF_UP);
        return cuota;
    }

    public void applyEvaluation(RiskEvaluation evaluacion, boolean aprobado, String motivo) {
        if (evaluacion == null)
            throw new ValidationException("Evaluación no puede ser nula al aplicar evaluación.");
        this.evaluacion = evaluacion;
        if (aprobado) {
            this.estado = CreditApplicationStatus.APROBADO;
            this.motivoRechazo = null;
        } else {
            this.estado = CreditApplicationStatus.RECHAZADO;
            this.motivoRechazo = motivo == null ? "Rechazado por reglas de negocio" : motivo;
        }
    }

    public void markPending() {
        this.estado = CreditApplicationStatus.PENDIENTE;
        this.motivoRechazo = null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;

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
                ", afiliateId=" + afiliateId +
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
