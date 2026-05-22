package com.ganadocontrol.ganado.api.controller;

import com.ganadocontrol.ganado.api.dto.CattleProcessingCreateRequest;
import com.ganadocontrol.ganado.api.dto.CattleProcessingResponse;
import com.ganadocontrol.ganado.api.dto.CattleProcessingUpdateRequest;
import com.ganadocontrol.ganado.service.CattleProcessingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/processing")
public class CattleProcessingController {

    private final CattleProcessingService service;

    public CattleProcessingController(CattleProcessingService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CattleProcessingResponse create(@Valid @RequestBody CattleProcessingCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<CattleProcessingResponse> findAll(@RequestParam(required = false) Long truckTripId) {
        return service.findAll(truckTripId);
    }

    @GetMapping("/{id}")
    public CattleProcessingResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/by-cattle/{cattleId}")
    public CattleProcessingResponse findByCattleId(@PathVariable Long cattleId) {
        return service.findByCattleId(cattleId);
    }

    @PutMapping("/{id}")
    public CattleProcessingResponse update(@PathVariable Long id,
                                           @Valid @RequestBody CattleProcessingUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}