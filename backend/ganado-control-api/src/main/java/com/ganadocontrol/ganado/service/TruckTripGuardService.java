package com.ganadocontrol.ganado.service;

import com.ganadocontrol.ganado.common.exception.ConflictException;
import com.ganadocontrol.ganado.common.exception.NotFoundException;
import com.ganadocontrol.ganado.domain.trucktrip.TruckTrip;
import com.ganadocontrol.ganado.repository.TruckTripRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TruckTripGuardService {

    private final TruckTripRepository truckTripRepository;

    public TruckTripGuardService(TruckTripRepository truckTripRepository) {
        this.truckTripRepository = truckTripRepository;
    }

    @Transactional(readOnly = true)
    public TruckTrip getTruckTrip(Long truckTripId) {
        return truckTripRepository.findById(truckTripId)
                .orElseThrow(() -> new NotFoundException("TruckTrip no encontrado con id: " + truckTripId));
    }

    @Transactional(readOnly = true)
    public void ensureTruckTripIsOpen(Long truckTripId) {
        TruckTrip truckTrip = getTruckTrip(truckTripId);
        ensureTruckTripIsOpen(truckTrip);
    }

    public void ensureTruckTripIsOpen(TruckTrip truckTrip) {
        if ("CLOSED".equalsIgnoreCase(truckTrip.getStatus())) {
            throw new ConflictException("El camión/viaje está cerrado y no permite modificaciones");
        }
    }
}