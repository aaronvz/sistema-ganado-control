package com.ganadocontrol.ganado.api.controller;

import com.ganadocontrol.ganado.api.dto.CattleByProductCreateRequest;
import com.ganadocontrol.ganado.api.dto.CattleByProductResponse;
import com.ganadocontrol.ganado.api.dto.CattleByProductUpdateRequest;
import com.ganadocontrol.ganado.service.CattleByProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// TODO Phase 1.1:
// Legacy endpoint retained temporarily for backward compatibility.
// Functional flow moved to cattle_commercial_unit.
@RestController
@RequestMapping("/api/byproducts")
public class CattleByProductController {

    private final CattleByProductService service;

    public CattleByProductController(CattleByProductService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CattleByProductResponse create(@Valid @RequestBody CattleByProductCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<CattleByProductResponse> findAll(@RequestParam(required = false) Long truckTripId,
                                                 @RequestParam(required = false) Long cattleId) {
        return service.findAll(truckTripId, cattleId);
    }

    @GetMapping("/{id}")
    public CattleByProductResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public CattleByProductResponse update(@PathVariable Long id,
                                          @Valid @RequestBody CattleByProductUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}