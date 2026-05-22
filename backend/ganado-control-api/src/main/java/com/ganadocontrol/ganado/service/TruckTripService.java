package com.ganadocontrol.ganado.service;

import com.ganadocontrol.ganado.api.dto.TruckTripCreateRequest;
import com.ganadocontrol.ganado.api.dto.TruckTripResponse;
import com.ganadocontrol.ganado.api.dto.TruckTripUpdateRequest;
import com.ganadocontrol.ganado.common.exception.ConflictException;
import com.ganadocontrol.ganado.common.exception.NotFoundException;
import com.ganadocontrol.ganado.domain.trucktrip.TruckTrip;
import com.ganadocontrol.ganado.repository.TruckTripRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TruckTripService {

    private final TruckTripRepository repository;
    private final TruckTripCloseValidationService closeValidationService;

    public TruckTripService(TruckTripRepository repository,
                            TruckTripCloseValidationService closeValidationService) {
        this.repository = repository;
        this.closeValidationService = closeValidationService;
    }

    @Transactional
    public TruckTripResponse create(TruckTripCreateRequest request) {
        TruckTrip entity = new TruckTrip();
        entity.setTripDate(request.getTripDate());
        entity.setZone(request.getZone());
        entity.setFreightCost(request.getFreightCost());
        entity.setSlaughterCost(request.getSlaughterCost());
        entity.setNotes(request.getNotes());
        entity.setStatus(request.getStatus());
        entity.setMenudoPricePerCattle(request.getMenudoPricePerCattle());

        TruckTrip saved = repository.save(entity);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TruckTripResponse> findAll() {
        return repository.findAll().stream().map(this::mapToResponse).toList();
    }

    @Transactional(readOnly = true)
    public TruckTripResponse findById(Long id) {
        return mapToResponse(getEntity(id));
    }

    @Transactional
    public TruckTripResponse update(Long id, TruckTripUpdateRequest request) {
        TruckTrip entity = getEntity(id);

        if ("CLOSED".equalsIgnoreCase(entity.getStatus())) {
            throw new ConflictException("El camión/viaje está cerrado y no permite modificaciones");
        }

        entity.setTripDate(request.getTripDate());
        entity.setZone(request.getZone());
        entity.setFreightCost(request.getFreightCost());
        entity.setSlaughterCost(request.getSlaughterCost());
        entity.setNotes(request.getNotes());
        entity.setStatus(request.getStatus());
        entity.setMenudoPricePerCattle(request.getMenudoPricePerCattle());

        TruckTrip saved = repository.save(entity);
        return mapToResponse(saved);
    }

    @Transactional
    public TruckTripResponse close(Long id) {
        closeValidationService.validateCanClose(id);

        TruckTrip entity = getEntity(id);
        entity.setStatus("CLOSED");

        TruckTrip saved = repository.save(entity);
        return mapToResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        TruckTrip entity = getEntity(id);

        if ("CLOSED".equalsIgnoreCase(entity.getStatus())) {
            throw new ConflictException("El camión/viaje está cerrado y no permite eliminación");
        }

        repository.delete(entity);
    }

    private TruckTrip getEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("TruckTrip no encontrado con id: " + id));
    }

    private TruckTripResponse mapToResponse(TruckTrip entity) {
        TruckTripResponse response = new TruckTripResponse();
        response.setId(entity.getId());
        response.setTripDate(entity.getTripDate());
        response.setZone(entity.getZone());
        response.setFreightCost(entity.getFreightCost());
        response.setSlaughterCost(entity.getSlaughterCost());
        response.setNotes(entity.getNotes());
        response.setStatus(entity.getStatus());
        response.setMenudoPricePerCattle(entity.getMenudoPricePerCattle());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }
}