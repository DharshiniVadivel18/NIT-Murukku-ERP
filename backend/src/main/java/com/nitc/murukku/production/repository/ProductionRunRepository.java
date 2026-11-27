package com.nitc.murukku.production.repository;

import com.nitc.murukku.production.entity.ProductionRun;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface ProductionRunRepository extends JpaRepository<ProductionRun, Long> {
    Page<ProductionRun> findByRunDateBetweenOrderByRunDateDesc(LocalDate from, LocalDate to, Pageable pageable);
}
