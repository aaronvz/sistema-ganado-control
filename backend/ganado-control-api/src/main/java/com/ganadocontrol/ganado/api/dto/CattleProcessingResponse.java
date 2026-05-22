package com.ganadocontrol.ganado.api.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public class CattleProcessingResponse {

    private Long id;
    private Long cattleId;
    private Long truckTripId;
    private BigDecimal liveWeightLbs;
    private BigDecimal processedWeightLbs;
    private BigDecimal processingYieldPercent;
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

    public BigDecimal getLiveWeightLbs() {
        return liveWeightLbs;
    }

    public void setLiveWeightLbs(BigDecimal liveWeightLbs) {
        this.liveWeightLbs = liveWeightLbs;
    }

    public BigDecimal getProcessedWeightLbs() {
        return processedWeightLbs;
    }

    public void setProcessedWeightLbs(BigDecimal processedWeightLbs) {
        this.processedWeightLbs = processedWeightLbs;
    }

    public BigDecimal getProcessingYieldPercent() {
        return processingYieldPercent;
    }

    public void setProcessingYieldPercent(BigDecimal processingYieldPercent) {
        this.processingYieldPercent = processingYieldPercent;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public static BigDecimal calculateYieldPercent(BigDecimal processedWeightLbs, BigDecimal liveWeightLbs) {
        if (liveWeightLbs == null || liveWeightLbs.signum() <= 0) {
            return BigDecimal.ZERO;
        }

        return processedWeightLbs
                .multiply(BigDecimal.valueOf(100))
                .divide(liveWeightLbs, 2, RoundingMode.HALF_UP);
    }
}