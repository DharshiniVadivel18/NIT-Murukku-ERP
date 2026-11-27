package com.nitc.murukku.reports.service;

import com.nitc.murukku.billing.entity.Invoice;
import com.nitc.murukku.billing.entity.InvoiceItem;
import com.nitc.murukku.billing.repository.InvoiceRepository;
import com.nitc.murukku.inventory.entity.InventoryTransaction;
import com.nitc.murukku.inventory.repository.InventoryTransactionRepository;
import com.nitc.murukku.master.entity.RawMaterial;
import com.nitc.murukku.master.repository.RawMaterialRepository;
import com.nitc.murukku.production.entity.ProductionConsumption;
import com.nitc.murukku.production.entity.ProductionRun;
import com.nitc.murukku.production.repository.ProductionRunRepository;
import com.nitc.murukku.reports.dto.GstSummaryRow;
import com.nitc.murukku.reports.dto.SalesRegisterRow;
import com.nitc.murukku.reports.dto.StockLedgerRow;
import com.nitc.murukku.reports.dto.VarianceReportRow;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ReportService {
    private final InvoiceRepository invoiceRepository;
    private final InventoryTransactionRepository inventoryRepository;
    private final ProductionRunRepository productionRunRepository;
    private final RawMaterialRepository rawMaterialRepository;

    @Transactional(readOnly = true)
    public List<SalesRegisterRow> getSalesRegister(LocalDate from, LocalDate to) {
        LocalDate start = from != null ? from : LocalDate.now().minusMonths(3);
        LocalDate end = to != null ? to : LocalDate.now();

        var page = invoiceRepository.findByInvoiceDateBetweenOrderByInvoiceDateDesc(start, end, Pageable.unpaged());
        return page.getContent().stream().map(inv -> new SalesRegisterRow(
            inv.getInvoiceNumber(),
            inv.getInvoiceDate(),
            inv.getCustomer().getName(),
            inv.getCustomer().getGstin(),
            inv.getPlaceOfSupply(),
            inv.isInterState(),
            inv.getTaxableAmount(),
            inv.getCgstAmount(),
            inv.getSgstAmount(),
            inv.getIgstAmount(),
            inv.getTotalAmount(),
            inv.getStatus()
        )).toList();
    }

    @Transactional(readOnly = true)
    public List<GstSummaryRow> getGstOutwardSummary(LocalDate from, LocalDate to) {
        List<SalesRegisterRow> register = getSalesRegister(from, to);
        // Default outward GST summary grouped
        Map<String, GstSummaryRow> hsnMap = new HashMap<>();

        var page = invoiceRepository.findByInvoiceDateBetweenOrderByInvoiceDateDesc(from, to, Pageable.unpaged());
        for (Invoice inv : page.getContent()) {
            for (InvoiceItem it : inv.getItems()) {
                String hsn = it.getHsnCode();
                GstSummaryRow current = hsnMap.getOrDefault(hsn, new GstSummaryRow(
                    hsn, it.getProduct().getName(), BigDecimal.ZERO, it.getGstRate(),
                    BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO
                ));

                BigDecimal newTaxable = current.taxableAmount().add(it.getTaxableAmount());
                BigDecimal newCgst = current.cgstAmount().add(it.getCgstAmount());
                BigDecimal newSgst = current.sgstAmount().add(it.getSgstAmount());
                BigDecimal newIgst = current.igstAmount().add(it.getIgstAmount());
                BigDecimal newTotalTax = newCgst.add(newSgst).add(newIgst);

                hsnMap.put(hsn, new GstSummaryRow(
                    hsn, current.description(), newTaxable, it.getGstRate(),
                    newCgst, newSgst, newIgst, newTotalTax
                ));
            }
        }
        return new ArrayList<>(hsnMap.values());
    }

    @Transactional(readOnly = true)
    public List<StockLedgerRow> getStockLedger(String itemType, Long itemId, LocalDate from, LocalDate to) {
        var page = inventoryRepository.findByItemTypeAndItemIdOrderByTxnDateDescCreatedAtDesc(itemType, itemId, Pageable.unpaged());
        List<InventoryTransaction> list = new ArrayList<>(page.getContent());
        // Sort chronologically ascending to calculate running balance
        list.sort(Comparator.comparing(InventoryTransaction::getTxnDate).thenComparing(InventoryTransaction::getId));

        BigDecimal balance = BigDecimal.ZERO;
        List<StockLedgerRow> res = new ArrayList<>();

        for (InventoryTransaction t : list) {
            BigDecimal inQty = t.getQuantity().compareTo(BigDecimal.ZERO) > 0 ? t.getQuantity() : BigDecimal.ZERO;
            BigDecimal outQty = t.getQuantity().compareTo(BigDecimal.ZERO) < 0 ? t.getQuantity().abs() : BigDecimal.ZERO;
            balance = balance.add(t.getQuantity());

            if ((from == null || !t.getTxnDate().isBefore(from)) && (to == null || !t.getTxnDate().isAfter(to))) {
                res.add(new StockLedgerRow(
                    t.getTxnDate(), t.getTxnType(), t.getSourceDocType(), t.getSourceDocId(),
                    inQty, outQty, balance, t.getNotes()
                ));
            }
        }
        Collections.reverse(res); // Return latest first
        return res;
    }

    @Transactional(readOnly = true)
    public List<VarianceReportRow> getProductionVarianceReport(LocalDate from, LocalDate to) {
        LocalDate start = from != null ? from : LocalDate.now().minusMonths(3);
        LocalDate end = to != null ? to : LocalDate.now();

        var runs = productionRunRepository.findByRunDateBetweenOrderByRunDateDesc(start, end, Pageable.unpaged());
        List<VarianceReportRow> rows = new ArrayList<>();

        for (ProductionRun run : runs.getContent()) {
            for (ProductionConsumption c : run.getConsumptions()) {
                String matName = rawMaterialRepository.findById(c.getItemId())
                    .map(RawMaterial::getName).orElse("Material #" + c.getItemId());
                BigDecimal diff = c.getActualQty().subtract(c.getStandardQty());

                rows.add(new VarianceReportRow(
                    run.getId(),
                    run.getRunDate(),
                    run.getBom().getProduct().getName(),
                    matName,
                    c.getUnit().getSymbol(),
                    c.getStandardQty(),
                    c.getActualQty(),
                    diff,
                    c.getVariancePct(),
                    c.isFlagged()
                ));
            }
        }
        return rows;
    }
}
