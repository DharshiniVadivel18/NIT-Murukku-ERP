package com.nitc.murukku.production.controller;

import com.nitc.murukku.auth.entity.User;
import com.nitc.murukku.common.pagination.PageResponse;
import com.nitc.murukku.production.dto.ProductionCompleteRequest;
import com.nitc.murukku.production.dto.ProductionRunRequest;
import com.nitc.murukku.production.dto.ProductionRunResponse;
import com.nitc.murukku.production.service.ProductionService;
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
@RequestMapping("/api/v1/production")
@RequiredArgsConstructor
@Tag(name = "Production Runs", description = "Batch manufacturing, actual consumption and variance analysis")
public class ProductionRunController {
    private final ProductionService productionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN', 'PRODUCTION_SUPERVISOR')")
    @Operation(summary = "Start a new production run")
    public ResponseEntity<ProductionRunResponse> startRun(
        @Valid @RequestBody ProductionRunRequest req,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productionService.startRun(req, user.getId()));
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN', 'PRODUCTION_SUPERVISOR')")
    @Operation(summary = "Complete production run with actual consumption and auto-post stock")
    public ResponseEntity<ProductionRunResponse> completeRun(
        @PathVariable Long id,
        @Valid @RequestBody ProductionCompleteRequest req,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(productionService.completeRun(id, req, user.getId()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get production run by ID")
    public ResponseEntity<ProductionRunResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(productionService.getRun(id));
    }

    @GetMapping
    @Operation(summary = "List production runs with date range")
    public ResponseEntity<PageResponse<ProductionRunResponse>> list(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
        Pageable pageable
    ) {
        return ResponseEntity.ok(productionService.listRuns(from, to, pageable));
    }
}
