package com.nitc.murukku.reports.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalesRegisterRow(
    String invoiceNumber,
    LocalDate invoiceDate,
    String customerName,
    String customerGstin,
    String placeOfSupply,
    boolean isInterState,
    BigDecimal taxableAmount,
    BigDecimal cgstAmount,
    BigDecimal sgstAmount,
    BigDecimal igstAmount,
    BigDecimal totalAmount,
    String status
) {}
