package com.ganadocontrol.ganado.api.controller;

import com.ganadocontrol.ganado.api.dto.TruckTripCreateRequest;
import com.ganadocontrol.ganado.api.dto.TruckTripResponse;
import com.ganadocontrol.ganado.api.dto.TruckTripUpdateRequest;
import com.ganadocontrol.ganado.service.TruckTripService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trucktrips")
public class TruckTripController {

    private final TruckTripService service;

    public TruckTripController(TruckTripService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TruckTripResponse create(@Valid @RequestBody TruckTripCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<TruckTripResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public TruckTripResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public TruckTripResponse update(@PathVariable Long id,
                                    @Valid @RequestBody TruckTripUpdateRequest request) {
        return service.update(id, request);
    }

    @PostMapping("/{id}/close")
    public TruckTripResponse close(@PathVariable Long id) {
        return service.close(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}