package com.ganadocontrol.ganado.api.controller;

import com.ganadocontrol.ganado.api.dto.CattleButcheringCreateRequest;
import com.ganadocontrol.ganado.api.dto.CattleButcheringResponse;
import com.ganadocontrol.ganado.api.dto.CattleButcheringUpdateRequest;
import com.ganadocontrol.ganado.service.CattleButcheringService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// TODO Phase 1.1:
// Legacy endpoint retained temporarily for backward compatibility.
// Functional flow moved to cattle_commercial_unit.
@RestController
@RequestMapping("/api/butchering")
public class CattleButcheringController {

    private final CattleButcheringService service;

    public CattleButcheringController(CattleButcheringService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CattleButcheringResponse create(@Valid @RequestBody CattleButcheringCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<CattleButcheringResponse> findAll(@RequestParam(required = false) Long truckTripId) {
        return service.findAll(truckTripId);
    }

    @GetMapping("/{id}")
    public CattleButcheringResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/by-cattle/{cattleId}")
    public CattleButcheringResponse findByCattleId(@PathVariable Long cattleId) {
        return service.findByCattleId(cattleId);
    }

    @PutMapping("/{id}")
    public CattleButcheringResponse update(@PathVariable Long id,
                                           @Valid @RequestBody CattleButcheringUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}