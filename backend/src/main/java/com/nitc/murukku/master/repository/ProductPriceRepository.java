package com.nitc.murukku.master.repository;

import com.nitc.murukku.master.entity.ProductPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface ProductPriceRepository extends JpaRepository<ProductPrice, Long> {
    @Query("""
        SELECT pp FROM ProductPrice pp
        WHERE pp.product.id = :productId
          AND pp.effectiveFrom <= :date
          AND (pp.effectiveTo IS NULL OR pp.effectiveTo >= :date)
        ORDER BY pp.effectiveFrom DESC
    """)
    Optional<ProductPrice> findCurrentPrice(@Param("productId") Long productId, @Param("date") LocalDate date);
}
