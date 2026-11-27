package com.nitc.murukku.sales.controller;

import com.nitc.murukku.auth.entity.User;
import com.nitc.murukku.common.pagination.PageResponse;
import com.nitc.murukku.sales.dto.OrderApprovalRequest;
import com.nitc.murukku.sales.dto.SalesOrderRequest;
import com.nitc.murukku.sales.dto.SalesOrderResponse;
import com.nitc.murukku.sales.service.SalesOrderService;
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
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Sales Orders", description = "Order creation, approval FSM, shortage detection, and backorder workflows")
public class SalesOrderController {
    private final SalesOrderService salesOrderService;

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN', 'SALESMAN')")
    @Operation(summary = "Create a new sales order")
    public ResponseEntity<SalesOrderResponse> create(
        @Valid @RequestBody SalesOrderRequest req,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(salesOrderService.createOrder(req, user));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN', 'SALESMAN')")
    @Operation(summary = "Submit order for approval")
    public ResponseEntity<SalesOrderResponse> submit(
        @PathVariable Long id,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(salesOrderService.submitOrder(id, user));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN')")
    @Operation(summary = "Approve order with stock check (concurrency-safe)")
    public ResponseEntity<SalesOrderResponse> approve(
        @PathVariable Long id,
        @RequestBody(required = false) OrderApprovalRequest req,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(salesOrderService.approveOrder(id, req, user.getId()));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN')")
    @Operation(summary = "Reject order with reason")
    public ResponseEntity<SalesOrderResponse> reject(
        @PathVariable Long id,
        @RequestParam String reason,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(salesOrderService.rejectOrder(id, reason, user.getId()));
    }

    @PostMapping("/{id}/backorder")
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN')")
    @Operation(summary = "Explicit workflow: move shortage order to backorder")
    public ResponseEntity<SalesOrderResponse> backorder(@PathVariable Long id) {
        return ResponseEntity.ok(salesOrderService.convertToBackorder(id));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID")
    public ResponseEntity<SalesOrderResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(salesOrderService.getOrder(id));
    }

    @GetMapping
    @Operation(summary = "List orders (filtered by role)")
    public ResponseEntity<PageResponse<SalesOrderResponse>> list(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
        Pageable pageable,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(salesOrderService.listOrders(user, from, to, pageable));
    }
}
