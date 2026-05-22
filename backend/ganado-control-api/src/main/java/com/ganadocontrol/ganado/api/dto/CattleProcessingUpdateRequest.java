package com.ganadocontrol.ganado.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CattleProcessingUpdateRequest {

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal processedWeightLbs;

    public BigDecimal getProcessedWeightLbs() {
        return processedWeightLbs;
    }

    public void setProcessedWeightLbs(BigDecimal processedWeightLbs) {
        this.processedWeightLbs = processedWeightLbs;
    }
}