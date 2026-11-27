package com.nitc.murukku.inventory.service;

import com.nitc.murukku.common.exception.AppException;
import com.nitc.murukku.common.pagination.PageResponse;
import com.nitc.murukku.common.util.BigDecimalUtils;
import com.nitc.murukku.inventory.dto.InventoryTransactionResponse;
import com.nitc.murukku.inventory.dto.StockAdjustmentRequest;
import com.nitc.murukku.inventory.dto.StockBalanceResponse;
import com.nitc.murukku.inventory.entity.InventoryTransaction;
import com.nitc.murukku.inventory.repository.InventoryTransactionRepository;
import com.nitc.murukku.master.entity.Product;
import com.nitc.murukku.master.entity.RawMaterial;
import com.nitc.murukku.master.entity.Unit;
import com.nitc.murukku.master.repository.ProductRepository;
import com.nitc.murukku.master.repository.RawMaterialRepository;
import com.nitc.murukku.master.repository.UnitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {
    private final InventoryTransactionRepository txnRepository;
    private final RawMaterialRepository rawMaterialRepository;
    private final ProductRepository productRepository;
    private final UnitRepository unitRepository;

    @Transactional
    public InventoryTransaction postTransaction(
        String itemType,
        Long itemId,
        Long unitId,
        String txnType,
        BigDecimal quantity,
        String sourceDocType,
        Long sourceDocId,
        LocalDate txnDate,
        String notes,
        Long createdBy
    ) {
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) == 0) {
            throw AppException.badRequest("Transaction quantity cannot be null or zero");
        }

        Unit unit = unitRepository.findById(unitId)
            .orElseThrow(() -> AppException.notFound("Unit not found: " + unitId));

        InventoryTransaction txn = InventoryTransaction.builder()
            .itemType(itemType)
            .itemId(itemId)
            .unit(unit)
            .txnType(txnType)
            .quantity(BigDecimalUtils.qtyScale(quantity))
            .sourceDocType(sourceDocType)
            .sourceDocId(sourceDocId)
            .txnDate(txnDate != null ? txnDate : LocalDate.now())
            .notes(notes)
            .createdBy(createdBy)
            .build();

        return txnRepository.save(txn);
    }

    @Transactional(readOnly = true)
    public BigDecimal getBalance(String itemType, Long itemId) {
        BigDecimal bal = txnRepository.getBalance(itemType, itemId);
        return bal != null ? BigDecimalUtils.qtyScale(bal) : BigDecimal.ZERO.setScale(3);
    }

    @Transactional(readOnly = true)
    public List<StockBalanceResponse> getAllBalances() {
        List<Object[]> rows = txnRepository.getAllBalancesGrouped();
        List<StockBalanceResponse> res = new ArrayList<>();

        for (Object[] r : rows) {
            String itemType = (String) r[0];
            Long itemId = (Long) r[1];
            BigDecimal balance = BigDecimalUtils.qtyScale((BigDecimal) r[3]);
            LocalDate lastDate = (LocalDate) r[4];

            String sku = "";
            String name = "";
            String unitSymbol = "";
            BigDecimal reorderLevel = null;

            if ("FINISHED_GOOD".equalsIgnoreCase(itemType)) {
                var pOpt = productRepository.findById(itemId);
                if (pOpt.isPresent()) {
                    Product p = pOpt.get();
                    sku = p.getSku();
                    name = p.getName();
                    unitSymbol = p.getUnit().getSymbol();
                }
            } else {
                var rmOpt = rawMaterialRepository.findById(itemId);
                if (rmOpt.isPresent()) {
                    RawMaterial rm = rmOpt.get();
                    sku = rm.getSku();
                    name = rm.getName();
                    unitSymbol = rm.getUnit().getSymbol();
                    reorderLevel = rm.getReorderLevel();
                }
            }

            boolean isLow = reorderLevel != null && balance.compareTo(reorderLevel) <= 0;
            res.add(new StockBalanceResponse(itemType, itemId, sku, name, unitSymbol, balance, reorderLevel, isLow, lastDate));
        }
        return res;
    }

    @Transactional
    public StockBalanceResponse recordAdjustment(StockAdjustmentRequest req, Long actorId) {
        String dir = req.direction().toUpperCase();
        String txnType = "OUT".equals(dir) ? "ADJUSTMENT_OUT" : "ADJUSTMENT_IN";
        BigDecimal qty = req.quantity();
        if ("OUT".equals(dir)) {
            qty = qty.negate();
        }

        postTransaction(
            req.itemType(), req.itemId(), req.unitId(), txnType,
            qty, "ADJUSTMENT", null, req.txnDate(), req.notes(), actorId
        );

        BigDecimal newBal = getBalance(req.itemType(), req.itemId());
        return new StockBalanceResponse(req.itemType(), req.itemId(), "", "", "", newBal, null, false, LocalDate.now());
    }

    @Transactional(readOnly = true)
    public PageResponse<InventoryTransactionResponse> getLedger(
        String itemType, Long itemId, LocalDate from, LocalDate to, Pageable pageable
    ) {
        var page = (from != null && to != null)
            ? txnRepository.findByItemTypeAndItemIdAndTxnDateBetweenOrderByTxnDateDescCreatedAtDesc(itemType, itemId, from, to, pageable)
            : txnRepository.findByItemTypeAndItemIdOrderByTxnDateDescCreatedAtDesc(itemType, itemId, pageable);

        return PageResponse.of(page.map(t -> new InventoryTransactionResponse(
            t.getId(), t.getItemType(), t.getItemId(), "", t.getUnit().getSymbol(),
            t.getTxnType(), t.getQuantity(), t.getSourceDocType(), t.getSourceDocId(),
            t.getTxnDate(), t.getNotes(), t.getCreatedAt()
        )));
    }
}
