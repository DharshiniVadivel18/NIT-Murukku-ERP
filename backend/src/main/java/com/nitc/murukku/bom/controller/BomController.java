package com.nitc.murukku.bom.controller;

import com.nitc.murukku.auth.entity.User;
import com.nitc.murukku.bom.dto.BomRequest;
import com.nitc.murukku.bom.dto.BomResponse;
import com.nitc.murukku.bom.service.BomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/boms")
@RequiredArgsConstructor
@Tag(name = "Bill of Materials (BOM)", description = "Versioned product recipes and batch formulations")
public class BomController {
    private final BomService bomService;

    @GetMapping("/current")
    @Operation(summary = "Get current active BOM for product")
    public ResponseEntity<BomResponse> getCurrentBom(@RequestParam Long productId) {
        return ResponseEntity.ok(bomService.getCurrentBom(productId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get BOM by ID")
    public ResponseEntity<BomResponse> getBom(@PathVariable Long id) {
        return ResponseEntity.ok(bomService.getBom(id));
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "List all BOM versions for product")
    public ResponseEntity<List<BomResponse>> listVersions(@PathVariable Long productId) {
        return ResponseEntity.ok(bomService.listVersions(productId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN', 'PRODUCTION_SUPERVISOR')")
    @Operation(summary = "Create a new BOM version for product")
    public ResponseEntity<BomResponse> createBom(@Valid @RequestBody BomRequest req,
                                                @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bomService.createBom(req, user.getId()));
    }
}
