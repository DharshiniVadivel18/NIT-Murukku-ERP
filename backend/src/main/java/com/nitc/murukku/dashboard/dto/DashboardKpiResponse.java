package com.nitc.murukku.dashboard.dto;

import java.math.BigDecimal;

public record DashboardKpiResponse(
    long todayOrders,
    BigDecimal revenueMtd,
    BigDecimal outstandingTotal,
    BigDecimal costPerPacketLastRun,
    long lowStockCount,
    long pendingApprovalsCount,
    long flaggedVariancesCount
) {}
