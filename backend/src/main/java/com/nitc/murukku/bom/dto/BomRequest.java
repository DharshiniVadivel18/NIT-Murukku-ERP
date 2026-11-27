package com.nitc.murukku.bom.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public record BomRequest(
    @NotNull Long productId,
    @Min(1) int batchSize,
    @NotNull @DecimalMin("0.001") BigDecimal expectedOutput,
    @NotNull Long outputUnitId,
    String notes,
    @NotEmpty @Valid List<BomItemRequest> items
) {}
