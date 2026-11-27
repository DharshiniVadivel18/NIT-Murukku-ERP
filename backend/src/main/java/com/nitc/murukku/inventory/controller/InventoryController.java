package com.nitc.murukku.inventory.controller;

import com.nitc.murukku.auth.entity.User;
import com.nitc.murukku.common.pagination.PageResponse;
import com.nitc.murukku.inventory.dto.InventoryTransactionResponse;
import com.nitc.murukku.inventory.dto.StockAdjustmentRequest;
import com.nitc.murukku.inventory.dto.StockBalanceResponse;
import com.nitc.murukku.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory", description = "Append-only stock ledger and real-time balances")
public class InventoryController {
    private final InventoryService inventoryService;

    @GetMapping("/balances")
    @Operation(summary = "Get current stock balances for all items")
    public ResponseEntity<List<StockBalanceResponse>> getBalances() {
        return ResponseEntity.ok(inventoryService.getAllBalances());
    }

    @GetMapping("/balance")
    @Operation(summary = "Get stock balance for a specific item")
    public ResponseEntity<BigDecimal> getBalance(
        @RequestParam String itemType,
        @RequestParam Long itemId
    ) {
        return ResponseEntity.ok(inventoryService.getBalance(itemType, itemId));
    }

    @GetMapping("/ledger")
    @Operation(summary = "Get transaction history / stock ledger for an item")
    public ResponseEntity<PageResponse<InventoryTransactionResponse>> getLedger(
        @RequestParam String itemType,
        @RequestParam Long itemId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
        Pageable pageable
    ) {
        return ResponseEntity.ok(inventoryService.getLedger(itemType, itemId, from, to, pageable));
    }

    @PostMapping("/adjustment")
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN', 'PRODUCTION_SUPERVISOR')")
    @Operation(summary = "Record manual stock adjustment (IN or OUT)")
    public ResponseEntity<StockBalanceResponse> recordAdjustment(
        @Valid @RequestBody StockAdjustmentRequest req,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(inventoryService.recordAdjustment(req, user.getId()));
    }
}
