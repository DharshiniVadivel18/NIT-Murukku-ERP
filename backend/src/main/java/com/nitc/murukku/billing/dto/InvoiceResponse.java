package com.nitc.murukku.billing.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record InvoiceResponse(
    Long id,
    Long orderId,
    Long customerId,
    String customerName,
    String customerGstin,
    String customerAddress,
    String invoiceNumber,
    LocalDate invoiceDate,
    String placeOfSupply,
    boolean isInterState,
    BigDecimal taxableAmount,
    BigDecimal cgstAmount,
    BigDecimal sgstAmount,
    BigDecimal igstAmount,
    BigDecimal totalAmount,
    String amountInWords,
    String status,
    List<InvoiceItemResponse> items,
    Instant createdAt
) {}
