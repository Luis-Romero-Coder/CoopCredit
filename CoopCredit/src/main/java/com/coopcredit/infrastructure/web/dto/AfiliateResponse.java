package com.coopcredit.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AfiliateResponse {

    private Long id;
    private String documento;
    private String nombre;
    private BigDecimal salario;
    private LocalDate joinedAt;
    private String status;

    // Constructores
    public AfiliateResponse() {}

    public AfiliateResponse(Long id, String documento, String nombre, BigDecimal salario, LocalDate joinedAt, String status) {
        this.id = id;
        this.documento = documento;
        this.nombre = nombre;
        this.salario = salario;
        this.joinedAt = joinedAt;
        this.status = status;
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public BigDecimal getSalario() { return salario; }
    public void setSalario(BigDecimal salario) { this.salario = salario; }

    public LocalDate getJoinedAt() { return joinedAt; }
    public void setJoinedAt(LocalDate joinedAt) { this.joinedAt = joinedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}