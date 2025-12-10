package com.coopcredit.domain.entities;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;
import java.util.UUID;

import com.coopcredit.domain.exceptions.ValidationException;

public class Afiliado {
    private final UUID id;
    private final String documento;
    private String nombre;
    private BigDecimal salario;
    private LocalDate fechaAfiliacion;
    private AffiliateStatus estado;

    public Afiliado(UUID id, String documento, String nombre, BigDecimal salario, LocalDate fechaAfiliacion, AffiliateStatus estado) {
        if (documento == null || documento.isBlank()) throw new ValidationException("Documento es obligatorio.");
        if (nombre == null || nombre.isBlank()) throw new ValidationException("Nombre es obligatorio.");
        if (salario == null || salario.compareTo(BigDecimal.ZERO) <= 0) throw new ValidationException("Salario debe ser mayor que cero.");
        if (fechaAfiliacion == null) throw new ValidationException("Fecha de afiliación es obligatoria.");
        if (estado == null) estado = AffiliateStatus.ACTIVO;

        this.id = id == null ? UUID.randomUUID() : id;
        this.documento = documento.trim();
        this.nombre = nombre.trim();
        this.salario = salario.setScale(2, RoundingMode.HALF_UP);
        this.fechaAfiliacion = fechaAfiliacion;
        this.estado = estado;
    }

    public static Afiliado create(String documento, String nombre, BigDecimal salario, LocalDate fechaAfiliacion) {
        return new Afiliado(null, documento, nombre, salario, fechaAfiliacion, AffiliateStatus.ACTIVO);
    }

    public UUID getId() {
        return id;
    }

    public String getDocumento() {
        return documento;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getSalario() {
        return salario;
    }

    public LocalDate getFechaAfiliacion() {
        return fechaAfiliacion;
    }

    public AffiliateStatus getEstado() {
        return estado;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) throw new ValidationException("Nombre no puede estar vacío.");
        this.nombre = nombre.trim();
    }

    public void setSalario(BigDecimal salario) {
        if (salario == null || salario.compareTo(BigDecimal.ZERO) <= 0) throw new ValidationException("Salario debe ser mayor que cero.");
        this.salario = salario.setScale(2, RoundingMode.HALF_UP);
    }

    public void setEstado(AffiliateStatus estado) {
        if (estado == null) throw new ValidationException("Estado no puede ser nulo.");
        this.estado = estado;
    }

    /**
     * Indica si el afiliado está ACTIVO.
     */
    public boolean isActive() {
        return this.estado == AffiliateStatus.ACTIVO;
    }

    /**
     * Meses transcurridos desde la afiliación hasta la fecha indicada.
     */
    public int monthsSinceAffiliation(LocalDate now) {
        if (now == null) now = LocalDate.now();
        Period p = Period.between(fechaAfiliacion, now);
        return p.getYears() * 12 + p.getMonths();
    }

    /**
     * Regla de negocio de antigüedad mínima (ej. 6 meses).
     */
    public boolean meetsMinimumSeniorityMonths(int minimumMonths) {
        return monthsSinceAffiliation(LocalDate.now()) >= minimumMonths;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Afiliado affiliate = (Afiliado) o;
        return Objects.equals(id, affiliate.id) || Objects.equals(documento, affiliate.documento);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, documento);
    }

    @Override
    public String toString() {
        return "Afiliado{" +
                "id=" + id +
                ", documento='" + documento + '\'' +
                ", nombre='" + nombre + '\'' +
                ", salario=" + salario +
                ", fechaAfiliacion=" + fechaAfiliacion +
                ", estado=" + estado +
                '}';
    }
}