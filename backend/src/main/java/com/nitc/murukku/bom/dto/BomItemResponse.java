package com.nitc.murukku.bom.dto;

import java.math.BigDecimal;

public record BomItemResponse(
    Long id,
    String itemType,
    Long itemId,
    String itemName,
    String unitSymbol,
    BigDecimal standardQty
) {}
