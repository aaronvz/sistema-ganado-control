package com.ganadocontrol.ganado.service;

import com.ganadocontrol.ganado.api.dto.CattleButcheringResponse;
import com.ganadocontrol.ganado.api.dto.CattleByProductResponse;
import com.ganadocontrol.ganado.api.dto.CattleProcessingResponse;
import com.ganadocontrol.ganado.api.dto.CattleResponse;
import com.ganadocontrol.ganado.api.dto.TruckTripDetailResponse;
import com.ganadocontrol.ganado.api.dto.TruckTripResponse;
import com.ganadocontrol.ganado.api.dto.TruckTripSummaryResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TruckTripDetailService {

    private final TruckTripService truckTripService;
    private final TruckTripSummaryService truckTripSummaryService;
    private final CattleService cattleService;
    private final CattleProcessingService cattleProcessingService;
    private final CattleButcheringService cattleButcheringService;
    private final CattleByProductService cattleByProductService;

    public TruckTripDetailService(TruckTripService truckTripService,
                                  TruckTripSummaryService truckTripSummaryService,
                                  CattleService cattleService,
                                  CattleProcessingService cattleProcessingService,
                                  CattleButcheringService cattleButcheringService,
                                  CattleByProductService cattleByProductService) {
        this.truckTripService = truckTripService;
        this.truckTripSummaryService = truckTripSummaryService;
        this.cattleService = cattleService;
        this.cattleProcessingService = cattleProcessingService;
        this.cattleButcheringService = cattleButcheringService;
        this.cattleByProductService = cattleByProductService;
    }

    @Transactional(readOnly = true)
    public TruckTripDetailResponse getDetail(Long truckTripId) {
        TruckTripResponse truckTrip = truckTripService.findById(truckTripId);
        TruckTripSummaryResponse summary = truckTripSummaryService.getSummary(truckTripId);
        List<CattleResponse> cattle = cattleService.findByTruckTripId(truckTripId);
        List<CattleProcessingResponse> processing = cattleProcessingService.findAll(truckTripId);
        List<CattleButcheringResponse> butchering = cattleButcheringService.findAll(truckTripId);
        List<CattleByProductResponse> byProducts = cattleByProductService.findAll(truckTripId, null);

        TruckTripDetailResponse response = new TruckTripDetailResponse();
        response.setTruckTrip(truckTrip);
        response.setSummary(summary);
        response.setCattle(cattle);
        response.setProcessing(processing);
        response.setButchering(butchering);
        response.setByProducts(byProducts);

        return response;
    }
}