package com.nitc.murukku.purchase.service;

import com.nitc.murukku.common.exception.AppException;
import com.nitc.murukku.common.pagination.PageResponse;
import com.nitc.murukku.common.util.BigDecimalUtils;
import com.nitc.murukku.inventory.service.InventoryService;
import com.nitc.murukku.master.entity.RawMaterial;
import com.nitc.murukku.master.entity.Supplier;
import com.nitc.murukku.master.entity.Unit;
import com.nitc.murukku.master.repository.RawMaterialRepository;
import com.nitc.murukku.master.repository.SupplierRepository;
import com.nitc.murukku.master.repository.UnitRepository;
import com.nitc.murukku.purchase.dto.*;
import com.nitc.murukku.purchase.entity.Purchase;
import com.nitc.murukku.purchase.entity.PurchaseItem;
import com.nitc.murukku.purchase.repository.PurchaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseService {
    private final PurchaseRepository purchaseRepository;
    private final SupplierRepository supplierRepository;
    private final RawMaterialRepository rawMaterialRepository;
    private final UnitRepository unitRepository;
    private final InventoryService inventoryService;

    @Transactional
    public PurchaseResponse createPurchase(PurchaseRequest req, Long creatorId) {
        Supplier supplier = supplierRepository.findById(req.supplierId())
            .orElseThrow(() -> AppException.notFound("Supplier not found: " + req.supplierId()));

        Purchase purchase = Purchase.builder()
            .supplier(supplier)
            .purchaseDate(req.purchaseDate())
            .referenceNumber(req.referenceNumber())
            .status("DRAFT")
            .totalAmount(BigDecimal.ZERO)
            .createdBy(creatorId)
            .build();

        BigDecimal grandTotal = BigDecimal.ZERO;
        List<PurchaseItem> items = new ArrayList<>();

        for (PurchaseItemRequest itemReq : req.items()) {
            Unit u = unitRepository.findById(itemReq.unitId())
                .orElseThrow(() -> AppException.notFound("Unit not found: " + itemReq.unitId()));

            rawMaterialRepository.findById(itemReq.itemId())
                .orElseThrow(() -> AppException.notFound("Item not found: " + itemReq.itemId()));

            BigDecimal lineAmt = itemReq.quantity().multiply(itemReq.unitRate()).setScale(2, RoundingMode.HALF_UP);
            grandTotal = grandTotal.add(lineAmt);

            items.add(PurchaseItem.builder()
                .purchase(purchase)
                .itemType(itemReq.itemType())
                .itemId(itemReq.itemId())
                .unit(u)
                .quantity(BigDecimalUtils.qtyScale(itemReq.quantity()))
                .unitRate(BigDecimalUtils.rateScale(itemReq.unitRate()))
                .amount(lineAmt)
                .build());
        }

        purchase.setItems(items);
        purchase.setTotalAmount(BigDecimalUtils.moneyScale(grandTotal));

        Purchase saved = purchaseRepository.save(purchase);
        return mapToResponse(saved);
    }

    @Transactional
    public PurchaseResponse receivePurchase(Long purchaseId, Long actorId) {
        Purchase purchase = purchaseRepository.findById(purchaseId)
            .orElseThrow(() -> AppException.notFound("Purchase not found: " + purchaseId));

        if (!"DRAFT".equalsIgnoreCase(purchase.getStatus())) {
            throw AppException.badRequest("Only DRAFT purchases can be received. Current: " + purchase.getStatus());
        }

        purchase.setStatus("RECEIVED");

        // Post stock to append-only inventory ledger for each item
        for (PurchaseItem item : purchase.getItems()) {
            inventoryService.postTransaction(
                item.getItemType(),
                item.getItemId(),
                item.getUnit().getId(),
                "PURCHASE_RECEIPT",
                item.getQuantity(),
                "PURCHASE",
                purchase.getId(),
                purchase.getPurchaseDate(),
                "Goods received from " + purchase.getSupplier().getName(),
                actorId
            );
        }

        return mapToResponse(purchaseRepository.save(purchase));
    }

    @Transactional(readOnly = true)
    public PurchaseResponse getPurchase(Long id) {
        Purchase p = purchaseRepository.findById(id)
            .orElseThrow(() -> AppException.notFound("Purchase not found: " + id));
        return mapToResponse(p);
    }

    @Transactional(readOnly = true)
    public PageResponse<PurchaseResponse> listPurchases(LocalDate from, LocalDate to, Pageable pageable) {
        LocalDate start = from != null ? from : LocalDate.now().minusMonths(3);
        LocalDate end = to != null ? to : LocalDate.now();
        return PageResponse.of(purchaseRepository.findByPurchaseDateBetweenOrderByPurchaseDateDesc(start, end, pageable).map(this::mapToResponse));
    }

    public PurchaseResponse mapToResponse(Purchase p) {
        List<PurchaseItemResponse> itemDtos = p.getItems().stream().map(it -> {
            String name = rawMaterialRepository.findById(it.getItemId())
                .map(RawMaterial::getName).orElse("Unknown Item");
            return new PurchaseItemResponse(
                it.getId(), it.getItemType(), it.getItemId(), name,
                it.getUnit().getSymbol(), it.getQuantity(), it.getUnitRate(), it.getAmount()
            );
        }).toList();

        return new PurchaseResponse(
            p.getId(), p.getSupplier().getId(), p.getSupplier().getName(),
            p.getPurchaseDate(), p.getReferenceNumber(), p.getStatus(),
            p.getTotalAmount(), itemDtos, p.getCreatedAt()
        );
    }
}
