package com.nitc.murukku.inventory.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record InventoryTransactionResponse(
    Long id,
    String itemType,
    Long itemId,
    String itemName,
    String unitSymbol,
    String txnType,
    BigDecimal quantity,
    String sourceDocType,
    Long sourceDocId,
    LocalDate txnDate,
    String notes,
    Instant createdAt
) {}
