package com.ganadocontrol.ganado.api.controller;

import com.ganadocontrol.ganado.api.dto.CattleCreateRequest;
import com.ganadocontrol.ganado.api.dto.CattleResponse;
import com.ganadocontrol.ganado.api.dto.CattleUpdateRequest;
import com.ganadocontrol.ganado.service.CattleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cattle")
public class CattleController {

    private final CattleService service;

    public CattleController(CattleService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CattleResponse create(@Valid @RequestBody CattleCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<CattleResponse> findAll(@RequestParam(required = false) Long truckTripId) {
        if (truckTripId != null) {
            return service.findByTruckTripId(truckTripId);
        }
        return service.findAll();
    }

    @GetMapping("/{id}")
    public CattleResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public CattleResponse update(@PathVariable Long id,
                                 @Valid @RequestBody CattleUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}