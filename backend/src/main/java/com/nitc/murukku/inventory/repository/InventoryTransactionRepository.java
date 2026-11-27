package com.nitc.murukku.inventory.repository;

import com.nitc.murukku.inventory.entity.InventoryTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {

    @Query("SELECT COALESCE(SUM(t.quantity), 0) FROM InventoryTransaction t WHERE t.itemType = :itemType AND t.itemId = :itemId")
    BigDecimal getBalance(@Param("itemType") String itemType, @Param("itemId") Long itemId);

    @Query("""
        SELECT t.itemType, t.itemId, t.unit.id, SUM(t.quantity), MAX(t.txnDate)
        FROM InventoryTransaction t
        GROUP BY t.itemType, t.itemId, t.unit.id
    """)
    List<Object[]> getAllBalancesGrouped();

    Page<InventoryTransaction> findByItemTypeAndItemIdAndTxnDateBetweenOrderByTxnDateDescCreatedAtDesc(
        String itemType, Long itemId, LocalDate from, LocalDate to, Pageable pageable
    );

    Page<InventoryTransaction> findByItemTypeAndItemIdOrderByTxnDateDescCreatedAtDesc(
        String itemType, Long itemId, Pageable pageable
    );
}
