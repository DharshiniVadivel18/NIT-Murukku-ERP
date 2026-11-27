package com.nitc.murukku.costing.repository;

import com.nitc.murukku.costing.entity.ProductionCost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductionCostRepository extends JpaRepository<ProductionCost, Long> {
    Optional<ProductionCost> findByRunId(Long runId);
}
