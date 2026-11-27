package com.nitc.murukku.purchase.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public record PurchaseRequest(
    @NotNull Long supplierId,
    @NotNull LocalDate purchaseDate,
    String referenceNumber,
    @NotEmpty @Valid List<PurchaseItemRequest> items
) {}
