package com.ganadocontrol.ganado.repository;

import com.ganadocontrol.ganado.domain.processing.CattleProcessing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CattleProcessingRepository extends JpaRepository<CattleProcessing, Long> {

    Optional<CattleProcessing> findByCattleId(Long cattleId);

    boolean existsByCattleId(Long cattleId);

    List<CattleProcessing> findByCattleTruckTripId(Long truckTripId);
}