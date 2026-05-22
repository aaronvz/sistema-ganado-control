package com.ganadocontrol.ganado.service;

import com.ganadocontrol.ganado.api.dto.CattleByProductCreateRequest;
import com.ganadocontrol.ganado.api.dto.CattleByProductResponse;
import com.ganadocontrol.ganado.api.dto.CattleByProductUpdateRequest;
import com.ganadocontrol.ganado.common.exception.NotFoundException;
import com.ganadocontrol.ganado.domain.byproduct.CattleByProduct;
import com.ganadocontrol.ganado.domain.cattle.Cattle;
import com.ganadocontrol.ganado.repository.CattleByProductRepository;
import com.ganadocontrol.ganado.repository.CattleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// TODO Phase 1.1:
// Legacy service retained temporarily for backward compatibility.
// Functional flow moved to cattle_commercial_unit.
@Service
public class CattleByProductService {

    private final CattleByProductRepository byProductRepository;
    private final CattleRepository cattleRepository;
    private final TruckTripGuardService truckTripGuardService;

    public CattleByProductService(CattleByProductRepository byProductRepository,
                                  CattleRepository cattleRepository,
                                  TruckTripGuardService truckTripGuardService) {
        this.byProductRepository = byProductRepository;
        this.cattleRepository = cattleRepository;
        this.truckTripGuardService = truckTripGuardService;
    }

    @Transactional
    public CattleByProductResponse create(CattleByProductCreateRequest request) {
        Cattle cattle = getCattle(request.getCattleId());
        truckTripGuardService.ensureTruckTripIsOpen(cattle.getTruckTrip());

        CattleByProduct entity = new CattleByProduct();
        entity.setCattle(cattle);
        entity.setType(normalizeType(request.getType()));
        entity.setPrice(request.getPrice());
        entity.setSold(request.getSold());

        CattleByProduct saved = byProductRepository.save(entity);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CattleByProductResponse> findAll(Long truckTripId, Long cattleId) {
        List<CattleByProduct> items;

        if (cattleId != null) {
            getCattle(cattleId);
            items = byProductRepository.findByCattleId(cattleId);
        } else if (truckTripId != null) {
            items = byProductRepository.findByCattleTruckTripId(truckTripId);
        } else {
            items = byProductRepository.findAll();
        }

        return items.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CattleByProductResponse findById(Long id) {
        return mapToResponse(getByProduct(id));
    }

    @Transactional
    public CattleByProductResponse update(Long id, CattleByProductUpdateRequest request) {
        CattleByProduct entity = getByProduct(id);
        truckTripGuardService.ensureTruckTripIsOpen(entity.getCattle().getTruckTrip());

        entity.setType(normalizeType(request.getType()));
        entity.setPrice(request.getPrice());
        entity.setSold(request.getSold());

        CattleByProduct saved = byProductRepository.save(entity);
        return mapToResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        CattleByProduct entity = getByProduct(id);
        truckTripGuardService.ensureTruckTripIsOpen(entity.getCattle().getTruckTrip());
        byProductRepository.delete(entity);
    }

    private Cattle getCattle(Long id) {
        return cattleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cattle no encontrado con id: " + id));
    }

    private CattleByProduct getByProduct(Long id) {
        return byProductRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("ByProduct no encontrado con id: " + id));
    }

    private String normalizeType(String type) {
        return type.trim().toUpperCase();
    }

    private CattleByProductResponse mapToResponse(CattleByProduct entity) {
        CattleByProductResponse response = new CattleByProductResponse();
        response.setId(entity.getId());
        response.setCattleId(entity.getCattle().getId());
        response.setTruckTripId(entity.getCattle().getTruckTrip().getId());
        response.setType(entity.getType());
        response.setPrice(entity.getPrice());
        response.setSold(entity.getSold());
        response.setCreatedAt(entity.getCreatedAt());
        return response;
    }
}