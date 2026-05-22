package com.ganadocontrol.ganado.service;

import com.ganadocontrol.ganado.common.exception.ConflictException;
import com.ganadocontrol.ganado.common.exception.NotFoundException;
import com.ganadocontrol.ganado.domain.butchering.CattleButchering;
import com.ganadocontrol.ganado.domain.cattle.Cattle;
import com.ganadocontrol.ganado.domain.processing.CattleProcessing;
import com.ganadocontrol.ganado.domain.trucktrip.TruckTrip;
import com.ganadocontrol.ganado.repository.CattleButcheringRepository;
import com.ganadocontrol.ganado.repository.CattleProcessingRepository;
import com.ganadocontrol.ganado.repository.CattleRepository;
import com.ganadocontrol.ganado.repository.TruckTripRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class TruckTripCloseValidationService {

    private final TruckTripRepository truckTripRepository;
    private final CattleRepository cattleRepository;
    private final CattleProcessingRepository processingRepository;
    private final CattleButcheringRepository butcheringRepository;

    public TruckTripCloseValidationService(TruckTripRepository truckTripRepository,
                                           CattleRepository cattleRepository,
                                           CattleProcessingRepository processingRepository,
                                           CattleButcheringRepository butcheringRepository) {
        this.truckTripRepository = truckTripRepository;
        this.cattleRepository = cattleRepository;
        this.processingRepository = processingRepository;
        this.butcheringRepository = butcheringRepository;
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
        List<CattleButchering> butcheringList = butcheringRepository.findByCattleTruckTripId(truckTripId);

        Map<Long, CattleProcessing> processingByCattleId = processingList.stream()
                .collect(Collectors.toMap(p -> p.getCattle().getId(), Function.identity()));

        Map<Long, CattleButchering> butcheringByCattleId = butcheringList.stream()
                .collect(Collectors.toMap(b -> b.getCattle().getId(), Function.identity()));

        for (Cattle cattle : cattleList) {
            Long cattleId = cattle.getId();

            CattleProcessing processing = processingByCattleId.get(cattleId);
            if (processing == null) {
                throw new ConflictException(
                        "No se puede cerrar el camión porque la res " + cattle.getCattleNumber() + " no tiene processing"
                );
            }

            CattleButchering butchering = butcheringByCattleId.get(cattleId);
            if (butchering == null) {
                throw new ConflictException(
                        "No se puede cerrar el camión porque la res " + cattle.getCattleNumber() + " no tiene butchering"
                );
            }

            BigDecimal totalButchering = butchering.getFrontLbs()
                    .add(butchering.getMiddleLbs())
                    .add(butchering.getRearLbs());

            if (totalButchering.compareTo(processing.getProcessedWeightLbs()) != 0) {
                throw new ConflictException(
                        "No se puede cerrar el camión porque la res " + cattle.getCattleNumber()
                                + " tiene despiece que no cuadra con el peso procesado"
                );
            }
        }
    }
}