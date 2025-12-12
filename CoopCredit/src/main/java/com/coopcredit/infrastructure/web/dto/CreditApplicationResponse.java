package com.coopcredit.infrastructure.web.dto;

import java.math.BigDecimal;

import java.time.LocalDate;


public class CreditApplicationResponse {

    private Long id;
    private Long affiliateId;
    private BigDecimal amount;
    private Integer termMonths;
    private BigDecimal rate;
    private LocalDate requestedAt;
    private String status;
    private RiskEvaluationDto evaluation;
    private String rejectionReason;

    // Constructores
    public CreditApplicationResponse() {}

    public CreditApplicationResponse(Long id, Long affiliateId, BigDecimal amount, Integer termMonths, 
                                    BigDecimal rate, LocalDate requestedAt, String status) {
        this.id = id;
        this.affiliateId = affiliateId;
        this.amount = amount;
        this.termMonths = termMonths;
        this.rate = rate;
        this.requestedAt = requestedAt;
        this.status = status;
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAffiliateId() { return affiliateId; }
    public void setAffiliateId(Long affiliateId) { this.affiliateId = affiliateId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Integer getTermMonths() { return termMonths; }
    public void setTermMonths(Integer termMonths) { this.termMonths = termMonths; }

    public BigDecimal getRate() { return rate; }
    public void setRate(BigDecimal rate) { this.rate = rate; }

    public LocalDate getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDate requestedAt) { this.requestedAt = requestedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public RiskEvaluationDto getEvaluation() { return evaluation; }
    public void setEvaluation(RiskEvaluationDto evaluation) { this.evaluation = evaluation; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public static class RiskEvaluationDto {
        private Integer score;
        private String riskLevel;
        private String detail;

        public RiskEvaluationDto() {}
        public RiskEvaluationDto(Integer score, String riskLevel, String detail) {
            this.score = score;
            this.riskLevel = riskLevel;
            this.detail = detail;
        }

        public Integer getScore() { return score; }
        public void setScore(Integer score) { this.score = score; }

        public String getRiskLevel() { return riskLevel; }
        public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

        public String getDetail() { return detail; }
        public void setDetail(String detail) { this.detail = detail; }
    }
}