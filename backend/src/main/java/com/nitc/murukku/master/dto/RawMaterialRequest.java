package com.nitc.murukku.master.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record RawMaterialRequest(
    @NotBlank String name,
    @NotBlank String sku,
    @NotNull Long unitId,
    @NotBlank String materialType, // RAW or PACKAGING
    BigDecimal reorderLevel,
    @NotNull @DecimalMin("0.00") BigDecimal standardCost
) {}
