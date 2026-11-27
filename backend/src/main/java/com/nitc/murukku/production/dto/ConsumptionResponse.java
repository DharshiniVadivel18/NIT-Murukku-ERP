package com.nitc.murukku.production.dto;

import java.math.BigDecimal;

public record ConsumptionResponse(
    Long id,
    String itemType,
    Long itemId,
    String itemName,
    String unitSymbol,
    BigDecimal standardQty,
    BigDecimal actualQty,
    BigDecimal varianceQty,
    BigDecimal variancePct,
    boolean isFlagged
) {}
