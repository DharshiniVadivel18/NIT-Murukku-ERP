package com.nitc.murukku.payments.controller;

import com.nitc.murukku.auth.entity.User;
import com.nitc.murukku.common.pagination.PageResponse;
import com.nitc.murukku.payments.dto.OutstandingResponse;
import com.nitc.murukku.payments.dto.PaymentRequest;
import com.nitc.murukku.payments.dto.PaymentResponse;
import com.nitc.murukku.payments.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payments & Receivables", description = "Payment recording, invoice allocation and accounts receivable ageing")
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN')")
    @Operation(summary = "Record customer payment and allocate to issued invoices")
    public ResponseEntity<PaymentResponse> recordPayment(
        @Valid @RequestBody PaymentRequest req,
        @AuthenticationPrincipal User user
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.recordPayment(req, user.getId()));
    }

    @GetMapping("/outstanding/{customerId}")
    @Operation(summary = "Get outstanding invoice balances and ageing buckets for a customer")
    public ResponseEntity<List<OutstandingResponse>> getOutstanding(@PathVariable Long customerId) {
        return ResponseEntity.ok(paymentService.getCustomerOutstanding(customerId));
    }

    @GetMapping
    @Operation(summary = "List customer payments with date filter")
    public ResponseEntity<PageResponse<PaymentResponse>> list(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
        Pageable pageable
    ) {
        return ResponseEntity.ok(paymentService.listPayments(from, to, pageable));
    }
}
