package com.nitc.murukku.sales.service;

import com.nitc.murukku.auth.entity.User;
import com.nitc.murukku.common.exception.AppException;
import com.nitc.murukku.common.pagination.PageResponse;
import com.nitc.murukku.common.util.BigDecimalUtils;
import com.nitc.murukku.inventory.service.InventoryService;
import com.nitc.murukku.master.entity.Customer;
import com.nitc.murukku.master.entity.Product;
import com.nitc.murukku.master.repository.CustomerRepository;
import com.nitc.murukku.master.repository.ProductRepository;
import com.nitc.murukku.master.service.ProductService;
import com.nitc.murukku.sales.dto.*;
import com.nitc.murukku.sales.entity.SalesOrder;
import com.nitc.murukku.sales.entity.SalesOrderItem;
import com.nitc.murukku.sales.repository.SalesOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SalesOrderService {
    private final SalesOrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;
    private final InventoryService inventoryService;

    @Transactional
    public SalesOrderResponse createOrder(SalesOrderRequest req, User salesman) {
        if (req.idempotencyKey() != null && !req.idempotencyKey().isBlank()) {
            var existing = orderRepository.findByIdempotencyKey(req.idempotencyKey());
            if (existing.isPresent()) {
                return mapToResponse(existing.get());
            }
        }

        Customer customer = customerRepository.findById(req.customerId())
            .orElseThrow(() -> AppException.notFound("Customer not found: " + req.customerId()));

        SalesOrder order = SalesOrder.builder()
            .customer(customer)
            .salesman(salesman)
            .orderDate(req.orderDate() != null ? req.orderDate() : LocalDate.now())
            .status("DRAFT")
            .idempotencyKey(req.idempotencyKey())
            .createdBy(salesman.getId())
            .build();

        List<SalesOrderItem> items = new ArrayList<>();
        for (OrderItemRequest itemReq : req.items()) {
            Product p = productRepository.findById(itemReq.productId())
                .orElseThrow(() -> AppException.notFound("Product not found: " + itemReq.productId()));

            BigDecimal price = itemReq.unitPrice() != null
                ? itemReq.unitPrice()
                : productService.getEffectivePrice(p.getId(), customer.getId(), order.getOrderDate());

            items.add(SalesOrderItem.builder()
                .order(order)
                .product(p)
                .orderedQty(BigDecimalUtils.qtyScale(itemReq.quantity()))
                .approvedQty(BigDecimalUtils.qtyScale(itemReq.quantity()))
                .unitPrice(BigDecimalUtils.moneyScale(price))
                .unit(p.getUnit())
                .build());
        }

        order.setItems(items);
        return mapToResponse(orderRepository.save(order));
    }

    @Transactional
    public SalesOrderResponse submitOrder(Long id, User actor) {
        SalesOrder order = orderRepository.findById(id)
            .orElseThrow(() -> AppException.notFound("Order not found: " + id));

        if (!"DRAFT".equalsIgnoreCase(order.getStatus())) {
            throw AppException.badRequest("Only DRAFT orders can be submitted. Current: " + order.getStatus());
        }

        order.setStatus("SUBMITTED");
        return mapToResponse(orderRepository.save(order));
    }

    @Transactional
    public SalesOrderResponse approveOrder(Long id, OrderApprovalRequest req, Long approverId) {
        // Concurrency-safe: lock order row using PESSIMISTIC_WRITE
        SalesOrder order = orderRepository.findByIdForUpdate(id)
            .orElseThrow(() -> AppException.notFound("Order not found: " + id));

        if (!"SUBMITTED".equalsIgnoreCase(order.getStatus())) {
            throw AppException.badRequest("Order must be SUBMITTED to approve. Current: " + order.getStatus());
        }

        Map<Long, OrderApprovalItem> updateMap = req != null && req.items() != null
            ? req.items().stream().collect(Collectors.toMap(OrderApprovalItem::itemId, it -> it))
            : Map.of();

        boolean anyShortage = false;

        for (SalesOrderItem item : order.getItems()) {
            if (updateMap.containsKey(item.getId())) {
                OrderApprovalItem override = updateMap.get(item.getId());
                if (override.approvedQty() != null) {
                    item.setApprovedQty(BigDecimalUtils.qtyScale(override.approvedQty()));
                }
                if (override.unitPrice() != null) {
                    item.setUnitPrice(BigDecimalUtils.moneyScale(override.unitPrice()));
                }
            }

            // Real-time stock check against append-only finished good balance
            BigDecimal available = inventoryService.getBalance("FINISHED_GOOD", item.getProduct().getId());
            if (available.compareTo(item.getApprovedQty()) < 0) {
                item.setShortageStatus(available.compareTo(BigDecimal.ZERO) > 0 ? "PARTIAL" : "BACKORDER");
                anyShortage = true;
            } else {
                item.setShortageStatus(null);
            }
        }

        order.setApprovedBy(approverId);
        order.setApprovedAt(Instant.now());
        order.setStatus(anyShortage ? "PARTIALLY_FULFILLED" : "APPROVED");

        return mapToResponse(orderRepository.save(order));
    }

    @Transactional
    public SalesOrderResponse rejectOrder(Long id, String reason, Long actorId) {
        SalesOrder order = orderRepository.findById(id)
            .orElseThrow(() -> AppException.notFound("Order not found: " + id));
        order.setStatus("REJECTED");
        order.setRejectionReason(reason);
        return mapToResponse(orderRepository.save(order));
    }

    @Transactional
    public SalesOrderResponse convertToBackorder(Long id) {
        SalesOrder order = orderRepository.findById(id)
            .orElseThrow(() -> AppException.notFound("Order not found: " + id));
        order.setStatus("BACKORDER");
        return mapToResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public SalesOrderResponse getOrder(Long id) {
        SalesOrder o = orderRepository.findById(id)
            .orElseThrow(() -> AppException.notFound("Order not found: " + id));
        return mapToResponse(o);
    }

    @Transactional(readOnly = true)
    public PageResponse<SalesOrderResponse> listOrders(User user, LocalDate from, LocalDate to, Pageable pageable) {
        boolean isSalesmanOnly = user.getRoles().stream()
            .allMatch(r -> r.getName().equalsIgnoreCase("ROLE_SALESMAN"));

        if (isSalesmanOnly) {
            return PageResponse.of(orderRepository.findBySalesmanIdOrderByOrderDateDesc(user.getId(), pageable).map(this::mapToResponse));
        }

        LocalDate start = from != null ? from : LocalDate.now().minusMonths(3);
        LocalDate end = to != null ? to : LocalDate.now();
        return PageResponse.of(orderRepository.findByOrderDateBetweenOrderByOrderDateDesc(start, end, pageable).map(this::mapToResponse));
    }

    public SalesOrderResponse mapToResponse(SalesOrder o) {
        BigDecimal totalTaxable = BigDecimal.ZERO;
        List<OrderItemResponse> itemDtos = new ArrayList<>();

        for (SalesOrderItem item : o.getItems()) {
            BigDecimal qty = item.getApprovedQty() != null ? item.getApprovedQty() : item.getOrderedQty();
            BigDecimal lineTotal = qty.multiply(item.getUnitPrice()).setScale(2, RoundingMode.HALF_UP);
            totalTaxable = totalTaxable.add(lineTotal);

            BigDecimal currentStock = inventoryService.getBalance("FINISHED_GOOD", item.getProduct().getId());

            itemDtos.add(new OrderItemResponse(
                item.getId(),
                item.getProduct().getId(),
                item.getProduct().getSku(),
                item.getProduct().getName(),
                item.getOrderedQty(),
                item.getApprovedQty(),
                item.getUnitPrice(),
                item.getUnit().getSymbol(),
                lineTotal,
                item.getShortageStatus(),
                currentStock
            ));
        }

        return new SalesOrderResponse(
            o.getId(),
            o.getCustomer().getId(),
            o.getCustomer().getName(),
            o.getCustomer().getGstin(),
            o.getCustomer().getStateCode(),
            o.getSalesman().getId(),
            o.getSalesman().getFullName(),
            o.getOrderDate(),
            o.getStatus(),
            o.getRejectionReason(),
            totalTaxable,
            itemDtos,
            o.getCreatedAt()
        );
    }
}
