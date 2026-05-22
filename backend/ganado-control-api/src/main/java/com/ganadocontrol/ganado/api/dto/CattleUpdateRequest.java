package com.ganadocontrol.ganado.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class CattleUpdateRequest {

    @NotBlank
    @Size(max = 50)
    private String cattleNumber;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal liveWeightLbs;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal buyPricePerLb;

    public String getCattleNumber() {
        return cattleNumber;
    }

    public void setCattleNumber(String cattleNumber) {
        this.cattleNumber = cattleNumber;
    }

    public BigDecimal getLiveWeightLbs() {
        return liveWeightLbs;
    }

    public void setLiveWeightLbs(BigDecimal liveWeightLbs) {
        this.liveWeightLbs = liveWeightLbs;
    }

    public BigDecimal getBuyPricePerLb() {
        return buyPricePerLb;
    }

    public void setBuyPricePerLb(BigDecimal buyPricePerLb) {
        this.buyPricePerLb = buyPricePerLb;
    }
}