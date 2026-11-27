package com.nitc.murukku.costing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProductionCostResponse(
    Long id,
    Long runId,
    String productName,
    LocalDate runDate,
    BigDecimal rawMaterialCost,
    BigDecimal packagingCost,
    BigDecimal labourCost,
    BigDecimal energyCost,
    BigDecimal totalCost,
    BigDecimal goodOutput,
    BigDecimal costPerGoodPacket,
    BigDecimal sellingPricePerPacket,
    BigDecimal profitPerPacket,
    BigDecimal marginPct
) {}
