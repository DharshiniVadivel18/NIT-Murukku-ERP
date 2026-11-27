package com.nitc.murukku.sales.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record OrderApprovalItem(
    @NotNull Long itemId,
    BigDecimal approvedQty,
    BigDecimal unitPrice
) {}
