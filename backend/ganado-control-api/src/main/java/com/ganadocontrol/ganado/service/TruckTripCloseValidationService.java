package com.ganadocontrol.ganado.service;

import com.ganadocontrol.ganado.common.exception.ConflictException;
import com.ganadocontrol.ganado.common.exception.NotFoundException;
import com.ganadocontrol.ganado.domain.cattle.Cattle;
import com.ganadocontrol.ganado.domain.processing.CattleProcessing;
import com.ganadocontrol.ganado.domain.trucktrip.TruckTrip;
import com.ganadocontrol.ganado.repository.CattleButcheringRepository;
import com.ganadocontrol.ganado.repository.CattleProcessingRepository;
import com.ganadocontrol.ganado.repository.CattleRepository;
import com.ganadocontrol.ganado.repository.TruckTripRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class TruckTripCloseValidationService {

    private final TruckTripRepository truckTripRepository;
    private final CattleRepository cattleRepository;
    private final CattleProcessingRepository processingRepository;
    private final TruckTripCommercialValidationService commercialValidationService;

    // TODO Phase 1.1:
    // Legacy dependency retained temporarily for backward compatibility.
    // Functional flow moved to cattle_commercial_unit.
    @SuppressWarnings("unused")
    private final CattleButcheringRepository butcheringRepository;

    public TruckTripCloseValidationService(TruckTripRepository truckTripRepository,
                                           CattleRepository cattleRepository,
                                           CattleProcessingRepository processingRepository,
                                           CattleButcheringRepository butcheringRepository,
                                           TruckTripCommercialValidationService commercialValidationService) {
        this.truckTripRepository = truckTripRepository;
        this.cattleRepository = cattleRepository;
        this.processingRepository = processingRepository;
        this.butcheringRepository = butcheringRepository;
        this.commercialValidationService = commercialValidationService;
    }

    @Transactional(readOnly = true)
    public void validateCanClose(Long truckTripId) {
        TruckTrip truckTrip = truckTripRepository.findById(truckTripId)
                .orElseThrow(() -> new NotFoundException("TruckTrip no encontrado con id: " + truckTripId));

        if ("CLOSED".equalsIgnoreCase(truckTrip.getStatus())) {
            throw new ConflictException("El camión/viaje ya está cerrado");
        }

        List<Cattle> cattleList = cattleRepository.findByTruckTripId(truckTripId);
        if (cattleList.isEmpty()) {
            throw new ConflictException("No se puede cerrar el camión porque no tiene reses registradas");
        }

        List<CattleProcessing> processingList = processingRepository.findByCattleTruckTripId(truckTripId);
        Map<Long, CattleProcessing> processingByCattleId = processingList.stream()
                .collect(Collectors.toMap(p -> p.getCattle().getId(), Function.identity()));

        for (Cattle cattle : cattleList) {
            Long cattleId = cattle.getId();

            if (!processingByCattleId.containsKey(cattleId)) {
                throw new ConflictException(
                        "No se puede cerrar el camión porque la res " + cattle.getCattleNumber()
                                + " no tiene processing");
            }

            // Phase 1.1: commercial unit combination and weight validation per cattle.
            // Throws BadRequestException with clear message if incomplete.
            commercialValidationService.validateCattleCommercialCompletion(cattleId);
        }

        // Legacy butchering validation — retained but no longer enforced at close.
        // TODO Phase 1.1:
        // Legacy endpoint retained temporarily for backward compatibility.
        // Functional flow moved to cattle_commercial_unit.
        //
        // List<CattleButchering> butcheringList = butcheringRepository.findByCattleTruckTripId(truckTripId);
        // Map<Long, CattleButchering> butcheringByCattleId = butcheringList.stream()
        //         .collect(Collectors.toMap(b -> b.getCattle().getId(), Function.identity()));
        // for (Cattle cattle : cattleList) {
        //     CattleButchering butchering = butcheringByCattleId.get(cattle.getId());
        //     if (butchering == null) {
        //         throw new ConflictException("La res " + cattle.getCattleNumber() + " no tiene butchering");
        //     }
        //     BigDecimal totalButchering = butchering.getFrontLbs()
        //             .add(butchering.getMiddleLbs())
        //             .add(butchering.getRearLbs());
        //     if (totalButchering.compareTo(processingByCattleId.get(cattle.getId()).getProcessedWeightLbs()) != 0) {
        //         throw new ConflictException("La res " + cattle.getCattleNumber()
        //                 + " tiene despiece que no cuadra con el peso procesado");
        //     }
        // }
    }
}
