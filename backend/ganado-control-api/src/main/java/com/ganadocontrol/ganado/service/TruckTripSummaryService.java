package com.ganadocontrol.ganado.service;

import com.ganadocontrol.ganado.api.dto.TruckTripSummaryResponse;
import com.ganadocontrol.ganado.common.exception.NotFoundException;
import com.ganadocontrol.ganado.domain.byproduct.CattleByProduct;
import com.ganadocontrol.ganado.domain.butchering.CattleButchering;
import com.ganadocontrol.ganado.domain.cattle.Cattle;
import com.ganadocontrol.ganado.domain.processing.CattleProcessing;
import com.ganadocontrol.ganado.domain.trucktrip.TruckTrip;
import com.ganadocontrol.ganado.repository.CattleByProductRepository;
import com.ganadocontrol.ganado.repository.CattleButcheringRepository;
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
    private final CattleButcheringRepository butcheringRepository;
    private final CattleByProductRepository byProductRepository;

    public TruckTripSummaryService(TruckTripRepository truckTripRepository,
                                   CattleRepository cattleRepository,
                                   CattleProcessingRepository processingRepository,
                                   CattleButcheringRepository butcheringRepository,
                                   CattleByProductRepository byProductRepository) {
        this.truckTripRepository = truckTripRepository;
        this.cattleRepository = cattleRepository;
        this.processingRepository = processingRepository;
        this.butcheringRepository = butcheringRepository;
        this.byProductRepository = byProductRepository;
    }

    @Transactional(readOnly = true)
    public TruckTripSummaryResponse getSummary(Long truckTripId) {
        TruckTrip truckTrip = truckTripRepository.findById(truckTripId)
                .orElseThrow(() -> new NotFoundException("TruckTrip no encontrado con id: " + truckTripId));

        List<Cattle> cattleList = cattleRepository.findByTruckTripId(truckTripId);
        List<CattleProcessing> processingList = processingRepository.findByCattleTruckTripId(truckTripId);
        List<CattleButchering> butcheringList = butcheringRepository.findByCattleTruckTripId(truckTripId);
        List<CattleByProduct> byProductList = byProductRepository.findByCattleTruckTripId(truckTripId);

        BigDecimal totalLiveWeightLbs = cattleList.stream()
                .map(Cattle::getLiveWeightLbs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPurchaseAmount = cattleList.stream()
                .map(c -> c.getLiveWeightLbs().multiply(c.getBuyPricePerLb()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalProcessedWeightLbs = processingList.stream()
                .map(CattleProcessing::getProcessedWeightLbs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal overallYieldPercent = calculateYieldPercent(totalProcessedWeightLbs, totalLiveWeightLbs);
        boolean expectedYieldInRange = overallYieldPercent.compareTo(MIN_EXPECTED_YIELD) >= 0
                && overallYieldPercent.compareTo(MAX_EXPECTED_YIELD) <= 0;

        BigDecimal totalFrontLbs = butcheringList.stream()
                .map(CattleButchering::getFrontLbs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalMiddleLbs = butcheringList.stream()
                .map(CattleButchering::getMiddleLbs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalRearLbs = butcheringList.stream()
                .map(CattleButchering::getRearLbs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalButcheringLbs = totalFrontLbs.add(totalMiddleLbs).add(totalRearLbs);

        BigDecimal totalByProductRevenue = byProductList.stream()
                .map(CattleByProduct::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal soldByProductRevenue = byProductList.stream()
                .filter(bp -> Boolean.TRUE.equals(bp.getSold()))
                .map(CattleByProduct::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal unsoldByProductPotentialRevenue = byProductList.stream()
                .filter(bp -> Boolean.FALSE.equals(bp.getSold()))
                .map(CattleByProduct::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalTruckCost = truckTrip.getFreightCost()
                .add(truckTrip.getSlaughterCost())
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal grossEstimatedRevenue = soldByProductRevenue;
        BigDecimal grossEstimatedMargin = grossEstimatedRevenue
                .subtract(totalPurchaseAmount)
                .subtract(totalTruckCost)
                .setScale(2, RoundingMode.HALF_UP);

        TruckTripSummaryResponse response = new TruckTripSummaryResponse();
        response.setTruckTripId(truckTrip.getId());
        response.setTripDate(truckTrip.getTripDate());
        response.setZone(truckTrip.getZone());
        response.setStatus(truckTrip.getStatus());
        response.setCreatedAt(truckTrip.getCreatedAt());

        response.setCattleCount(cattleList.size());

        response.setTotalLiveWeightLbs(totalLiveWeightLbs.setScale(2, RoundingMode.HALF_UP));
        response.setTotalPurchaseAmount(totalPurchaseAmount);

        response.setFreightCost(truckTrip.getFreightCost().setScale(2, RoundingMode.HALF_UP));
        response.setSlaughterCost(truckTrip.getSlaughterCost().setScale(2, RoundingMode.HALF_UP));
        response.setTotalTruckCost(totalTruckCost);

        response.setTotalProcessedWeightLbs(totalProcessedWeightLbs.setScale(2, RoundingMode.HALF_UP));
        response.setOverallYieldPercent(overallYieldPercent);
        response.setExpectedYieldInRange(expectedYieldInRange);

        response.setTotalFrontLbs(totalFrontLbs.setScale(2, RoundingMode.HALF_UP));
        response.setTotalMiddleLbs(totalMiddleLbs.setScale(2, RoundingMode.HALF_UP));
        response.setTotalRearLbs(totalRearLbs.setScale(2, RoundingMode.HALF_UP));
        response.setTotalButcheringLbs(totalButcheringLbs.setScale(2, RoundingMode.HALF_UP));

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