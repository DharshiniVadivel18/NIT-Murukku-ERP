package com.nitc.murukku.inventory.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record StockAdjustmentRequest(
    @NotBlank String itemType,
    @NotNull Long itemId,
    @NotNull Long unitId,
    @NotBlank String direction, // IN or OUT
    @NotNull @DecimalMin("0.001") BigDecimal quantity,
    LocalDate txnDate,
    @NotBlank String notes
) {}
