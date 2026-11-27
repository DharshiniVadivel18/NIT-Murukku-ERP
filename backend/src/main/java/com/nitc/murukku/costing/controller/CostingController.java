package com.nitc.murukku.costing.controller;

import com.nitc.murukku.auth.entity.User;
import com.nitc.murukku.costing.dto.CostCalculationRequest;
import com.nitc.murukku.costing.dto.CostSettingsResponse;
import com.nitc.murukku.costing.dto.ProductionCostResponse;
import com.nitc.murukku.costing.service.CostSettingsService;
import com.nitc.murukku.costing.service.CostingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/costing")
@RequiredArgsConstructor
@Tag(name = "Costing & Settings", description = "Production batch costing, packet profitability, and admin cost settings")
public class CostingController {
    private final CostingService costingService;
    private final CostSettingsService costSettingsService;

    @PostMapping("/calculate")
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN', 'ACCOUNTANT')")
    @Operation(summary = "Calculate or update production run cost with labour & power overheads")
    public ResponseEntity<ProductionCostResponse> calculate(@Valid @RequestBody CostCalculationRequest req) {
        return ResponseEntity.ok(costingService.calculateRunCost(req));
    }

    @GetMapping("/run/{runId}")
    @Operation(summary = "Get costing breakdown for production run")
    public ResponseEntity<ProductionCostResponse> getRunCost(@PathVariable Long runId) {
        return ResponseEntity.ok(costingService.getRunCost(runId));
    }

    @GetMapping("/settings")
    @Operation(summary = "List all configurable cost settings")
    public ResponseEntity<List<CostSettingsResponse>> getSettings() {
        var list = costSettingsService.listAll().stream()
            .map(s -> new CostSettingsResponse(s.getId(), s.getSettingKey(), s.getSettingValue(), s.getDescription(), s.getUpdatedAt()))
            .toList();
        return ResponseEntity.ok(list);
    }

    @PutMapping("/settings/{key}")
    @PreAuthorize("hasRole('OWNER')")
    @Operation(summary = "Update cost setting value")
    public ResponseEntity<Void> updateSetting(
        @PathVariable String key,
        @RequestParam String value,
        @RequestParam(required = false) String desc,
        @AuthenticationPrincipal User user
    ) {
        costSettingsService.setSetting(key, value, desc, user.getId());
        return ResponseEntity.ok().build();
    }
}
