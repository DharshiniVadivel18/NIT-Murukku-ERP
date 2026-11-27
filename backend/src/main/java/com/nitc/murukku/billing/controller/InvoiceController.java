package com.nitc.murukku.billing.controller;

import com.nitc.murukku.auth.entity.User;
import com.nitc.murukku.billing.dto.CreditNoteRequest;
import com.nitc.murukku.billing.dto.CreditNoteResponse;
import com.nitc.murukku.billing.dto.InvoiceRequest;
import com.nitc.murukku.billing.dto.InvoiceResponse;
import com.nitc.murukku.billing.service.InvoiceService;
import com.nitc.murukku.billing.service.PdfService;
import com.nitc.murukku.common.pagination.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/invoices")
@RequiredArgsConstructor
@Tag(name = "Billing & GST Invoicing", description = "Sequential gap-free GST invoices, PDF preview, credit notes and dispatch")
public class InvoiceController {
    private final InvoiceService invoiceService;
    private final PdfService pdfService;

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN')")
    @Operation(summary = "Generate sequential gap-free GST invoice for approved order")
    public ResponseEntity<InvoiceResponse> generate(
        @Valid @RequestBody InvoiceRequest req,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(invoiceService.generateInvoice(req, user.getId()));
    }

    @PostMapping("/{id}/dispatch")
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN')")
    @Operation(summary = "Record physical dispatch and auto-deduct finished goods stock")
    public ResponseEntity<InvoiceResponse> dispatch(
        @PathVariable Long id,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.ok(invoiceService.dispatchInvoice(id, user.getId()));
    }

    @PostMapping("/{id}/credit-note")
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN')")
    @Operation(summary = "Issue credit note against invoice (replacing invoice deletion)")
    public ResponseEntity<CreditNoteResponse> issueCreditNote(
        @PathVariable Long id,
        @Valid @RequestBody CreditNoteRequest req,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(invoiceService.issueCreditNote(req, user.getId()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get invoice by ID")
    public ResponseEntity<InvoiceResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.getInvoice(id));
    }

    @GetMapping("/{id}/pdf")
    @Operation(summary = "Download printable GST tax invoice PDF")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        InvoiceResponse inv = invoiceService.getInvoice(id);
        byte[] pdfBytes = pdfService.generateInvoicePdf(inv);

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + inv.invoiceNumber().replace("/", "_") + ".pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes);
    }

    @GetMapping
    @Operation(summary = "List invoices with date filter")
    public ResponseEntity<PageResponse<InvoiceResponse>> list(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
        Pageable pageable
    ) {
        return ResponseEntity.ok(invoiceService.listInvoices(from, to, pageable));
    }
}
