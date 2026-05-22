package com.ganadocontrol.ganado.repository;

import com.ganadocontrol.ganado.domain.butchering.CattleButchering;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CattleButcheringRepository extends JpaRepository<CattleButchering, Long> {

    Optional<CattleButchering> findByCattleId(Long cattleId);

    boolean existsByCattleId(Long cattleId);

    List<CattleButchering> findByCattleTruckTripId(Long truckTripId);
}