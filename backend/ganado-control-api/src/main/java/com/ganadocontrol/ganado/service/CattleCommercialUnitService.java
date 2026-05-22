package com.ganadocontrol.ganado.service;

import com.ganadocontrol.ganado.api.dto.CommercialUnitCreateRequest;
import com.ganadocontrol.ganado.api.dto.CommercialUnitResponse;
import com.ganadocontrol.ganado.api.dto.CommercialUnitUpdateRequest;
import com.ganadocontrol.ganado.common.exception.BadRequestException;
import com.ganadocontrol.ganado.common.exception.NotFoundException;
import com.ganadocontrol.ganado.domain.butchering.CattleCommercialUnit;
import com.ganadocontrol.ganado.domain.cattle.Cattle;
import com.ganadocontrol.ganado.domain.processing.CattleProcessing;
import com.ganadocontrol.ganado.repository.CattleCommercialUnitRepository;
import com.ganadocontrol.ganado.repository.CattleProcessingRepository;
import com.ganadocontrol.ganado.repository.CattleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class CattleCommercialUnitService {

    private static final Set<String> VALID_UNIT_CODES = Set.of("A", "M", "D1", "D2", "T1", "T2");

    private final CattleCommercialUnitRepository repository;
    private final CattleRepository cattleRepository;
    private final CattleProcessingRepository processingRepository;
    private final TruckTripGuardService truckTripGuardService;

    public CattleCommercialUnitService(CattleCommercialUnitRepository repository,
                                       CattleRepository cattleRepository,
                                       CattleProcessingRepository processingRepository,
                                       TruckTripGuardService truckTripGuardService) {
        this.repository = repository;
        this.cattleRepository = cattleRepository;
        this.processingRepository = processingRepository;
        this.truckTripGuardService = truckTripGuardService;
    }

    @Transactional
    public CommercialUnitResponse create(CommercialUnitCreateRequest request) {
        Cattle cattle = getCattle(request.getCattleId());
        truckTripGuardService.ensureTruckTripIsOpen(cattle.getTruckTrip());

        String unitCode = normalizeUnitCode(request.getUnitCode());
        validateUnitCode(unitCode);

        if (repository.existsByCattleIdAndUnitCodeIgnoreCase(cattle.getId(), unitCode)) {
            throw new BadRequestException(
                    "Ya existe una unidad comercial con código '" + unitCode + "' para esta res");
        }

        Optional<CattleProcessing> processingOpt = processingRepository.findByCattleId(cattle.getId());
        if (processingOpt.isPresent()) {
            BigDecimal processedWeightLbs = processingOpt.get().getProcessedWeightLbs();
            BigDecimal currentTotal = sumWeightByCattle(cattle.getId());
            if (currentTotal.add(request.getWeightLbs()).compareTo(processedWeightLbs) > 0) {
                throw new BadRequestException(
                        "La suma de unidades comerciales excede el peso procesado (" + processedWeightLbs + " lbs)");
            }
        }

        CattleCommercialUnit entity = new CattleCommercialUnit();
        entity.setCattle(cattle);
        entity.setUnitCode(unitCode);
        entity.setWeightLbs(request.getWeightLbs());
        entity.setCustomerName(request.getCustomerName());
        entity.setNotes(request.getNotes());

        return mapToResponse(repository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<CommercialUnitResponse> findAll(Long truckTripId, Long cattleId) {
        if (cattleId != null) {
            return repository.findByCattleId(cattleId).stream().map(this::mapToResponse).toList();
        }
        if (truckTripId != null) {
            return repository.findByCattleTruckTripId(truckTripId).stream().map(this::mapToResponse).toList();
        }
        return repository.findAll().stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public CommercialUnitResponse findById(Long id) {
        return mapToResponse(getEntity(id));
    }

    @Transactional(readOnly = true)
    public List<CommercialUnitResponse> findByCattleId(Long cattleId) {
        return repository.findByCattleId(cattleId).stream().map(this::mapToResponse).toList();
    }

    @Transactional
    public CommercialUnitResponse update(Long id, CommercialUnitUpdateRequest request) {
        CattleCommercialUnit entity = getEntity(id);
        truckTripGuardService.ensureTruckTripIsOpen(entity.getCattle().getTruckTrip());

        String unitCode = normalizeUnitCode(request.getUnitCode());
        validateUnitCode(unitCode);

        boolean codeChanged = !unitCode.equalsIgnoreCase(entity.getUnitCode());
        if (codeChanged && repository.existsByCattleIdAndUnitCodeIgnoreCase(entity.getCattle().getId(), unitCode)) {
            throw new BadRequestException(
                    "Ya existe una unidad comercial con código '" + unitCode + "' para esta res");
        }

        Optional<CattleProcessing> processingOpt = processingRepository.findByCattleId(entity.getCattle().getId());
        if (processingOpt.isPresent()) {
            BigDecimal processedWeightLbs = processingOpt.get().getProcessedWeightLbs();
            BigDecimal currentTotal = sumWeightByCattle(entity.getCattle().getId());
            BigDecimal newTotal = currentTotal.subtract(entity.getWeightLbs()).add(request.getWeightLbs());
            if (newTotal.compareTo(processedWeightLbs) > 0) {
                throw new BadRequestException(
                        "La suma de unidades comerciales excede el peso procesado (" + processedWeightLbs + " lbs)");
            }
        }

        entity.setUnitCode(unitCode);
        entity.setWeightLbs(request.getWeightLbs());
        entity.setCustomerName(request.getCustomerName());
        entity.setNotes(request.getNotes());

        return mapToResponse(repository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        CattleCommercialUnit entity = getEntity(id);
        truckTripGuardService.ensureTruckTripIsOpen(entity.getCattle().getTruckTrip());
        repository.delete(entity);
    }

    private Cattle getCattle(Long id) {
        return cattleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cattle no encontrado con id: " + id));
    }

    private CattleCommercialUnit getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Unidad comercial no encontrada con id: " + id));
    }

    private String normalizeUnitCode(String unitCode) {
        return unitCode == null ? null : unitCode.trim().toUpperCase();
    }

    private void validateUnitCode(String unitCode) {
        if (!VALID_UNIT_CODES.contains(unitCode)) {
            throw new BadRequestException(
                    "Código de unidad inválido '" + unitCode + "'. Valores permitidos: A, M, D1, D2, T1, T2");
        }
    }

    private BigDecimal sumWeightByCattle(Long cattleId) {
        return repository.findByCattleId(cattleId).stream()
                .map(CattleCommercialUnit::getWeightLbs)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private CommercialUnitResponse mapToResponse(CattleCommercialUnit entity) {
        CommercialUnitResponse response = new CommercialUnitResponse();
        response.setId(entity.getId());
        response.setCattleId(entity.getCattle().getId());
        response.setTruckTripId(entity.getCattle().getTruckTrip().getId());
        response.setUnitCode(entity.getUnitCode());
        response.setDisplayCode(resolveDisplayCode(entity.getUnitCode()));
        response.setDescription(resolveDescription(entity.getUnitCode()));
        response.setWeightLbs(entity.getWeightLbs());
        response.setCustomerName(entity.getCustomerName());
        response.setNotes(entity.getNotes());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }

    private String resolveDisplayCode(String unitCode) {
        return switch (unitCode) {
            case "A"  -> "A";
            case "M"  -> "M";
            case "D1" -> "D";
            case "D2" -> "D";
            case "T1" -> "T";
            case "T2" -> "T";
            default   -> unitCode;
        };
    }

    private String resolveDescription(String unitCode) {
        return switch (unitCode) {
            case "A"  -> "Media de aguja";
            case "M"  -> "Media sin cola";
            case "D1" -> "Delantera 1";
            case "D2" -> "Delantera 2";
            case "T1" -> "Trasera 1";
            case "T2" -> "Trasera 2";
            default   -> unitCode;
        };
    }
}
