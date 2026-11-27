package com.nitc.murukku.purchase.dto;

import java.math.BigDecimal;

public record PurchaseItemResponse(
    Long id,
    String itemType,
    Long itemId,
    String itemName,
    String unitSymbol,
    BigDecimal quantity,
    BigDecimal unitRate,
    BigDecimal amount
) {}
