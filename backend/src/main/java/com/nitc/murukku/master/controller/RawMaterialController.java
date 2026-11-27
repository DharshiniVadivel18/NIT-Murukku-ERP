package com.nitc.murukku.master.controller;

import com.nitc.murukku.common.pagination.PageResponse;
import com.nitc.murukku.master.dto.RawMaterialRequest;
import com.nitc.murukku.master.dto.RawMaterialResponse;
import com.nitc.murukku.master.service.RawMaterialService;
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
@RequestMapping("/api/v1/raw-materials")
@RequiredArgsConstructor
@Tag(name = "Raw Materials", description = "Raw materials and packaging inventory master")
public class RawMaterialController {
    private final RawMaterialService rawMaterialService;

    @GetMapping
    @Operation(summary = "List raw materials & packaging")
    public ResponseEntity<PageResponse<RawMaterialResponse>> list(
        @RequestParam(required = false) String type,
        Pageable pageable
    ) {
        return ResponseEntity.ok(rawMaterialService.listRawMaterials(type, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get material by ID")
    public ResponseEntity<RawMaterialResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(rawMaterialService.getRawMaterial(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN')")
    @Operation(summary = "Create material or packaging")
    public ResponseEntity<RawMaterialResponse> create(@Valid @RequestBody RawMaterialRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rawMaterialService.createRawMaterial(req));
    }
}
