package com.ganadocontrol.ganado.repository;

import com.ganadocontrol.ganado.domain.butchering.CattleCommercialUnit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CattleCommercialUnitRepository extends JpaRepository<CattleCommercialUnit, Long> {

    List<CattleCommercialUnit> findByCattleId(Long cattleId);

    List<CattleCommercialUnit> findByCattleTruckTripId(Long truckTripId);

    Optional<CattleCommercialUnit> findByCattleIdAndUnitCodeIgnoreCase(Long cattleId, String unitCode);

    boolean existsByCattleIdAndUnitCodeIgnoreCase(Long cattleId, String unitCode);
}
