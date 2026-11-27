package com.nitc.murukku.billing.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record CreditNoteResponse(
    Long id,
    Long invoiceId,
    String invoiceNumber,
    String creditNoteNumber,
    LocalDate creditNoteDate,
    String reason,
    BigDecimal amount,
    Instant createdAt
) {}
