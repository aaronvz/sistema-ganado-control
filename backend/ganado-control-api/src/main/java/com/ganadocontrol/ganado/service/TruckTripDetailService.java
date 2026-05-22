package com.ganadocontrol.ganado.service;

import com.ganadocontrol.ganado.api.dto.CattleButcheringResponse;
import com.ganadocontrol.ganado.api.dto.CattleByProductResponse;
import com.ganadocontrol.ganado.api.dto.CattleProcessingResponse;
import com.ganadocontrol.ganado.api.dto.CattleResponse;
import com.ganadocontrol.ganado.api.dto.CommercialUnitResponse;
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
    private final CattleCommercialUnitService cattleCommercialUnitService;

    // TODO Phase 1.1:
    // Legacy services retained temporarily for backward compatibility.
    // Functional flow moved to cattle_commercial_unit.
    private final CattleButcheringService cattleButcheringService;
    private final CattleByProductService cattleByProductService;

    public TruckTripDetailService(TruckTripService truckTripService,
                                  TruckTripSummaryService truckTripSummaryService,
                                  CattleService cattleService,
                                  CattleProcessingService cattleProcessingService,
                                  CattleCommercialUnitService cattleCommercialUnitService,
                                  CattleButcheringService cattleButcheringService,
                                  CattleByProductService cattleByProductService) {
        this.truckTripService = truckTripService;
        this.truckTripSummaryService = truckTripSummaryService;
        this.cattleService = cattleService;
        this.cattleProcessingService = cattleProcessingService;
        this.cattleCommercialUnitService = cattleCommercialUnitService;
        this.cattleButcheringService = cattleButcheringService;
        this.cattleByProductService = cattleByProductService;
    }

    @Transactional(readOnly = true)
    public TruckTripDetailResponse getDetail(Long truckTripId) {
        TruckTripResponse truckTrip = truckTripService.findById(truckTripId);
        TruckTripSummaryResponse summary = truckTripSummaryService.getSummary(truckTripId);
        List<CattleResponse> cattle = cattleService.findByTruckTripId(truckTripId);
        List<CattleProcessingResponse> processing = cattleProcessingService.findAll(truckTripId);
        List<CommercialUnitResponse> commercialUnits = cattleCommercialUnitService.findAll(truckTripId, null);

        // Legacy — retained for backward compatibility
        List<CattleButcheringResponse> butchering = cattleButcheringService.findAll(truckTripId);
        List<CattleByProductResponse> byProducts = cattleByProductService.findAll(truckTripId, null);

        TruckTripDetailResponse response = new TruckTripDetailResponse();
        response.setTruckTrip(truckTrip);
        response.setSummary(summary);
        response.setCattle(cattle);
        response.setProcessing(processing);
        response.setCommercialUnits(commercialUnits);
        response.setButchering(butchering);
        response.setByProducts(byProducts);

        return response;
    }
}
