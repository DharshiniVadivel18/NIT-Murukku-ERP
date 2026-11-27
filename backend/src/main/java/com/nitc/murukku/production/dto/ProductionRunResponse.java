package com.nitc.murukku.production.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record ProductionRunResponse(
    Long id,
    Long bomId,
    Long productId,
    String productName,
    int bomVersion,
    LocalDate runDate,
    int plannedBatches,
    BigDecimal plannedOutput,
    BigDecimal goodOutput,
    BigDecimal damagedOutput,
    BigDecimal yieldPct,
    boolean isYieldFlagged,
    String status,
    List<ConsumptionResponse> consumption,
    Instant createdAt
) {}
