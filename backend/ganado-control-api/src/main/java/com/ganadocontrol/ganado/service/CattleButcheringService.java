package com.ganadocontrol.ganado.service;

import com.ganadocontrol.ganado.api.dto.CattleButcheringCreateRequest;
import com.ganadocontrol.ganado.api.dto.CattleButcheringResponse;
import com.ganadocontrol.ganado.api.dto.CattleButcheringUpdateRequest;
import com.ganadocontrol.ganado.common.exception.BadRequestException;
import com.ganadocontrol.ganado.common.exception.NotFoundException;
import com.ganadocontrol.ganado.domain.butchering.CattleButchering;
import com.ganadocontrol.ganado.domain.cattle.Cattle;
import com.ganadocontrol.ganado.domain.processing.CattleProcessing;
import com.ganadocontrol.ganado.repository.CattleButcheringRepository;
import com.ganadocontrol.ganado.repository.CattleProcessingRepository;
import com.ganadocontrol.ganado.repository.CattleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

// TODO Phase 1.1:
// Legacy service retained temporarily for backward compatibility.
// Functional flow moved to cattle_commercial_unit.
@Service
public class CattleButcheringService {

    private final CattleButcheringRepository butcheringRepository;
    private final CattleRepository cattleRepository;
    private final CattleProcessingRepository processingRepository;
    private final TruckTripGuardService truckTripGuardService;

    public CattleButcheringService(CattleButcheringRepository butcheringRepository,
                                   CattleRepository cattleRepository,
                                   CattleProcessingRepository processingRepository,
                                   TruckTripGuardService truckTripGuardService) {
        this.butcheringRepository = butcheringRepository;
        this.cattleRepository = cattleRepository;
        this.processingRepository = processingRepository;
        this.truckTripGuardService = truckTripGuardService;
    }

    @Transactional
    public CattleButcheringResponse create(CattleButcheringCreateRequest request) {
        Cattle cattle = getCattle(request.getCattleId());
        truckTripGuardService.ensureTruckTripIsOpen(cattle.getTruckTrip());

        if (butcheringRepository.existsByCattleId(cattle.getId())) {
            throw new BadRequestException("La res ya tiene despiece registrado");
        }

        CattleProcessing processing = getProcessingByCattleId(cattle.getId());
        BigDecimal total = sumParts(request.getFrontLbs(), request.getMiddleLbs(), request.getRearLbs());

        validatePartsAgainstProcessedWeight(total, processing.getProcessedWeightLbs());

        CattleButchering entity = new CattleButchering();
        entity.setCattle(cattle);
        entity.setFrontLbs(request.getFrontLbs());
        entity.setMiddleLbs(request.getMiddleLbs());
        entity.setRearLbs(request.getRearLbs());

        CattleButchering saved = butcheringRepository.save(entity);
        return mapToResponse(saved, processing.getProcessedWeightLbs());
    }

    @Transactional(readOnly = true)
    public List<CattleButcheringResponse> findAll(Long truckTripId) {
        List<CattleButchering> items = truckTripId == null
                ? butcheringRepository.findAll()
                : butcheringRepository.findByCattleTruckTripId(truckTripId);

        return items.stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public CattleButcheringResponse findById(Long id) {
        return mapToResponse(getButchering(id));
    }

    @Transactional(readOnly = true)
    public CattleButcheringResponse findByCattleId(Long cattleId) {
        CattleButchering entity = butcheringRepository.findByCattleId(cattleId)
                .orElseThrow(() -> new NotFoundException("Butchering no encontrado para cattleId: " + cattleId));

        return mapToResponse(entity);
    }

    @Transactional
    public CattleButcheringResponse update(Long id, CattleButcheringUpdateRequest request) {
        CattleButchering entity = getButchering(id);
        truckTripGuardService.ensureTruckTripIsOpen(entity.getCattle().getTruckTrip());

        CattleProcessing processing = getProcessingByCattleId(entity.getCattle().getId());
        BigDecimal total = sumParts(request.getFrontLbs(), request.getMiddleLbs(), request.getRearLbs());
        validatePartsAgainstProcessedWeight(total, processing.getProcessedWeightLbs());

        entity.setFrontLbs(request.getFrontLbs());
        entity.setMiddleLbs(request.getMiddleLbs());
        entity.setRearLbs(request.getRearLbs());

        CattleButchering saved = butcheringRepository.save(entity);
        return mapToResponse(saved, processing.getProcessedWeightLbs());
    }

    @Transactional
    public void delete(Long id) {
        CattleButchering entity = getButchering(id);
        truckTripGuardService.ensureTruckTripIsOpen(entity.getCattle().getTruckTrip());
        butcheringRepository.delete(entity);
    }

    private Cattle getCattle(Long id) {
        return cattleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cattle no encontrado con id: " + id));
    }

    private CattleProcessing getProcessingByCattleId(Long cattleId) {
        return processingRepository.findByCattleId(cattleId)
                .orElseThrow(() -> new BadRequestException("La res debe tener processing antes de registrar el despiece"));
    }

    private CattleButchering getButchering(Long id) {
        return butcheringRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Butchering no encontrado con id: " + id));
    }

    private BigDecimal sumParts(BigDecimal frontLbs, BigDecimal middleLbs, BigDecimal rearLbs) {
        return frontLbs.add(middleLbs).add(rearLbs);
    }

    private void validatePartsAgainstProcessedWeight(BigDecimal totalParts, BigDecimal processedWeightLbs) {
        if (totalParts.compareTo(processedWeightLbs) != 0) {
            throw new BadRequestException(
                    "La suma del despiece debe ser igual al peso procesado. Total despiece: "
                            + totalParts + ", peso procesado: " + processedWeightLbs
            );
        }
    }

    private CattleButcheringResponse mapToResponse(CattleButchering entity) {
        CattleProcessing processing = getProcessingByCattleId(entity.getCattle().getId());
        return mapToResponse(entity, processing.getProcessedWeightLbs());
    }

    private CattleButcheringResponse mapToResponse(CattleButchering entity, BigDecimal processedWeightLbs) {
        CattleButcheringResponse response = new CattleButcheringResponse();
        response.setId(entity.getId());
        response.setCattleId(entity.getCattle().getId());
        response.setTruckTripId(entity.getCattle().getTruckTrip().getId());
        response.setProcessedWeightLbs(processedWeightLbs);
        response.setFrontLbs(entity.getFrontLbs());
        response.setMiddleLbs(entity.getMiddleLbs());
        response.setRearLbs(entity.getRearLbs());
        response.setTotalButcheringLbs(sumParts(entity.getFrontLbs(), entity.getMiddleLbs(), entity.getRearLbs()));
        response.setCreatedAt(entity.getCreatedAt());
        return response;
    }
}