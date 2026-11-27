package com.nitc.murukku.costing.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CostCalculationRequest(
    @NotNull Long runId,
    BigDecimal labourCost,
    BigDecimal energyCost
) {}
