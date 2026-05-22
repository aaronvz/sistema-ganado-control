package com.ganadocontrol.ganado.service;

import com.ganadocontrol.ganado.api.dto.CattleCreateRequest;
import com.ganadocontrol.ganado.api.dto.CattleResponse;
import com.ganadocontrol.ganado.api.dto.CattleUpdateRequest;
import com.ganadocontrol.ganado.common.exception.BadRequestException;
import com.ganadocontrol.ganado.common.exception.NotFoundException;
import com.ganadocontrol.ganado.domain.cattle.Cattle;
import com.ganadocontrol.ganado.domain.trucktrip.TruckTrip;
import com.ganadocontrol.ganado.repository.CattleRepository;
import com.ganadocontrol.ganado.repository.TruckTripRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.util.List;

@Service
public class CattleService {

    private final CattleRepository cattleRepository;
    private final TruckTripRepository truckTripRepository;
    private final TruckTripGuardService truckTripGuardService;

    public CattleService(CattleRepository cattleRepository,
                         TruckTripRepository truckTripRepository,
                         TruckTripGuardService truckTripGuardService) {
        this.cattleRepository = cattleRepository;
        this.truckTripRepository = truckTripRepository;
        this.truckTripGuardService = truckTripGuardService;
    }

    @Transactional
    public CattleResponse create(CattleCreateRequest request) {
        TruckTrip truckTrip = getTruckTrip(request.getTruckTripId());
        truckTripGuardService.ensureTruckTripIsOpen(truckTrip);

        String normalizedCattleNumber = normalizeCattleNumber(request.getCattleNumber());
        validateUniqueCattleNumber(truckTrip.getId(), normalizedCattleNumber, null);

        Cattle entity = new Cattle();
        entity.setTruckTrip(truckTrip);
        entity.setCattleNumber(normalizedCattleNumber);
        entity.setLiveWeightLbs(request.getLiveWeightLbs());
        entity.setBuyPricePerLb(request.getBuyPricePerLb());

        Cattle saved = cattleRepository.save(entity);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CattleResponse> findAll() {
        return cattleRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CattleResponse> findByTruckTripId(Long truckTripId) {
        getTruckTrip(truckTripId);

        return cattleRepository.findByTruckTripId(truckTripId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CattleResponse findById(Long id) {
        return mapToResponse(getCattle(id));
    }

    @Transactional
    public CattleResponse update(Long id, CattleUpdateRequest request) {
        Cattle entity = getCattle(id);
        truckTripGuardService.ensureTruckTripIsOpen(entity.getTruckTrip());

        String normalizedCattleNumber = normalizeCattleNumber(request.getCattleNumber());
        validateUniqueCattleNumber(entity.getTruckTrip().getId(), normalizedCattleNumber, entity.getId());

        entity.setCattleNumber(normalizedCattleNumber);
        entity.setLiveWeightLbs(request.getLiveWeightLbs());
        entity.setBuyPricePerLb(request.getBuyPricePerLb());

        Cattle saved = cattleRepository.save(entity);
        return mapToResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        Cattle entity = getCattle(id);
        truckTripGuardService.ensureTruckTripIsOpen(entity.getTruckTrip());
        cattleRepository.delete(entity);
    }

    private TruckTrip getTruckTrip(Long truckTripId) {
        return truckTripRepository.findById(truckTripId)
                .orElseThrow(() -> new NotFoundException("TruckTrip no encontrado con id: " + truckTripId));
    }

    private Cattle getCattle(Long id) {
        return cattleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cattle no encontrado con id: " + id));
    }

    private void validateUniqueCattleNumber(Long truckTripId, String cattleNumber, Long currentId) {
        boolean exists = cattleRepository.existsByTruckTripIdAndCattleNumberIgnoreCase(truckTripId, cattleNumber);
        if (!exists) {
            return;
        }

        if (currentId != null) {
            Cattle current = getCattle(currentId);
            boolean sameValue = current.getTruckTrip().getId().equals(truckTripId)
                    && current.getCattleNumber().equalsIgnoreCase(cattleNumber);
            if (sameValue) {
                return;
            }
        }

        throw new BadRequestException("Ya existe una res con ese número en el camión/viaje indicado");
    }

    private String normalizeCattleNumber(String cattleNumber) {
        return cattleNumber.trim().toUpperCase();
    }

    private CattleResponse mapToResponse(Cattle entity) {
        CattleResponse response = new CattleResponse();
        response.setId(entity.getId());
        response.setTruckTripId(entity.getTruckTrip().getId());
        response.setCattleNumber(entity.getCattleNumber());
        response.setLiveWeightLbs(entity.getLiveWeightLbs());
        response.setBuyPricePerLb(entity.getBuyPricePerLb());
        response.setEstimatedPurchaseAmount(
                entity.getLiveWeightLbs()
                        .multiply(entity.getBuyPricePerLb())
                        .setScale(2, RoundingMode.HALF_UP)
        );
        response.setCreatedAt(entity.getCreatedAt());
        return response;
    }
}