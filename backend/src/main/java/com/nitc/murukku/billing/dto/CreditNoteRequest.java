package com.nitc.murukku.billing.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreditNoteRequest(
    @NotNull Long invoiceId,
    LocalDate creditNoteDate,
    @NotBlank String reason,
    @NotNull @DecimalMin("0.01") BigDecimal amount
) {}
