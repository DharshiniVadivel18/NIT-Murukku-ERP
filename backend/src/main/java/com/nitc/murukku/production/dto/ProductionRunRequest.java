package com.nitc.murukku.production.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record ProductionRunRequest(
    @NotNull Long bomId,
    @NotNull LocalDate runDate,
    @Min(1) int plannedBatches
) {}
