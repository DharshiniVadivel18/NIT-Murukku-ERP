package com.nitc.murukku.costing.dto;

import java.time.Instant;

public record CostSettingsResponse(
    Long id,
    String settingKey,
    String settingValue,
    String description,
    Instant updatedAt
) {}
