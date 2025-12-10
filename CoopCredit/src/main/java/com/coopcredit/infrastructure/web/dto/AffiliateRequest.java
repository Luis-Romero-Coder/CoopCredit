package com.coopcredit.infrastructure.web.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class AffiliateRequest {

    @NotBlank(message = "Documento es obligatorio")
    @Size(min = 5, max = 64, message = "Documento debe tener entre 5 y 64 caracteres")
    private String documento;

    @NotBlank(message = "Nombre es obligatorio")
    @Size(min = 3, max = 255, message = "Nombre debe tener entre 3 y 255 caracteres")
    private String nombre;

    @NotNull(message = "Salario es obligatorio")
    @DecimalMin(value = "0.01", message = "Salario debe ser mayor que 0")
    private BigDecimal salario;

    @NotNull(message = "Fecha de afiliación es obligatoria")
    @PastOrPresent(message = "Fecha de afiliación no puede ser en el futuro")
    private LocalDate joinedAt;

    // Getters y Setters
    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public BigDecimal getSalario() { return salario; }
    public void setSalario(BigDecimal salario) { this.salario = salario; }

    public LocalDate getJoinedAt() { return joinedAt; }
    public void setJoinedAt(LocalDate joinedAt) { this.joinedAt = joinedAt; }
}