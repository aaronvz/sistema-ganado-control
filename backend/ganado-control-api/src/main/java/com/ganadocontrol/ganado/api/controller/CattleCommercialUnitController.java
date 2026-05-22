package com.ganadocontrol.ganado.api.controller;

import com.ganadocontrol.ganado.api.dto.CommercialUnitCreateRequest;
import com.ganadocontrol.ganado.api.dto.CommercialUnitResponse;
import com.ganadocontrol.ganado.api.dto.CommercialUnitUpdateRequest;
import com.ganadocontrol.ganado.service.CattleCommercialUnitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/commercial-units")
public class CattleCommercialUnitController {

    private final CattleCommercialUnitService service;

    public CattleCommercialUnitController(CattleCommercialUnitService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommercialUnitResponse create(@Valid @RequestBody CommercialUnitCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<CommercialUnitResponse> findAll(
            @RequestParam(required = false) Long truckTripId,
            @RequestParam(required = false) Long cattleId) {
        return service.findAll(truckTripId, cattleId);
    }

    @GetMapping("/{id}")
    public CommercialUnitResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/by-cattle/{cattleId}")
    public List<CommercialUnitResponse> findByCattleId(@PathVariable Long cattleId) {
        return service.findByCattleId(cattleId);
    }

    @PutMapping("/{id}")
    public CommercialUnitResponse update(@PathVariable Long id,
                                         @Valid @RequestBody CommercialUnitUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
