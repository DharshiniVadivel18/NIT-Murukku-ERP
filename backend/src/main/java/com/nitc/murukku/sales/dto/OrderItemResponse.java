package com.nitc.murukku.sales.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
    Long id,
    Long productId,
    String productSku,
    String productName,
    BigDecimal orderedQty,
    BigDecimal approvedQty,
    BigDecimal unitPrice,
    String unitSymbol,
    BigDecimal lineTotal,
    String shortageStatus,
    BigDecimal availableStock
) {}
