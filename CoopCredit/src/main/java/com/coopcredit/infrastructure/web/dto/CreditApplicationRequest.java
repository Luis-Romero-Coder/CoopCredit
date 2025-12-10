package com.coopcredit.infrastructure.web.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.UUID;

public class CreditApplicationRequest {

    @NotNull(message = "ID del afiliado es obligatorio")
    private UUID affiliateId;

    @NotNull(message = "Monto solicitado es obligatorio")
    @DecimalMin(value = "0.01", message = "Monto debe ser mayor que 0")
    @DecimalMax(value = "999999999.99", message = "Monto excede el máximo permitido")
    private BigDecimal amount;

    @NotNull(message = "Plazo en meses es obligatorio")
    @Min(value = 1, message = "Plazo mínimo es 1 mes")
    @Max(value = 360, message = "Plazo máximo es 360 meses")
    private Integer termMonths;

    @NotNull(message = "Tasa propuesta es obligatoria")
    @DecimalMin(value = "0.01", message = "Tasa mínima es 0.01%")
    @DecimalMax(value = "100.00", message = "Tasa máxima es 100%")
    private BigDecimal rate;

    // Getters y Setters
    public UUID getAffiliateId() { return affiliateId; }
    public void setAffiliateId(UUID affiliateId) { this.affiliateId = affiliateId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Integer getTermMonths() { return termMonths; }
    public void setTermMonths(Integer termMonths) { this.termMonths = termMonths; }

    public BigDecimal getRate() { return rate; }
    public void setRate(BigDecimal rate) { this.rate = rate; }
}