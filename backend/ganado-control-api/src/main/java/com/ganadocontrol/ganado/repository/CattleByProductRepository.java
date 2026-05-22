package com.ganadocontrol.ganado.repository;

import com.ganadocontrol.ganado.domain.byproduct.CattleByProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CattleByProductRepository extends JpaRepository<CattleByProduct, Long> {

    List<CattleByProduct> findByCattleId(Long cattleId);

    List<CattleByProduct> findByCattleTruckTripId(Long truckTripId);
}