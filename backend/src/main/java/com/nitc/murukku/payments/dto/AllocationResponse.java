package com.nitc.murukku.payments.dto;

import java.math.BigDecimal;

public record AllocationResponse(
    Long id,
    Long invoiceId,
    String invoiceNumber,
    BigDecimal allocatedAmount
) {}
