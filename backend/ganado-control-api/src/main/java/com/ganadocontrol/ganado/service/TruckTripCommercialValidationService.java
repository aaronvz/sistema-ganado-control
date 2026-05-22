package com.ganadocontrol.ganado.service;

import com.ganadocontrol.ganado.common.exception.BadRequestException;
import com.ganadocontrol.ganado.domain.butchering.CattleCommercialUnit;
import com.ganadocontrol.ganado.domain.processing.CattleProcessing;
import com.ganadocontrol.ganado.repository.CattleCommercialUnitRepository;
import com.ganadocontrol.ganado.repository.CattleProcessingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TruckTripCommercialValidationService {

    private static final List<Set<String>> VALID_COMBINATIONS = List.of(
            Set.of("A", "M"),
            Set.of("A", "D1", "T1"),
            Set.of("M", "D1", "T1"),
            Set.of("D1", "D2", "T1", "T2")
    );

    private final CattleCommercialUnitRepository commercialUnitRepository;
    private final CattleProcessingRepository processingRepository;

    public TruckTripCommercialValidationService(CattleCommercialUnitRepository commercialUnitRepository,
                                                CattleProcessingRepository processingRepository) {
        this.commercialUnitRepository = commercialUnitRepository;
        this.processingRepository = processingRepository;
    }

    @Transactional(readOnly = true)
    public void validateCattleCommercialCompletion(Long cattleId) {
        Optional<CattleProcessing> processingOpt = processingRepository.findByCattleId(cattleId);
        if (processingOpt.isEmpty()) {
            throw new BadRequestException("Cattle " + cattleId + " does not have processing registered");
        }

        List<CattleCommercialUnit> units = commercialUnitRepository.findByCattleId(cattleId);
        if (units.isEmpty()) {
            throw new BadRequestException("Cattle " + cattleId + " has no commercial units registered");
        }

        Set<String> codes = normalizeCodes(units);
        if (!hasValidCombination(codes)) {
            throw new BadRequestException("Cattle " + cattleId + " has invalid commercial unit combination");
        }

        BigDecimal totalWeight = calculateTotalWeight(units).setScale(2, RoundingMode.HALF_UP);
        BigDecimal processedWeight = processingOpt.get().getProcessedWeightLbs().setScale(2, RoundingMode.HALF_UP);
        if (totalWeight.compareTo(processedWeight) != 0) {
            throw new BadRequestException(
                    "Commercial unit total weight does not match processed weight for cattle " + cattleId);
        }
    }

    /**
     * Non-throwing version used by summary to count incomplete cattle.
     */
    @Transactional(readOnly = true)
    public boolean isCattleCommercialComplete(Long cattleId) {
        Optional<CattleProcessing> processingOpt = processingRepository.findByCattleId(cattleId);
        if (processingOpt.isEmpty()) {
            return false;
        }

        List<CattleCommercialUnit> units = commercialUnitRepository.findByCattleId(cattleId);
        if (units.isEmpty()) {
            return false;
        }

        Set<String> codes = normalizeCodes(units);
        if (!hasValidCombination(codes)) {
            return false;
        }

        BigDecimal totalWeight = calculateTotalWeight(units).setScale(2, RoundingMode.HALF_UP);
        BigDecimal processedWeight = processingOpt.get().getProcessedWeightLbs().setScale(2, RoundingMode.HALF_UP);
        return totalWeight.compareTo(processedWeight) == 0;
    }

    private boolean hasValidCombination(Set<String> codes) {
        return VALID_COMBINATIONS.stream().anyMatch(valid -> valid.equals(codes));
    }

    private Set<String> normalizeCodes(List<CattleCommercialUnit> units) {
        return units.stream()
                .map(u -> u.getUnitCode().toUpperCase().trim())
                .collect(Collectors.toSet());
    }

    private BigDecimal calculateTotalWeight(List<CattleCommercialUnit> units) {
        return units.stream()
                .map(CattleCommercialUnit::getWeightLbs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
