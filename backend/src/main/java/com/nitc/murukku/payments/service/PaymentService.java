package com.nitc.murukku.payments.service;

import com.nitc.murukku.billing.entity.Invoice;
import com.nitc.murukku.billing.repository.InvoiceRepository;
import com.nitc.murukku.common.exception.AppException;
import com.nitc.murukku.common.pagination.PageResponse;
import com.nitc.murukku.common.util.BigDecimalUtils;
import com.nitc.murukku.master.entity.Customer;
import com.nitc.murukku.master.repository.CustomerRepository;
import com.nitc.murukku.payments.dto.*;
import com.nitc.murukku.payments.entity.Payment;
import com.nitc.murukku.payments.entity.PaymentAllocation;
import com.nitc.murukku.payments.repository.PaymentAllocationRepository;
import com.nitc.murukku.payments.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final PaymentAllocationRepository allocationRepository;
    private final CustomerRepository customerRepository;
    private final InvoiceRepository invoiceRepository;

    @Transactional
    public PaymentResponse recordPayment(PaymentRequest req, Long creatorId) {
        if (req.idempotencyKey() != null && !req.idempotencyKey().isBlank()) {
            var existing = paymentRepository.findByIdempotencyKey(req.idempotencyKey());
            if (existing.isPresent()) {
                return mapToResponse(existing.get());
            }
        }

        Customer customer = customerRepository.findById(req.customerId())
            .orElseThrow(() -> AppException.notFound("Customer not found: " + req.customerId()));

        BigDecimal totalAllocated = req.allocations().stream()
            .map(AllocationRequest::allocatedAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalAllocated.compareTo(req.amount()) > 0) {
            throw AppException.badRequest("Total allocation (" + totalAllocated + ") cannot exceed payment amount (" + req.amount() + ")");
        }

        Payment payment = Payment.builder()
            .customer(customer)
            .paymentDate(req.paymentDate())
            .amount(BigDecimalUtils.moneyScale(req.amount()))
            .mode(req.mode())
            .reference(req.reference())
            .idempotencyKey(req.idempotencyKey())
            .createdBy(creatorId)
            .build();

        List<PaymentAllocation> allocations = new ArrayList<>();
        for (AllocationRequest allocReq : req.allocations()) {
            Invoice inv = invoiceRepository.findById(allocReq.invoiceId())
                .orElseThrow(() -> AppException.notFound("Invoice not found: " + allocReq.invoiceId()));

            BigDecimal priorPaid = allocationRepository.sumAllocatedForInvoice(inv.getId());
            BigDecimal outstanding = inv.getTotalAmount().subtract(priorPaid);

            if (allocReq.allocatedAmount().compareTo(outstanding) > 0) {
                throw AppException.badRequest("Allocation amount " + allocReq.allocatedAmount() + " exceeds invoice outstanding " + outstanding);
            }

            allocations.add(PaymentAllocation.builder()
                .payment(payment)
                .invoice(inv)
                .allocatedAmount(BigDecimalUtils.moneyScale(allocReq.allocatedAmount()))
                .build());
        }

        payment.setAllocations(allocations);
        return mapToResponse(paymentRepository.save(payment));
    }

    @Transactional(readOnly = true)
    public List<OutstandingResponse> getCustomerOutstanding(Long customerId) {
        List<Invoice> invoices = invoiceRepository.findByCustomerIdAndStatus(customerId, "ISSUED");
        List<OutstandingResponse> res = new ArrayList<>();

        for (Invoice inv : invoices) {
            BigDecimal paid = allocationRepository.sumAllocatedForInvoice(inv.getId());
            BigDecimal outstanding = inv.getTotalAmount().subtract(paid);

            if (outstanding.compareTo(BigDecimal.ZERO) > 0) {
                long days = ChronoUnit.DAYS.between(inv.getInvoiceDate(), LocalDate.now());
                String bucket = days <= 30 ? "0-30" : (days <= 60 ? "31-60" : (days <= 90 ? "61-90" : "90+"));
                res.add(new OutstandingResponse(
                    inv.getId(), inv.getInvoiceNumber(), inv.getInvoiceDate(),
                    inv.getTotalAmount(), paid, outstanding, bucket
                ));
            }
        }
        return res;
    }

    @Transactional(readOnly = true)
    public PageResponse<PaymentResponse> listPayments(LocalDate from, LocalDate to, Pageable pageable) {
        LocalDate start = from != null ? from : LocalDate.now().minusMonths(3);
        LocalDate end = to != null ? to : LocalDate.now();
        return PageResponse.of(paymentRepository.findByPaymentDateBetweenOrderByPaymentDateDesc(start, end, pageable).map(this::mapToResponse));
    }

    public PaymentResponse mapToResponse(Payment p) {
        List<AllocationResponse> allocDtos = p.getAllocations().stream().map(a -> new AllocationResponse(
            a.getId(), a.getInvoice().getId(), a.getInvoice().getInvoiceNumber(), a.getAllocatedAmount()
        )).toList();

        return new PaymentResponse(
            p.getId(), p.getCustomer().getId(), p.getCustomer().getName(),
            p.getPaymentDate(), p.getAmount(), p.getMode(), p.getReference(),
            allocDtos, p.getCreatedAt()
        );
    }
}
