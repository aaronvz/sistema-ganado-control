package com.ganadocontrol.ganado.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CattleButcheringResponse {

    private Long id;
    private Long cattleId;
    private Long truckTripId;
    private BigDecimal processedWeightLbs;
    private BigDecimal frontLbs;
    private BigDecimal middleLbs;
    private BigDecimal rearLbs;
    private BigDecimal totalButcheringLbs;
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

    public BigDecimal getProcessedWeightLbs() {
        return processedWeightLbs;
    }

    public void setProcessedWeightLbs(BigDecimal processedWeightLbs) {
        this.processedWeightLbs = processedWeightLbs;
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

    public BigDecimal getTotalButcheringLbs() {
        return totalButcheringLbs;
    }

    public void setTotalButcheringLbs(BigDecimal totalButcheringLbs) {
        this.totalButcheringLbs = totalButcheringLbs;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}