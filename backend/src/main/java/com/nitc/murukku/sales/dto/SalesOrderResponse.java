package com.nitc.murukku.sales.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record SalesOrderResponse(
    Long id,
    Long customerId,
    String customerName,
    String customerGstin,
    String customerStateCode,
    Long salesmanId,
    String salesmanName,
    LocalDate orderDate,
    String status,
    String rejectionReason,
    BigDecimal totalTaxable,
    List<OrderItemResponse> items,
    Instant createdAt
) {}
