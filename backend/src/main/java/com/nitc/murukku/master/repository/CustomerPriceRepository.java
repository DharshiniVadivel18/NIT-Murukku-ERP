package com.nitc.murukku.master.repository;

import com.nitc.murukku.master.entity.CustomerPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface CustomerPriceRepository extends JpaRepository<CustomerPrice, Long> {
    @Query("""
        SELECT cp FROM CustomerPrice cp
        WHERE cp.customer.id = :customerId
          AND cp.product.id = :productId
          AND cp.effectiveFrom <= :date
          AND (cp.effectiveTo IS NULL OR cp.effectiveTo >= :date)
        ORDER BY cp.effectiveFrom DESC
    """)
    Optional<CustomerPrice> findCurrentSpecialPrice(
        @Param("customerId") Long customerId,
        @Param("productId") Long productId,
        @Param("date") LocalDate date
    );
}
