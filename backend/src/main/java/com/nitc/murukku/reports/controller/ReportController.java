package com.nitc.murukku.reports.controller;

import com.nitc.murukku.reports.dto.GstSummaryRow;
import com.nitc.murukku.reports.dto.SalesRegisterRow;
import com.nitc.murukku.reports.dto.StockLedgerRow;
import com.nitc.murukku.reports.dto.VarianceReportRow;
import com.nitc.murukku.reports.service.ExportService;
import com.nitc.murukku.reports.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@Tag(name = "Reports & Exports", description = "Sales registers, GST summaries, stock ledgers, and POI Excel/CSV export")
public class ReportController {
    private final ReportService reportService;
    private final ExportService exportService;

    @GetMapping("/sales-register")
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN', 'ACCOUNTANT')")
    @Operation(summary = "Get Sales Register (JSON, Excel, or CSV)")
    public ResponseEntity<?> getSalesRegister(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
        @RequestParam(required = false, defaultValue = "json") String format
    ) {
        List<SalesRegisterRow> list = reportService.getSalesRegister(from, to);

        if ("excel".equalsIgnoreCase(format)) {
            List<String> headers = List.of("Invoice #", "Date", "Customer", "GSTIN", "POS", "Inter-State", "Taxable", "CGST", "SGST", "IGST", "Total", "Status");
            List<List<Object>> rows = list.stream().map(r -> List.of(
                (Object) r.invoiceNumber(), r.invoiceDate(), r.customerName(),
                r.customerGstin() != null ? r.customerGstin() : "", r.placeOfSupply(),
                r.isInterState() ? "Yes" : "No", r.taxableAmount(), r.cgstAmount(),
                r.sgstAmount(), r.igstAmount(), r.totalAmount(), r.status()
            )).toList();

            byte[] bytes = exportService.toExcel("Sales Register", headers, rows);
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=SalesRegister.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
        } else if ("csv".equalsIgnoreCase(format)) {
            List<String> headers = List.of("Invoice #", "Date", "Customer", "GSTIN", "POS", "Inter-State", "Taxable", "CGST", "SGST", "IGST", "Total", "Status");
            List<List<Object>> rows = list.stream().map(r -> List.of(
                (Object) r.invoiceNumber(), r.invoiceDate(), r.customerName(),
                r.customerGstin() != null ? r.customerGstin() : "", r.placeOfSupply(),
                r.isInterState() ? "Yes" : "No", r.taxableAmount(), r.cgstAmount(),
                r.sgstAmount(), r.igstAmount(), r.totalAmount(), r.status()
            )).toList();

            byte[] bytes = exportService.toCsv(headers, rows);
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=SalesRegister.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=utf-8"))
                .body(bytes);
        }
        return ResponseEntity.ok(list);
    }

    @GetMapping("/gst-summary")
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN', 'ACCOUNTANT')")
    @Operation(summary = "Get GST Outward Tax Summary by HSN")
    public ResponseEntity<List<GstSummaryRow>> getGstSummary(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return ResponseEntity.ok(reportService.getGstOutwardSummary(from, to));
    }

    @GetMapping("/stock-ledger")
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN', 'ACCOUNTANT', 'PRODUCTION_SUPERVISOR')")
    @Operation(summary = "Get detailed stock ledger with running balance")
    public ResponseEntity<List<StockLedgerRow>> getStockLedger(
        @RequestParam String itemType,
        @RequestParam Long itemId,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return ResponseEntity.ok(reportService.getStockLedger(itemType, itemId, from, to));
    }

    @GetMapping("/variance")
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN', 'ACCOUNTANT', 'PRODUCTION_SUPERVISOR')")
    @Operation(summary = "Get production actual vs standard material variance report")
    public ResponseEntity<List<VarianceReportRow>> getVariance(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return ResponseEntity.ok(reportService.getProductionVarianceReport(from, to));
    }
}
