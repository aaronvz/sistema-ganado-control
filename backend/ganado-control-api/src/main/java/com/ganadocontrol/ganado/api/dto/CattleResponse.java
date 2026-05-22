package com.ganadocontrol.ganado.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CattleResponse {

    private Long id;
    private Long truckTripId;
    private String cattleNumber;
    private BigDecimal liveWeightLbs;
    private BigDecimal buyPricePerLb;
    private BigDecimal estimatedPurchaseAmount;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTruckTripId() {
        return truckTripId;
    }

    public void setTruckTripId(Long truckTripId) {
        this.truckTripId = truckTripId;
    }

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

    public BigDecimal getEstimatedPurchaseAmount() {
        return estimatedPurchaseAmount;
    }

    public void setEstimatedPurchaseAmount(BigDecimal estimatedPurchaseAmount) {
        this.estimatedPurchaseAmount = estimatedPurchaseAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}