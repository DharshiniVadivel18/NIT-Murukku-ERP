package com.nitc.murukku.production.repository;

import com.nitc.murukku.production.entity.ProductionConsumption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductionConsumptionRepository extends JpaRepository<ProductionConsumption, Long> {
    List<ProductionConsumption> findByRunId(Long runId);
    List<ProductionConsumption> findByIsFlaggedTrue();
}
