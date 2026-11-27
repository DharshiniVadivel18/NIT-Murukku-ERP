package com.nitc.murukku.billing.dto;

import java.math.BigDecimal;

public record InvoiceItemResponse(
    Long id,
    String productSku,
    String productName,
    String hsnCode,
    BigDecimal quantity,
    String unitSymbol,
    BigDecimal unitPrice,
    BigDecimal taxableAmount,
    BigDecimal gstRate,
    BigDecimal cgstAmount,
    BigDecimal sgstAmount,
    BigDecimal igstAmount,
    BigDecimal lineTotal
) {}
