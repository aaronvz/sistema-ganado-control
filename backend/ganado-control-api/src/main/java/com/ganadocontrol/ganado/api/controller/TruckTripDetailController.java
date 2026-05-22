package com.ganadocontrol.ganado.api.controller;

import com.ganadocontrol.ganado.api.dto.TruckTripDetailResponse;
import com.ganadocontrol.ganado.service.TruckTripDetailService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TruckTripDetailController {

    private final TruckTripDetailService service;

    public TruckTripDetailController(TruckTripDetailService service) {
        this.service = service;
    }

    @GetMapping("/api/trucktrips/{truckTripId}/detail")
    public TruckTripDetailResponse getDetail(@PathVariable Long truckTripId) {
        return service.getDetail(truckTripId);
    }
}