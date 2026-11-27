package com.nitc.murukku.bom.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record BomResponse(
    Long id,
    Long productId,
    String productSku,
    String productName,
    int versionNumber,
    int batchSize,
    BigDecimal expectedOutput,
    String outputUnitSymbol,
    boolean isCurrent,
    String notes,
    List<BomItemResponse> items,
    Instant createdAt
) {}
