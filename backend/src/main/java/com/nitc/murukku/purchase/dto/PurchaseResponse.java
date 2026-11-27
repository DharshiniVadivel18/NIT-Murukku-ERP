package com.nitc.murukku.purchase.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record PurchaseResponse(
    Long id,
    Long supplierId,
    String supplierName,
    LocalDate purchaseDate,
    String referenceNumber,
    String status,
    BigDecimal totalAmount,
    List<PurchaseItemResponse> items,
    Instant createdAt
) {}
