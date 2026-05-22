package com.ganadocontrol.ganado.service;

import com.ganadocontrol.ganado.api.dto.CattleProcessingCreateRequest;
import com.ganadocontrol.ganado.api.dto.CattleProcessingResponse;
import com.ganadocontrol.ganado.api.dto.CattleProcessingUpdateRequest;
import com.ganadocontrol.ganado.common.exception.BadRequestException;
import com.ganadocontrol.ganado.common.exception.NotFoundException;
import com.ganadocontrol.ganado.domain.cattle.Cattle;
import com.ganadocontrol.ganado.domain.processing.CattleProcessing;
import com.ganadocontrol.ganado.repository.CattleProcessingRepository;
import com.ganadocontrol.ganado.repository.CattleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CattleProcessingService {

    private static final BigDecimal MIN_EXPECTED_YIELD = new BigDecimal("59.00");
    private static final BigDecimal MAX_EXPECTED_YIELD = new BigDecimal("60.00");

    private final CattleProcessingRepository processingRepository;
    private final CattleRepository cattleRepository;
    private final TruckTripGuardService truckTripGuardService;

    public CattleProcessingService(CattleProcessingRepository processingRepository,
                                   CattleRepository cattleRepository,
                                   TruckTripGuardService truckTripGuardService) {
        this.processingRepository = processingRepository;
        this.cattleRepository = cattleRepository;
        this.truckTripGuardService = truckTripGuardService;
    }

    @Transactional
    public CattleProcessingResponse create(CattleProcessingCreateRequest request) {
        Cattle cattle = getCattle(request.getCattleId());
        truckTripGuardService.ensureTruckTripIsOpen(cattle.getTruckTrip());

        if (processingRepository.existsByCattleId(cattle.getId())) {
            throw new BadRequestException("La res ya tiene procesamiento registrado");
        }

        validateProcessedWeight(request.getProcessedWeightLbs(), cattle.getLiveWeightLbs());

        CattleProcessing entity = new CattleProcessing();
        entity.setCattle(cattle);
        entity.setProcessedWeightLbs(request.getProcessedWeightLbs());

        CattleProcessing saved = processingRepository.save(entity);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CattleProcessingResponse> findAll(Long truckTripId) {
        List<CattleProcessing> items = truckTripId == null
                ? processingRepository.findAll()
                : processingRepository.findByCattleTruckTripId(truckTripId);

        return items.stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public CattleProcessingResponse findById(Long id) {
        return mapToResponse(getProcessing(id));
    }

    @Transactional(readOnly = true)
    public CattleProcessingResponse findByCattleId(Long cattleId) {
        CattleProcessing entity = processingRepository.findByCattleId(cattleId)
                .orElseThrow(() -> new NotFoundException("Processing no encontrado para cattleId: " + cattleId));

        return mapToResponse(entity);
    }

    @Transactional
    public CattleProcessingResponse update(Long id, CattleProcessingUpdateRequest request) {
        CattleProcessing entity = getProcessing(id);
        truckTripGuardService.ensureTruckTripIsOpen(entity.getCattle().getTruckTrip());

        validateProcessedWeight(request.getProcessedWeightLbs(), entity.getCattle().getLiveWeightLbs());

        entity.setProcessedWeightLbs(request.getProcessedWeightLbs());

        CattleProcessing saved = processingRepository.save(entity);
        return mapToResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        CattleProcessing entity = getProcessing(id);
        truckTripGuardService.ensureTruckTripIsOpen(entity.getCattle().getTruckTrip());
        processingRepository.delete(entity);
    }

    private Cattle getCattle(Long id) {
        return cattleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cattle no encontrado con id: " + id));
    }

    private CattleProcessing getProcessing(Long id) {
        return processingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Processing no encontrado con id: " + id));
    }

    private void validateProcessedWeight(BigDecimal processedWeightLbs, BigDecimal liveWeightLbs) {
        if (processedWeightLbs.compareTo(liveWeightLbs) > 0) {
            throw new BadRequestException("El peso procesado no puede ser mayor que el peso en pie");
        }

        BigDecimal yieldPercent = CattleProcessingResponse.calculateYieldPercent(processedWeightLbs, liveWeightLbs);

        if (yieldPercent.compareTo(MIN_EXPECTED_YIELD) < 0 || yieldPercent.compareTo(MAX_EXPECTED_YIELD) > 0) {
            throw new BadRequestException(
                    "El rendimiento calculado (" + yieldPercent + "%) está fuera del rango esperado de 59% a 60%"
            );
        }
    }

    private CattleProcessingResponse mapToResponse(CattleProcessing entity) {
        CattleProcessingResponse response = new CattleProcessingResponse();
        response.setId(entity.getId());
        response.setCattleId(entity.getCattle().getId());
        response.setTruckTripId(entity.getCattle().getTruckTrip().getId());
        response.setLiveWeightLbs(entity.getCattle().getLiveWeightLbs());
        response.setProcessedWeightLbs(entity.getProcessedWeightLbs());
        response.setProcessingYieldPercent(
                CattleProcessingResponse.calculateYieldPercent(
                        entity.getProcessedWeightLbs(),
                        entity.getCattle().getLiveWeightLbs()
                )
        );
        response.setCreatedAt(entity.getCreatedAt());
        return response;
    }
}