package com.nitc.murukku.bom.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record BomItemRequest(
    @NotBlank String itemType,
    @NotNull Long itemId,
    @NotNull Long unitId,
    @NotNull @DecimalMin("0.001") BigDecimal standardQty
) {}
