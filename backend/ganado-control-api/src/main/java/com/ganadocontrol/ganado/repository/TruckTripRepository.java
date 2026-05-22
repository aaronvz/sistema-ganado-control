package com.ganadocontrol.ganado.repository;

import com.ganadocontrol.ganado.domain.trucktrip.TruckTrip;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TruckTripRepository extends JpaRepository<TruckTrip, Long> {
}