package com.ganadocontrol.ganado.api.controller;

import com.ganadocontrol.ganado.api.dto.TruckTripSummaryResponse;
import com.ganadocontrol.ganado.service.TruckTripSummaryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TruckTripSummaryController {

    private final TruckTripSummaryService service;

    public TruckTripSummaryController(TruckTripSummaryService service) {
        this.service = service;
    }

    @GetMapping("/api/trucktrips/{truckTripId}/summary")
    public TruckTripSummaryResponse getSummary(@PathVariable Long truckTripId) {
        return service.getSummary(truckTripId);
    }
}