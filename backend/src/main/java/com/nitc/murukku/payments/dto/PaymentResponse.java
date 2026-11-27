package com.nitc.murukku.payments.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record PaymentResponse(
    Long id,
    Long customerId,
    String customerName,
    LocalDate paymentDate,
    BigDecimal amount,
    String mode,
    String reference,
    List<AllocationResponse> allocations,
    Instant createdAt
) {}
