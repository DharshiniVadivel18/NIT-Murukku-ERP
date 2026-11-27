package com.nitc.murukku.production.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

public record ProductionCompleteRequest(
    @NotNull @DecimalMin("0.000") BigDecimal goodOutput,
    @DecimalMin("0.000") BigDecimal damagedOutput,
    BigDecimal labourCost,
    BigDecimal energyCost,
    @NotEmpty @Valid List<ConsumptionEntry> actualConsumption
) {}
