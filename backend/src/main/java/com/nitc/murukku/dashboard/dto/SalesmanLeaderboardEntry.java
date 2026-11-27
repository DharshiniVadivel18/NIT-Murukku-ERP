package com.nitc.murukku.dashboard.dto;

import java.math.BigDecimal;

public record SalesmanLeaderboardEntry(
    Long salesmanId,
    String salesmanName,
    long orderCount,
    BigDecimal totalSales
) {}
