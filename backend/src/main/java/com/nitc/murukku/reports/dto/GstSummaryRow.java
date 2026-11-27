package com.nitc.murukku.reports.dto;

import java.math.BigDecimal;

public record GstSummaryRow(
    String hsnCode,
    String description,
    BigDecimal taxableAmount,
    BigDecimal gstRate,
    BigDecimal cgstAmount,
    BigDecimal sgstAmount,
    BigDecimal igstAmount,
    BigDecimal totalTaxAmount
) {}
