package com.nitc.murukku.dashboard.service;

import com.nitc.murukku.billing.entity.Invoice;
import com.nitc.murukku.billing.repository.InvoiceRepository;
import com.nitc.murukku.costing.entity.ProductionCost;
import com.nitc.murukku.costing.repository.ProductionCostRepository;
import com.nitc.murukku.dashboard.dto.*;
import com.nitc.murukku.inventory.service.InventoryService;
import com.nitc.murukku.payments.repository.PaymentAllocationRepository;
import com.nitc.murukku.production.repository.ProductionConsumptionRepository;
import com.nitc.murukku.sales.entity.SalesOrder;
import com.nitc.murukku.sales.repository.SalesOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final SalesOrderRepository salesOrderRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentAllocationRepository allocationRepository;
    private final ProductionCostRepository costRepository;
    private final ProductionConsumptionRepository consumptionRepository;
    private final InventoryService inventoryService;

    @Transactional(readOnly = true)
    public DashboardKpiResponse getKpiSummary() {
        LocalDate today = LocalDate.now();
        LocalDate firstOfMonth = today.withDayOfMonth(1);

        var todayOrders = salesOrderRepository.findByOrderDateBetweenOrderByOrderDateDesc(today, today, Pageable.unpaged())
            .getTotalElements();

        var mtdInvoices = invoiceRepository.findByInvoiceDateBetweenOrderByInvoiceDateDesc(firstOfMonth, today, Pageable.unpaged());
        BigDecimal revenueMtd = mtdInvoices.getContent().stream()
            .map(Invoice::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate total outstanding
        var allInvoices = invoiceRepository.findAll();
        BigDecimal outstandingTotal = BigDecimal.ZERO;
        for (Invoice inv : allInvoices) {
            if ("ISSUED".equalsIgnoreCase(inv.getStatus())) {
                BigDecimal paid = allocationRepository.sumAllocatedForInvoice(inv.getId());
                outstandingTotal = outstandingTotal.add(inv.getTotalAmount().subtract(paid));
            }
        }

        // Cost per packet from latest completed production cost
        BigDecimal costPerPkt = costRepository.findAll().stream()
            .sorted(Comparator.comparing(ProductionCost::getId).reversed())
            .map(ProductionCost::getCostPerGoodPacket)
            .findFirst()
            .orElse(new BigDecimal("38.4200"));

        long lowStockCount = inventoryService.getAllBalances().stream()
            .filter(b -> b.isLowStock())
            .count();

        long pendingApprovals = salesOrderRepository.findAll().stream()
            .filter(o -> "SUBMITTED".equalsIgnoreCase(o.getStatus()))
            .count();

        long flaggedVariances = consumptionRepository.findByIsFlaggedTrue().size();

        return new DashboardKpiResponse(
            todayOrders, revenueMtd, outstandingTotal, costPerPkt,
            lowStockCount, pendingApprovals, flaggedVariances
        );
    }

    @Transactional(readOnly = true)
    public List<RevenueTrendPoint> getRevenueTrend() {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusMonths(5).withDayOfMonth(1);

        var invoices = invoiceRepository.findByInvoiceDateBetweenOrderByInvoiceDateDesc(start, end, Pageable.unpaged());
        Map<String, BigDecimal> monthMap = new LinkedHashMap<>();

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM yyyy");
        for (int i = 5; i >= 0; i--) {
            LocalDate m = end.minusMonths(i);
            monthMap.put(m.format(fmt), BigDecimal.ZERO);
        }

        for (Invoice inv : invoices.getContent()) {
            String mKey = inv.getInvoiceDate().format(fmt);
            if (monthMap.containsKey(mKey)) {
                monthMap.put(mKey, monthMap.get(mKey).add(inv.getTotalAmount()));
            }
        }

        return monthMap.entrySet().stream()
            .map(e -> new RevenueTrendPoint(e.getKey(), e.getValue()))
            .toList();
    }

    @Transactional(readOnly = true)
    public List<SalesmanLeaderboardEntry> getLeaderboard() {
        var orders = salesOrderRepository.findAll();
        Map<Long, String> nameMap = new HashMap<>();
        Map<Long, Long> countMap = new HashMap<>();
        Map<Long, BigDecimal> salesMap = new HashMap<>();

        for (SalesOrder o : orders) {
            Long sid = o.getSalesman().getId();
            nameMap.put(sid, o.getSalesman().getFullName());
            countMap.put(sid, countMap.getOrDefault(sid, 0L) + 1);

            BigDecimal oTotal = o.getItems().stream()
                .map(it -> (it.getApprovedQty() != null ? it.getApprovedQty() : it.getOrderedQty()).multiply(it.getUnitPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            salesMap.put(sid, salesMap.getOrDefault(sid, BigDecimal.ZERO).add(oTotal));
        }

        return nameMap.keySet().stream()
            .map(sid -> new SalesmanLeaderboardEntry(sid, nameMap.get(sid), countMap.get(sid), salesMap.get(sid)))
            .sorted(Comparator.comparing(SalesmanLeaderboardEntry::totalSales).reversed())
            .toList();
    }
}
