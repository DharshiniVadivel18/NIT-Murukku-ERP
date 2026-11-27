package com.nitc.murukku.payments.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record AllocationRequest(
    @NotNull Long invoiceId,
    @NotNull @DecimalMin("0.01") BigDecimal allocatedAmount
) {}
