package com.nitc.murukku.purchase.repository;

import com.nitc.murukku.purchase.entity.Purchase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, Long> {
    Page<Purchase> findByPurchaseDateBetweenOrderByPurchaseDateDesc(LocalDate from, LocalDate to, Pageable pageable);
}
