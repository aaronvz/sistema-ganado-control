package com.ganadocontrol.ganado.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TruckTripSummaryResponse {

    private Long truckTripId;
    private LocalDate tripDate;
    private String zone;
    private String status;
    private LocalDateTime createdAt;

    private Integer cattleCount;

    private BigDecimal totalLiveWeightLbs;
    private BigDecimal totalPurchaseAmount;

    private BigDecimal freightCost;
    private BigDecimal slaughterCost;
    private BigDecimal totalTruckCost;

    private BigDecimal totalProcessedWeightLbs;
    private BigDecimal overallYieldPercent;
    private Boolean expectedYieldInRange;

    private BigDecimal totalFrontLbs;
    private BigDecimal totalMiddleLbs;
    private BigDecimal totalRearLbs;
    private BigDecimal totalButcheringLbs;

    private Integer byProductCount;
    private BigDecimal totalByProductRevenue;
    private BigDecimal soldByProductRevenue;
    private BigDecimal unsoldByProductPotentialRevenue;

    private BigDecimal grossEstimatedRevenue;
    private BigDecimal grossEstimatedMargin;

    public Long getTruckTripId() { return truckTripId; }
    public void setTruckTripId(Long truckTripId) { this.truckTripId = truckTripId; }

    public LocalDate getTripDate() { return tripDate; }
    public void setTripDate(LocalDate tripDate) { this.tripDate = tripDate; }

    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Integer getCattleCount() { return cattleCount; }
    public void setCattleCount(Integer cattleCount) { this.cattleCount = cattleCount; }

    public BigDecimal getTotalLiveWeightLbs() { return totalLiveWeightLbs; }
    public void setTotalLiveWeightLbs(BigDecimal totalLiveWeightLbs) { this.totalLiveWeightLbs = totalLiveWeightLbs; }

    public BigDecimal getTotalPurchaseAmount() { return totalPurchaseAmount; }
    public void setTotalPurchaseAmount(BigDecimal totalPurchaseAmount) { this.totalPurchaseAmount = totalPurchaseAmount; }

    public BigDecimal getFreightCost() { return freightCost; }
    public void setFreightCost(BigDecimal freightCost) { this.freightCost = freightCost; }

    public BigDecimal getSlaughterCost() { return slaughterCost; }
    public void setSlaughterCost(BigDecimal slaughterCost) { this.slaughterCost = slaughterCost; }

    public BigDecimal getTotalTruckCost() { return totalTruckCost; }
    public void setTotalTruckCost(BigDecimal totalTruckCost) { this.totalTruckCost = totalTruckCost; }

    public BigDecimal getTotalProcessedWeightLbs() { return totalProcessedWeightLbs; }
    public void setTotalProcessedWeightLbs(BigDecimal totalProcessedWeightLbs) { this.totalProcessedWeightLbs = totalProcessedWeightLbs; }

    public BigDecimal getOverallYieldPercent() { return overallYieldPercent; }
    public void setOverallYieldPercent(BigDecimal overallYieldPercent) { this.overallYieldPercent = overallYieldPercent; }

    public Boolean getExpectedYieldInRange() { return expectedYieldInRange; }
    public void setExpectedYieldInRange(Boolean expectedYieldInRange) { this.expectedYieldInRange = expectedYieldInRange; }

    public BigDecimal getTotalFrontLbs() { return totalFrontLbs; }
    public void setTotalFrontLbs(BigDecimal totalFrontLbs) { this.totalFrontLbs = totalFrontLbs; }

    public BigDecimal getTotalMiddleLbs() { return totalMiddleLbs; }
    public void setTotalMiddleLbs(BigDecimal totalMiddleLbs) { this.totalMiddleLbs = totalMiddleLbs; }

    public BigDecimal getTotalRearLbs() { return totalRearLbs; }
    public void setTotalRearLbs(BigDecimal totalRearLbs) { this.totalRearLbs = totalRearLbs; }

    public BigDecimal getTotalButcheringLbs() { return totalButcheringLbs; }
    public void setTotalButcheringLbs(BigDecimal totalButcheringLbs) { this.totalButcheringLbs = totalButcheringLbs; }

    public Integer getByProductCount() { return byProductCount; }
    public void setByProductCount(Integer byProductCount) { this.byProductCount = byProductCount; }

    public BigDecimal getTotalByProductRevenue() { return totalByProductRevenue; }
    public void setTotalByProductRevenue(BigDecimal totalByProductRevenue) { this.totalByProductRevenue = totalByProductRevenue; }

    public BigDecimal getSoldByProductRevenue() { return soldByProductRevenue; }
    public void setSoldByProductRevenue(BigDecimal soldByProductRevenue) { this.soldByProductRevenue = soldByProductRevenue; }

    public BigDecimal getUnsoldByProductPotentialRevenue() { return unsoldByProductPotentialRevenue; }
    public void setUnsoldByProductPotentialRevenue(BigDecimal unsoldByProductPotentialRevenue) { this.unsoldByProductPotentialRevenue = unsoldByProductPotentialRevenue; }

    public BigDecimal getGrossEstimatedRevenue() { return grossEstimatedRevenue; }
    public void setGrossEstimatedRevenue(BigDecimal grossEstimatedRevenue) { this.grossEstimatedRevenue = grossEstimatedRevenue; }

    public BigDecimal getGrossEstimatedMargin() { return grossEstimatedMargin; }
    public void setGrossEstimatedMargin(BigDecimal grossEstimatedMargin) { this.grossEstimatedMargin = grossEstimatedMargin; }
}