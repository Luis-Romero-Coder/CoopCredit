package com.coopcredit.domain.model;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

import com.coopcredit.domain.exception.ValidationException;

public class Afiliate {
    private final Long id;
    private final String documento;
    private String nombre;
    private BigDecimal salario;
    private LocalDate fechaAfiliacion;
    private AffiliateStatus estado;

    public Afiliate(Long id, String documento, String nombre, BigDecimal salario, LocalDate fechaAfiliacion, AffiliateStatus estado) {
        if (documento == null || documento.isBlank()) throw new ValidationException("Documento es obligatorio.");
        if (nombre == null || nombre.isBlank()) throw new ValidationException("Nombre es obligatorio.");
        if (salario == null || salario.compareTo(BigDecimal.ZERO) <= 0) throw new ValidationException("Salario debe ser mayor que cero.");
        if (fechaAfiliacion == null) throw new ValidationException("Fecha de afiliación es obligatoria.");
        if (estado == null) estado = AffiliateStatus.ACTIVO;

        this.id = id;
        this.documento = documento.trim();
        this.nombre = nombre.trim();
        this.salario = salario.setScale(2, RoundingMode.HALF_UP);
        this.fechaAfiliacion = fechaAfiliacion;
        this.estado = estado;
    }

    public static Afiliate create(Long id, String documento, String nombre, BigDecimal salario, LocalDate fechaAfiliacion) {
        return new Afiliate(id, documento, nombre, salario, fechaAfiliacion, AffiliateStatus.ACTIVO);
    }

    public Long getId() {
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

    
    public boolean isActive() {
        return this.estado == AffiliateStatus.ACTIVO;
    }

    
    public int monthsSinceAffiliation(LocalDate now) {
        if (now == null) now = LocalDate.now();
        Period p = Period.between(fechaAfiliacion, now);
        return p.getYears() * 12 + p.getMonths();
    }

    
    public boolean meetsMinimumSeniorityMonths(int minimumMonths) {
        return monthsSinceAffiliation(LocalDate.now()) >= minimumMonths;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Afiliate affiliate = (Afiliate) o;
        return Objects.equals(id, affiliate.id) || Objects.equals(documento, affiliate.documento);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, documento);
    }

    @Override
    public String toString() {
        return "Afiliate{" +
                "id=" + id +
                ", documento='" + documento + '\'' +
                ", nombre='" + nombre + '\'' +
                ", salario=" + salario +
                ", fechaAfiliacion=" + fechaAfiliacion +
                ", estado=" + estado +
                '}';
    }
}