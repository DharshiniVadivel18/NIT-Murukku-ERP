package com.nitc.murukku.payments.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PaymentRequest(
    @NotNull Long customerId,
    @NotNull LocalDate paymentDate,
    @NotNull @DecimalMin("0.01") BigDecimal amount,
    @NotBlank String mode,
    String reference,
    String idempotencyKey,
    @NotEmpty @Valid List<AllocationRequest> allocations
) {}
