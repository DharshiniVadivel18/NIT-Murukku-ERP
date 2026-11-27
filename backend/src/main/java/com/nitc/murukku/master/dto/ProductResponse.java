package com.nitc.murukku.master.dto;

import java.math.BigDecimal;

public record ProductResponse(
    Long id,
    String sku,
    String name,
    Long categoryId,
    String categoryName,
    Long unitId,
    String unitSymbol,
    String hsnCode,
    BigDecimal gstRate,
    BigDecimal standardSellingPrice,
    boolean active
) {}
