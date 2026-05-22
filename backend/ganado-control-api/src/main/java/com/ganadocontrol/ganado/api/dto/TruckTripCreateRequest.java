package com.ganadocontrol.ganado.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TruckTripCreateRequest {

    @NotNull
    private LocalDate tripDate;

    @Size(max = 120)
    private String zone;

    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal freightCost;

    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal slaughterCost;

    @Size(max = 500)
    private String notes;

    @NotBlank
    @Size(max = 30)
    private String status;

    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal menudoPricePerCattle;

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
}