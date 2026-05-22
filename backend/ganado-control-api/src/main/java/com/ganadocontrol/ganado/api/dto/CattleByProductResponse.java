package com.ganadocontrol.ganado.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CattleByProductResponse {

    private Long id;
    private Long cattleId;
    private Long truckTripId;
    private String type;
    private BigDecimal price;
    private Boolean sold;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCattleId() {
        return cattleId;
    }

    public void setCattleId(Long cattleId) {
        this.cattleId = cattleId;
    }

    public Long getTruckTripId() {
        return truckTripId;
    }

    public void setTruckTripId(Long truckTripId) {
        this.truckTripId = truckTripId;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}