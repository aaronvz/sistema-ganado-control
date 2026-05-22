package com.ganadocontrol.ganado.api.dto;

import java.util.List;

public class TruckTripDetailResponse {

    private TruckTripResponse truckTrip;
    private TruckTripSummaryResponse summary;
    private List<CattleResponse> cattle;
    private List<CattleProcessingResponse> processing;
    private List<CommercialUnitResponse> commercialUnits;
    private List<CattleButcheringResponse> butchering;
    private List<CattleByProductResponse> byProducts;

    public TruckTripResponse getTruckTrip() {
        return truckTrip;
    }

    public void setTruckTrip(TruckTripResponse truckTrip) {
        this.truckTrip = truckTrip;
    }

    public TruckTripSummaryResponse getSummary() {
        return summary;
    }

    public void setSummary(TruckTripSummaryResponse summary) {
        this.summary = summary;
    }

    public List<CattleResponse> getCattle() {
        return cattle;
    }

    public void setCattle(List<CattleResponse> cattle) {
        this.cattle = cattle;
    }

    public List<CattleProcessingResponse> getProcessing() {
        return processing;
    }

    public void setProcessing(List<CattleProcessingResponse> processing) {
        this.processing = processing;
    }

    public List<CommercialUnitResponse> getCommercialUnits() {
        return commercialUnits;
    }

    public void setCommercialUnits(List<CommercialUnitResponse> commercialUnits) {
        this.commercialUnits = commercialUnits;
    }

    public List<CattleButcheringResponse> getButchering() {
        return butchering;
    }

    public void setButchering(List<CattleButcheringResponse> butchering) {
        this.butchering = butchering;
    }

    public List<CattleByProductResponse> getByProducts() {
        return byProducts;
    }

    public void setByProducts(List<CattleByProductResponse> byProducts) {
        this.byProducts = byProducts;
    }
}