package com.nitc.murukku.billing.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record InvoiceRequest(
    @NotNull Long orderId,
    LocalDate invoiceDate,
    String idempotencyKey
) {}
