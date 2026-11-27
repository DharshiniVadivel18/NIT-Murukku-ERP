package com.nitc.murukku.reports.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record VarianceReportRow(
    Long runId,
    LocalDate runDate,
    String productName,
    String materialName,
    String unitSymbol,
    BigDecimal standardQty,
    BigDecimal actualQty,
    BigDecimal varianceQty,
    BigDecimal variancePct,
    boolean isFlagged
) {}
