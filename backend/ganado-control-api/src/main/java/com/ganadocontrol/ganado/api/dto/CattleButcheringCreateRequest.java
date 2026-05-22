package com.ganadocontrol.ganado.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CattleButcheringCreateRequest {

    @NotNull
    private Long cattleId;

    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal frontLbs;

    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal middleLbs;

    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal rearLbs;

    public Long getCattleId() {
        return cattleId;
    }

    public void setCattleId(Long cattleId) {
        this.cattleId = cattleId;
    }

    public BigDecimal getFrontLbs() {
        return frontLbs;
    }

    public void setFrontLbs(BigDecimal frontLbs) {
        this.frontLbs = frontLbs;
    }

    public BigDecimal getMiddleLbs() {
        return middleLbs;
    }

    public void setMiddleLbs(BigDecimal middleLbs) {
        this.middleLbs = middleLbs;
    }

    public BigDecimal getRearLbs() {
        return rearLbs;
    }

    public void setRearLbs(BigDecimal rearLbs) {
        this.rearLbs = rearLbs;
    }
}