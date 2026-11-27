package com.nitc.murukku.billing.service;

import com.nitc.murukku.billing.dto.*;
import com.nitc.murukku.billing.entity.CreditNote;
import com.nitc.murukku.billing.entity.Invoice;
import com.nitc.murukku.billing.entity.InvoiceItem;
import com.nitc.murukku.billing.repository.CreditNoteRepository;
import com.nitc.murukku.billing.repository.InvoiceRepository;
import com.nitc.murukku.common.exception.AppException;
import com.nitc.murukku.common.pagination.PageResponse;
import com.nitc.murukku.common.util.BigDecimalUtils;
import com.nitc.murukku.common.util.IndianLocaleFormatter;
import com.nitc.murukku.inventory.service.InventoryService;
import com.nitc.murukku.sales.entity.SalesOrder;
import com.nitc.murukku.sales.entity.SalesOrderItem;
import com.nitc.murukku.sales.repository.SalesOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceService {
    private final InvoiceRepository invoiceRepository;
    private final CreditNoteRepository creditNoteRepository;
    private final SalesOrderRepository orderRepository;
    private final InvoiceNumberService invoiceNumberService;
    private final GstCalculationService gstService;
    private final InventoryService inventoryService;

    @Transactional
    public InvoiceResponse generateInvoice(InvoiceRequest req, Long creatorId) {
        if (req.idempotencyKey() != null && !req.idempotencyKey().isBlank()) {
            var existing = invoiceRepository.findByIdempotencyKey(req.idempotencyKey());
            if (existing.isPresent()) {
                return mapToResponse(existing.get());
            }
        }

        SalesOrder order = orderRepository.findById(req.orderId())
            .orElseThrow(() -> AppException.notFound("Order not found: " + req.orderId()));

        if (!"APPROVED".equalsIgnoreCase(order.getStatus()) && !"PARTIALLY_FULFILLED".equalsIgnoreCase(order.getStatus())) {
            throw AppException.badRequest("Only APPROVED or PARTIALLY_FULFILLED orders can be invoiced. Current: " + order.getStatus());
        }

        var priorInv = invoiceRepository.findByOrderId(order.getId());
        if (priorInv.isPresent()) {
            return mapToResponse(priorInv.get());
        }

        LocalDate invDate = req.invoiceDate() != null ? req.invoiceDate() : LocalDate.now();
        String invoiceNum = invoiceNumberService.generateNextInvoiceNumber(invDate);

        boolean isInterState = gstService.isInterState(order.getCustomer().getStateCode());

        Invoice invoice = Invoice.builder()
            .order(order)
            .customer(order.getCustomer())
            .invoiceNumber(invoiceNum)
            .invoiceDate(invDate)
            .placeOfSupply(order.getCustomer().getStateCode())
            .isInterState(isInterState)
            .status("ISSUED")
            .idempotencyKey(req.idempotencyKey())
            .createdBy(creatorId)
            .build();

        BigDecimal grandTaxable = BigDecimal.ZERO;
        BigDecimal grandCgst = BigDecimal.ZERO;
        BigDecimal grandSgst = BigDecimal.ZERO;
        BigDecimal grandIgst = BigDecimal.ZERO;
        BigDecimal grandTotal = BigDecimal.ZERO;

        List<InvoiceItem> items = new ArrayList<>();

        for (SalesOrderItem orderItem : order.getItems()) {
            BigDecimal qty = orderItem.getApprovedQty() != null ? orderItem.getApprovedQty() : orderItem.getOrderedQty();
            if (qty.compareTo(BigDecimal.ZERO) <= 0) continue;

            BigDecimal lineTaxable = qty.multiply(orderItem.getUnitPrice()).setScale(2, RoundingMode.HALF_UP);
            var taxes = gstService.calculateTaxes(lineTaxable, orderItem.getProduct().getGstRate(), isInterState);
            BigDecimal lineTotal = lineTaxable.add(taxes.cgst()).add(taxes.sgst()).add(taxes.igst());

            grandTaxable = grandTaxable.add(lineTaxable);
            grandCgst = grandCgst.add(taxes.cgst());
            grandSgst = grandSgst.add(taxes.sgst());
            grandIgst = grandIgst.add(taxes.igst());
            grandTotal = grandTotal.add(lineTotal);

            items.add(InvoiceItem.builder()
                .invoice(invoice)
                .product(orderItem.getProduct())
                .hsnCode(orderItem.getProduct().getHsnCode())
                .quantity(qty)
                .unit(orderItem.getUnit())
                .unitPrice(orderItem.getUnitPrice())
                .taxableAmount(lineTaxable)
                .gstRate(orderItem.getProduct().getGstRate())
                .cgstAmount(taxes.cgst())
                .sgstAmount(taxes.sgst())
                .igstAmount(taxes.igst())
                .lineTotal(lineTotal)
                .build());
        }

        invoice.setItems(items);
        invoice.setTaxableAmount(BigDecimalUtils.moneyScale(grandTaxable));
        invoice.setCgstAmount(BigDecimalUtils.moneyScale(grandCgst));
        invoice.setSgstAmount(BigDecimalUtils.moneyScale(grandSgst));
        invoice.setIgstAmount(BigDecimalUtils.moneyScale(grandIgst));
        invoice.setTotalAmount(BigDecimalUtils.moneyScale(grandTotal));

        order.setStatus("INVOICED");
        orderRepository.save(order);

        return mapToResponse(invoiceRepository.save(invoice));
    }

    @Transactional
    public InvoiceResponse dispatchInvoice(Long invoiceId, Long actorId) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
            .orElseThrow(() -> AppException.notFound("Invoice not found: " + invoiceId));

        if (invoice.getOrder() != null && "DISPATCHED".equalsIgnoreCase(invoice.getOrder().getStatus())) {
            return mapToResponse(invoice);
        }

        // Post SALES_DISPATCH inventory transaction (NEGATIVE quantity to deduct stock)
        for (InvoiceItem item : invoice.getItems()) {
            inventoryService.postTransaction(
                "FINISHED_GOOD",
                item.getProduct().getId(),
                item.getUnit().getId(),
                "SALES_DISPATCH",
                item.getQuantity().negate(),
                "INVOICE",
                invoice.getId(),
                invoice.getInvoiceDate(),
                "Dispatched on Invoice " + invoice.getInvoiceNumber(),
                actorId
            );
        }

        if (invoice.getOrder() != null) {
            invoice.getOrder().setStatus("DISPATCHED");
            orderRepository.save(invoice.getOrder());
        }

        return mapToResponse(invoice);
    }

    @Transactional
    public CreditNoteResponse issueCreditNote(CreditNoteRequest req, Long actorId) {
        Invoice invoice = invoiceRepository.findById(req.invoiceId())
            .orElseThrow(() -> AppException.notFound("Invoice not found: " + req.invoiceId()));

        String cnNum = "CN/" + invoice.getInvoiceNumber().replace("INV/", "");
        CreditNote cn = CreditNote.builder()
            .invoice(invoice)
            .creditNoteNumber(cnNum)
            .creditNoteDate(req.creditNoteDate() != null ? req.creditNoteDate() : LocalDate.now())
            .reason(req.reason())
            .amount(BigDecimalUtils.moneyScale(req.amount()))
            .createdBy(actorId)
            .build();

        CreditNote saved = creditNoteRepository.save(cn);
        return new CreditNoteResponse(
            saved.getId(), invoice.getId(), invoice.getInvoiceNumber(),
            saved.getCreditNoteNumber(), saved.getCreditNoteDate(), saved.getReason(),
            saved.getAmount(), saved.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public InvoiceResponse getInvoice(Long id) {
        Invoice inv = invoiceRepository.findById(id)
            .orElseThrow(() -> AppException.notFound("Invoice not found: " + id));
        return mapToResponse(inv);
    }

    @Transactional(readOnly = true)
    public PageResponse<InvoiceResponse> listInvoices(LocalDate from, LocalDate to, Pageable pageable) {
        LocalDate start = from != null ? from : LocalDate.now().minusMonths(3);
        LocalDate end = to != null ? to : LocalDate.now();
        return PageResponse.of(invoiceRepository.findByInvoiceDateBetweenOrderByInvoiceDateDesc(start, end, pageable).map(this::mapToResponse));
    }

    public InvoiceResponse mapToResponse(Invoice inv) {
        List<InvoiceItemResponse> itemDtos = inv.getItems().stream().map(it -> new InvoiceItemResponse(
            it.getId(),
            it.getProduct().getSku(),
            it.getProduct().getName(),
            it.getHsnCode(),
            it.getQuantity(),
            it.getUnit().getSymbol(),
            it.getUnitPrice(),
            it.getTaxableAmount(),
            it.getGstRate(),
            it.getCgstAmount(),
            it.getSgstAmount(),
            it.getIgstAmount(),
            it.getLineTotal()
        )).toList();

        return new InvoiceResponse(
            inv.getId(),
            inv.getOrder() != null ? inv.getOrder().getId() : null,
            inv.getCustomer().getId(),
            inv.getCustomer().getName(),
            inv.getCustomer().getGstin(),
            inv.getCustomer().getAddress(),
            inv.getInvoiceNumber(),
            inv.getInvoiceDate(),
            inv.getPlaceOfSupply(),
            inv.isInterState(),
            inv.getTaxableAmount(),
            inv.getCgstAmount(),
            inv.getSgstAmount(),
            inv.getIgstAmount(),
            inv.getTotalAmount(),
            IndianLocaleFormatter.amountInWords(inv.getTotalAmount()),
            inv.getStatus(),
            itemDtos,
            inv.getCreatedAt()
        );
    }
}
