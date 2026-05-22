package com.ganadocontrol.ganado.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TruckTripResponse {

    private Long id;
    private LocalDate tripDate;
    private String zone;
    private BigDecimal freightCost;
    private BigDecimal slaughterCost;
    private String notes;
    private String status;
    private BigDecimal menudoPricePerCattle;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getTripDate() {
        return tripDate;
    }

    public void setTripDate(LocalDate tripDate) {
        this.tripDate = tripDate;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public BigDecimal getFreightCost() {
        return freightCost;
    }

    public void setFreightCost(BigDecimal freightCost) {
        this.freightCost = freightCost;
    }

    public BigDecimal getSlaughterCost() {
        return slaughterCost;
    }

    public void setSlaughterCost(BigDecimal slaughterCost) {
        this.slaughterCost = slaughterCost;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getMenudoPricePerCattle() {
        return menudoPricePerCattle;
    }

    public void setMenudoPricePerCattle(BigDecimal menudoPricePerCattle) {
        this.menudoPricePerCattle = menudoPricePerCattle;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}