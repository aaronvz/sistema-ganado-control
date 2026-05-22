package com.ganadocontrol.ganado.repository;

import com.ganadocontrol.ganado.domain.cattle.Cattle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CattleRepository extends JpaRepository<Cattle, Long> {

    List<Cattle> findByTruckTripId(Long truckTripId);

    Optional<Cattle> findByIdAndTruckTripId(Long id, Long truckTripId);

    boolean existsByTruckTripIdAndCattleNumberIgnoreCase(Long truckTripId, String cattleNumber);
}