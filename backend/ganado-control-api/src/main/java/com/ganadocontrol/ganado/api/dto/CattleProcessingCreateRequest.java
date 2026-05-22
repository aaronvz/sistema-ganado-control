package com.ganadocontrol.ganado.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CattleProcessingCreateRequest {

    @NotNull
    private Long cattleId;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal processedWeightLbs;

    public Long getCattleId() {
        return cattleId;
    }

    public void setCattleId(Long cattleId) {
        this.cattleId = cattleId;
    }

    public BigDecimal getProcessedWeightLbs() {
        return processedWeightLbs;
    }

    public void setProcessedWeightLbs(BigDecimal processedWeightLbs) {
        this.processedWeightLbs = processedWeightLbs;
    }
}