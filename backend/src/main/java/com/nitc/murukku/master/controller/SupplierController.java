package com.nitc.murukku.master.controller;

import com.nitc.murukku.common.pagination.PageResponse;
import com.nitc.murukku.master.dto.SupplierRequest;
import com.nitc.murukku.master.dto.SupplierResponse;
import com.nitc.murukku.master.service.SupplierService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/suppliers")
@RequiredArgsConstructor
@Tag(name = "Suppliers", description = "Raw material and packaging suppliers")
public class SupplierController {
    private final SupplierService supplierService;

    @GetMapping
    @Operation(summary = "List active suppliers")
    public ResponseEntity<PageResponse<SupplierResponse>> list(Pageable pageable) {
        return ResponseEntity.ok(supplierService.listSuppliers(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get supplier by ID")
    public ResponseEntity<SupplierResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(supplierService.getSupplier(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN')")
    @Operation(summary = "Create supplier")
    public ResponseEntity<SupplierResponse> create(@Valid @RequestBody SupplierRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(supplierService.createSupplier(req));
    }
}
