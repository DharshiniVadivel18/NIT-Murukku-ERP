package com.nitc.murukku.reports.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StockLedgerRow(
    LocalDate txnDate,
    String txnType,
    String sourceDocType,
    Long sourceDocId,
    BigDecimal quantityIn,
    BigDecimal quantityOut,
    BigDecimal runningBalance,
    String notes
) {}
