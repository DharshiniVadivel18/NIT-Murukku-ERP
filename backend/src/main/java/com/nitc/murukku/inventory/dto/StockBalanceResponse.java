package com.nitc.murukku.inventory.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StockBalanceResponse(
    String itemType,
    Long itemId,
    String sku,
    String name,
    String unitSymbol,
    BigDecimal balance,
    BigDecimal reorderLevel,
    boolean isLowStock,
    LocalDate lastMovementDate
) {}
