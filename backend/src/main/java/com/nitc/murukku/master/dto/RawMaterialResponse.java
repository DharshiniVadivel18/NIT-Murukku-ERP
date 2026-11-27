package com.nitc.murukku.master.dto;

import java.math.BigDecimal;

public record RawMaterialResponse(
    Long id,
    String name,
    String sku,
    Long unitId,
    String unitSymbol,
    String materialType,
    BigDecimal reorderLevel,
    BigDecimal standardCost,
    boolean active
) {}
