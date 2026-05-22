package com.ganadocontrol.ganado.service;

import com.ganadocontrol.ganado.api.dto.TruckTripSummaryResponse;
import com.ganadocontrol.ganado.common.exception.NotFoundException;
import com.ganadocontrol.ganado.domain.butchering.CattleButchering;
import com.ganadocontrol.ganado.domain.butchering.CattleCommercialUnit;
import com.ganadocontrol.ganado.domain.byproduct.CattleByProduct;
import com.ganadocontrol.ganado.domain.cattle.Cattle;
import com.ganadocontrol.ganado.domain.processing.CattleProcessing;
import com.ganadocontrol.ganado.domain.trucktrip.TruckTrip;
import com.ganadocontrol.ganado.repository.CattleByProductRepository;
import com.ganadocontrol.ganado.repository.CattleButcheringRepository;
import com.ganadocontrol.ganado.repository.CattleCommercialUnitRepository;
import com.ganadocontrol.ganado.repository.CattleProcessingRepository;
import com.ganadocontrol.ganado.repository.CattleRepository;
import com.ganadocontrol.ganado.repository.TruckTripRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class TruckTripSummaryService {

    private static final BigDecimal MIN_EXPECTED_YIELD = new BigDecimal("59.00");
    private static final BigDecimal MAX_EXPECTED_YIELD = new BigDecimal("60.00");

    private final TruckTripRepository truckTripRepository;
    private final CattleRepository cattleRepository;
    private final CattleProcessingRepository processingRepository;
    private final CattleCommercialUnitRepository commercialUnitRepository;
    private final TruckTripCommercialValidationService commercialValidationService;

    // TODO Phase 1.1:
    // Legacy repositories retained temporarily for backward compatibility.
    // Functional flow moved to cattle_commercial_unit.
    private final CattleButcheringRepository butcheringRepository;
    private final CattleByProductRepository byProductRepository;

    public TruckTripSummaryService(TruckTripRepository truckTripRepository,
                                   CattleRepository cattleRepository,
                                   CattleProcessingRepository processingRepository,
                                   CattleCommercialUnitRepository commercialUnitRepository,
                                   TruckTripCommercialValidationService commercialValidationService,
                                   CattleButcheringRepository butcheringRepository,
                                   CattleByProductRepository byProductRepository) {
        this.truckTripRepository = truckTripRepository;
        this.cattleRepository = cattleRepository;
        this.processingRepository = processingRepository;
        this.commercialUnitRepository = commercialUnitRepository;
        this.commercialValidationService = commercialValidationService;
        this.butcheringRepository = butcheringRepository;
        this.byProductRepository = byProductRepository;
    }

    @Transactional(readOnly = true)
    public TruckTripSummaryResponse getSummary(Long truckTripId) {
        TruckTrip truckTrip = truckTripRepository.findById(truckTripId)
                .orElseThrow(() -> new NotFoundException("TruckTrip no encontrado con id: " + truckTripId));

        List<Cattle> cattleList = cattleRepository.findByTruckTripId(truckTripId);
        List<CattleProcessing> processingList = processingRepository.findByCattleTruckTripId(truckTripId);
        List<CattleCommercialUnit> commercialUnits = commercialUnitRepository.findByCattleTruckTripId(truckTripId);

        // Phase 1.1 — weights
        BigDecimal totalLiveWeightLbs = cattleList.stream()
                .map(Cattle::getLiveWeightLbs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalProcessedWeightLbs = processingList.stream()
                .map(CattleProcessing::getProcessedWeightLbs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal commercialUnitWeightTotal = commercialUnits.stream()
                .map(CattleCommercialUnit::getWeightLbs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal overallYieldPercent = calculateYieldPercent(totalProcessedWeightLbs, totalLiveWeightLbs);
        boolean yieldAlert = overallYieldPercent.compareTo(MIN_EXPECTED_YIELD) < 0
                || overallYieldPercent.compareTo(MAX_EXPECTED_YIELD) > 0;
        String yieldAlertMessage = yieldAlert ? "Rendimiento fuera del rango esperado 59%–60%" : null;

        // Phase 1.1 — costs
        BigDecimal purchaseCost = cattleList.stream()
                .map(c -> c.getLiveWeightLbs().multiply(c.getBuyPricePerLb()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal freightCost = truckTrip.getFreightCost().setScale(2, RoundingMode.HALF_UP);
        BigDecimal slaughterCost = truckTrip.getSlaughterCost().setScale(2, RoundingMode.HALF_UP);

        BigDecimal menudoPricePerCattle = truckTrip.getMenudoPricePerCattle();
        BigDecimal menudoTotal = menudoPricePerCattle
                .multiply(BigDecimal.valueOf(cattleList.size()))
                .setScale(2, RoundingMode.HALF_UP);

        // totalCost: purchase + freight + slaughter (menudo not subtracted yet per spec)
        BigDecimal totalCost = purchaseCost.add(freightCost).add(slaughterCost)
                .setScale(2, RoundingMode.HALF_UP);

        // Phase 1.1 — counts
        int commercialUnitCount = commercialUnits.size();
        int incompleteCattleCount = (int) cattleList.stream()
                .filter(c -> !commercialValidationService.isCattleCommercialComplete(c.getId()))
                .count();

        // Legacy — kept as zeros since legacy butchering is no longer the official source
        // TODO Phase 1.1: retained temporarily for backward compatibility.
        List<CattleButchering> butcheringList = butcheringRepository.findByCattleTruckTripId(truckTripId);
        BigDecimal totalFrontLbs = butcheringList.stream()
                .map(CattleButchering::getFrontLbs).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalMiddleLbs = butcheringList.stream()
                .map(CattleButchering::getMiddleLbs).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalRearLbs = butcheringList.stream()
                .map(CattleButchering::getRearLbs).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalButcheringLbs = totalFrontLbs.add(totalMiddleLbs).add(totalRearLbs);

        // Legacy — byproduct retained but not used in new cost calculations
        // TODO Phase 1.1: retained temporarily for backward compatibility.
        List<CattleByProduct> byProductList = byProductRepository.findByCattleTruckTripId(truckTripId);
        BigDecimal totalByProductRevenue = byProductList.stream()
                .map(CattleByProduct::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal soldByProductRevenue = byProductList.stream()
                .filter(bp -> Boolean.TRUE.equals(bp.getSold()))
                .map(CattleByProduct::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal unsoldByProductPotentialRevenue = byProductList.stream()
                .filter(bp -> Boolean.FALSE.equals(bp.getSold()))
                .map(CattleByProduct::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        // Legacy gross fields — kept but not promoted as primary
        BigDecimal totalTruckCost = freightCost.add(slaughterCost);
        BigDecimal grossEstimatedRevenue = soldByProductRevenue;
        BigDecimal grossEstimatedMargin = grossEstimatedRevenue
                .subtract(purchaseCost).subtract(totalTruckCost)
                .setScale(2, RoundingMode.HALF_UP);

        // Build response
        TruckTripSummaryResponse response = new TruckTripSummaryResponse();

        // Base
        response.setTruckTripId(truckTrip.getId());
        response.setTripDate(truckTrip.getTripDate());
        response.setZone(truckTrip.getZone());
        response.setStatus(truckTrip.getStatus());
        response.setCreatedAt(truckTrip.getCreatedAt());
        response.setUpdatedAt(truckTrip.getUpdatedAt());

        // Conteos
        response.setCattleCount(cattleList.size());
        response.setProcessingCount(processingList.size());
        response.setCommercialUnitCount(commercialUnitCount);
        response.setIncompleteCattleCount(incompleteCattleCount);

        // Pesos y rendimiento
        response.setTotalLiveWeightLbs(totalLiveWeightLbs.setScale(2, RoundingMode.HALF_UP));
        response.setTotalProcessedWeightLbs(totalProcessedWeightLbs.setScale(2, RoundingMode.HALF_UP));
        response.setCommercialUnitWeightTotal(commercialUnitWeightTotal.setScale(2, RoundingMode.HALF_UP));
        response.setOverallYieldPercent(overallYieldPercent);
        response.setYieldAlert(yieldAlert);
        response.setYieldAlertMessage(yieldAlertMessage);

        // Costos Phase 1.1
        response.setPurchaseCost(purchaseCost);
        response.setFreightCost(freightCost);
        response.setSlaughterCost(slaughterCost);
        response.setMenudoPricePerCattle(menudoPricePerCattle.setScale(2, RoundingMode.HALF_UP));
        response.setMenudoTotal(menudoTotal);
        response.setTotalCost(totalCost);

        // Legacy butchering fields
        response.setTotalFrontLbs(totalFrontLbs.setScale(2, RoundingMode.HALF_UP));
        response.setTotalMiddleLbs(totalMiddleLbs.setScale(2, RoundingMode.HALF_UP));
        response.setTotalRearLbs(totalRearLbs.setScale(2, RoundingMode.HALF_UP));
        response.setTotalButcheringLbs(totalButcheringLbs.setScale(2, RoundingMode.HALF_UP));

        // Legacy gross/byproduct fields
        response.setTotalPurchaseAmount(purchaseCost);
        response.setTotalTruckCost(totalTruckCost);
        response.setExpectedYieldInRange(!yieldAlert);
        response.setByProductCount(byProductList.size());
        response.setTotalByProductRevenue(totalByProductRevenue);
        response.setSoldByProductRevenue(soldByProductRevenue);
        response.setUnsoldByProductPotentialRevenue(unsoldByProductPotentialRevenue);
        response.setGrossEstimatedRevenue(grossEstimatedRevenue);
        response.setGrossEstimatedMargin(grossEstimatedMargin);

        return response;
    }

    private BigDecimal calculateYieldPercent(BigDecimal processedWeightLbs, BigDecimal liveWeightLbs) {
        if (liveWeightLbs == null || liveWeightLbs.signum() <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return processedWeightLbs
                .multiply(BigDecimal.valueOf(100))
                .divide(liveWeightLbs, 2, RoundingMode.HALF_UP);
    }
}
