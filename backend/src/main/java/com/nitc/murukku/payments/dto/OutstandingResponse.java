package com.nitc.murukku.payments.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OutstandingResponse(
    Long invoiceId,
    String invoiceNumber,
    LocalDate invoiceDate,
    BigDecimal invoiceTotal,
    BigDecimal paidAmount,
    BigDecimal outstandingAmount,
    String ageingBucket
) {}
