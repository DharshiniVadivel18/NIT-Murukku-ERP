package com.nitc.murukku.purchase.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record PurchaseItemRequest(
    @NotBlank String itemType,
    @NotNull Long itemId,
    @NotNull Long unitId,
    @NotNull @DecimalMin("0.001") BigDecimal quantity,
    @NotNull @DecimalMin("0.00") BigDecimal unitRate
) {}
