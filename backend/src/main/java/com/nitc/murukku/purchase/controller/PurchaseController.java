package com.nitc.murukku.purchase.controller;

import com.nitc.murukku.auth.entity.User;
import com.nitc.murukku.common.pagination.PageResponse;
import com.nitc.murukku.purchase.dto.PurchaseRequest;
import com.nitc.murukku.purchase.dto.PurchaseResponse;
import com.nitc.murukku.purchase.service.PurchaseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/purchases")
@RequiredArgsConstructor
@Tag(name = "Purchases", description = "Raw material and packaging procurement and receipts")
public class PurchaseController {
    private final PurchaseService purchaseService;

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN', 'PRODUCTION_SUPERVISOR')")
    @Operation(summary = "Create purchase order")
    public ResponseEntity<PurchaseResponse> create(
        @Valid @RequestBody PurchaseRequest req,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(purchaseService.createPurchase(req, user.getId()));
    }

    @PostMapping("/{id}/receive")
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN', 'PRODUCTION_SUPERVISOR')")
    @Operation(summary = "Receive goods and post auto-receipt to inventory ledger")
    public ResponseEntity<PurchaseResponse> receive(
        @PathVariable Long id,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(purchaseService.receivePurchase(id, user.getId()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get purchase by ID")
    public ResponseEntity<PurchaseResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(purchaseService.getPurchase(id));
    }

    @GetMapping
    @Operation(summary = "List purchases with date range")
    public ResponseEntity<PageResponse<PurchaseResponse>> list(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
        Pageable pageable
    ) {
        return ResponseEntity.ok(purchaseService.listPurchases(from, to, pageable));
    }
}
