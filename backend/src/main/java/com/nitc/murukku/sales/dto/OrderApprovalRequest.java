package com.nitc.murukku.sales.dto;

import java.util.List;

public record OrderApprovalRequest(
    List<OrderApprovalItem> items,
    String reason // used if rejected
) {}
