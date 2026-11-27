package com.nitc.murukku.dashboard.dto;

import java.math.BigDecimal;

public record ProductProfitabilityPoint(
    String productSku,
    String productName,
    BigDecimal unitsSold,
    BigDecimal revenue,
    BigDecimal profitMarginPct
) {}
