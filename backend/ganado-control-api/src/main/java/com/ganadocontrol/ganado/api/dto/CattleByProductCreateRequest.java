package com.ganadocontrol.ganado.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class CattleByProductCreateRequest {

    @NotNull
    private Long cattleId;

    @NotBlank
    @Size(max = 30)
    private String type;

    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal price;

    @NotNull
    private Boolean sold;

    public Long getCattleId() {
        return cattleId;
    }

    public void setCattleId(Long cattleId) {
        this.cattleId = cattleId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Boolean getSold() {
        return sold;
    }

    public void setSold(Boolean sold) {
        this.sold = sold;
    }
}