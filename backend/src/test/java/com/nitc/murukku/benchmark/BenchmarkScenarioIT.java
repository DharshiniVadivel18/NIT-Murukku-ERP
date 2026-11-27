package com.nitc.murukku.benchmark;

import com.nitc.murukku.billing.dto.InvoiceRequest;
import com.nitc.murukku.billing.dto.InvoiceResponse;
import com.nitc.murukku.billing.service.InvoiceService;
import com.nitc.murukku.inventory.service.InventoryService;
import com.nitc.murukku.payments.dto.AllocationRequest;
import com.nitc.murukku.payments.dto.OutstandingResponse;
import com.nitc.murukku.payments.dto.PaymentRequest;
import com.nitc.murukku.payments.service.PaymentService;
import com.nitc.murukku.production.dto.ConsumptionEntry;
import com.nitc.murukku.production.dto.ProductionCompleteRequest;
import com.nitc.murukku.production.dto.ProductionRunRequest;
import com.nitc.murukku.production.dto.ProductionRunResponse;
import com.nitc.murukku.production.service.ProductionService;
import com.nitc.murukku.purchase.dto.PurchaseItemRequest;
import com.nitc.murukku.purchase.dto.PurchaseRequest;
import com.nitc.murukku.purchase.dto.PurchaseResponse;
import com.nitc.murukku.purchase.service.PurchaseService;
import com.nitc.murukku.sales.dto.OrderItemRequest;
import com.nitc.murukku.sales.dto.SalesOrderRequest;
import com.nitc.murukku.sales.dto.SalesOrderResponse;
import com.nitc.murukku.sales.service.SalesOrderService;
import com.nitc.murukku.auth.entity.User;
import com.nitc.murukku.auth.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("dev")
@Transactional
class BenchmarkScenarioIT {

    @Autowired
    private PurchaseService purchaseService;

    @Autowired
    private ProductionService productionService;

    @Autowired
    private SalesOrderService salesOrderService;

    @Autowired
    private InvoiceService invoiceService;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("Execute full mandatory benchmark scenario from prompt and assert all 11 exact values")
    void testFullBenchmarkScenario() {
        User admin = userRepository.findByUsername("factory_admin").orElseThrow();
        User salesmanA = userRepository.findByUsername("salesman_a").orElseThrow();
        User salesmanB = userRepository.findByUsername("salesman_b").orElseThrow();

        // 1. Initial Stock check (from V099 seed)
        // Flour 100 kg, Oil 30 L, Spice 5 kg, Pouches 500, Cartons 30, Murukku 50 pkts
        assertEquals(new BigDecimal("100.000"), inventoryService.getBalance("RAW_MATERIAL", 1L));
        assertEquals(new BigDecimal("30.000"), inventoryService.getBalance("RAW_MATERIAL", 2L));
        assertEquals(new BigDecimal("5.000"), inventoryService.getBalance("RAW_MATERIAL", 3L));
        assertEquals(new BigDecimal("500.000"), inventoryService.getBalance("PACKAGING", 4L));
        assertEquals(new BigDecimal("30.000"), inventoryService.getBalance("PACKAGING", 5L));
        assertEquals(new BigDecimal("50.000"), inventoryService.getBalance("FINISHED_GOOD", 1L));

        // Step 1: Purchase 60 kg flour @ ₹45/kg
        PurchaseRequest purReq = new PurchaseRequest(
            1L, LocalDate.now(), "PUR-001",
            List.of(new PurchaseItemRequest("RAW_MATERIAL", 1L, 1L, new BigDecimal("60.000"), new BigDecimal("45.0000")))
        );
        PurchaseResponse purRes = purchaseService.createPurchase(purReq, admin.getId());
        purchaseService.receivePurchase(purRes.id(), admin.getId());

        // Stock after purchase: 100 + 60 = 160 kg
        assertEquals(new BigDecimal("160.000"), inventoryService.getBalance("RAW_MATERIAL", 1L));

        // Step 2 & 3: Start 1 production run & complete with benchmark actual consumption
        ProductionRunResponse run = productionService.startRun(
            new ProductionRunRequest(1L, LocalDate.now(), 1), admin.getId()
        );

        ProductionCompleteRequest compReq = new ProductionCompleteRequest(
            new BigDecimal("188.000"), // 188 good packets
            BigDecimal.ZERO,
            new BigDecimal("1200.00"), // ₹1200 labour
            new BigDecimal("600.00"),  // ₹600 gas/power
            List.of(
                new ConsumptionEntry("RAW_MATERIAL", 1L, new BigDecimal("40.000")),  // Flour 40 kg
                new ConsumptionEntry("RAW_MATERIAL", 2L, new BigDecimal("10.500")),  // Oil 10.5 L
                new ConsumptionEntry("RAW_MATERIAL", 3L, new BigDecimal("1.200")),   // Spice 1.2 kg
                new ConsumptionEntry("PACKAGING", 4L, new BigDecimal("194.000")),    // 194 Pouches (188+6)
                new ConsumptionEntry("PACKAGING", 5L, new BigDecimal("9.000"))       // 9 Cartons
            )
        );
        ProductionRunResponse compRes = productionService.completeRun(run.id(), compReq, admin.getId());

        // Assert Step 4 results:
        // Expected results: flour 120 kg; oil 19.5 L; pouches 306; cartons 21; FG after production 238
        assertEquals(new BigDecimal("120.000"), inventoryService.getBalance("RAW_MATERIAL", 1L), "Flour must be 120 kg");
        assertEquals(new BigDecimal("19.500"), inventoryService.getBalance("RAW_MATERIAL", 2L), "Oil must be 19.5 L");
        assertEquals(new BigDecimal("306.000"), inventoryService.getBalance("PACKAGING", 4L), "Pouches must be 306");
        assertEquals(new BigDecimal("21.000"), inventoryService.getBalance("PACKAGING", 5L), "Cartons must be 21");
        assertEquals(new BigDecimal("238.000"), inventoryService.getBalance("FINISHED_GOOD", 1L), "FG after production must be 238 pkts (50+188)");

        // Assert Variances: Yield -6% (flagged), Oil +5% (flagged)
        assertEquals(new BigDecimal("-6.0000"), compRes.yieldPct());
        assertTrue(compRes.isYieldFlagged(), "Yield -6% must be flagged (>3%)");

        var oilCons = compRes.consumption().stream().filter(c -> c.itemId() == 2L).findFirst().orElseThrow();
        assertEquals(new BigDecimal("5.0000"), oilCons.variancePct());
        assertTrue(oilCons.isFlagged(), "Oil variance +5% must be flagged (>3%)");

        // Step 5: Salesman A: order of 150 packets for Retailer A (Tamil Nadu, cust id 1)
        SalesOrderRequest soAReq = new SalesOrderRequest(
            1L, LocalDate.now(), "SO-BENCH-001",
            List.of(new OrderItemRequest(1L, new BigDecimal("150.000"), new BigDecimal("50.00")))
        );
        SalesOrderResponse orderA = salesOrderService.createOrder(soAReq, salesmanA);
        salesOrderService.submitOrder(orderA.id(), salesmanA);

        // Step 6: Admin approves, invoices, dispatches
        salesOrderService.approveOrder(orderA.id(), null, admin.getId());

        InvoiceResponse invA = invoiceService.generateInvoice(
            new InvoiceRequest(orderA.id(), LocalDate.now(), "INV-BENCH-001"), admin.getId()
        );

        // Assert Invoice A taxes: taxable ₹7,500; CGST ₹187.50; SGST ₹187.50; invoice total ₹7,875
        assertEquals(new BigDecimal("7500.00"), invA.taxableAmount(), "Taxable must be ₹7,500");
        assertEquals(new BigDecimal("187.50"), invA.cgstAmount(), "CGST must be ₹187.50");
        assertEquals(new BigDecimal("187.50"), invA.sgstAmount(), "SGST must be ₹187.50");
        assertEquals(new BigDecimal("0.00"), invA.igstAmount(), "IGST must be ₹0.00");
        assertEquals(new BigDecimal("7875.00"), invA.totalAmount(), "Invoice total must be ₹7,875");

        // Dispatch Invoice A
        invoiceService.dispatchInvoice(invA.id(), admin.getId());

        // FG after dispatch: 238 - 150 = 88
        assertEquals(new BigDecimal("88.000"), inventoryService.getBalance("FINISHED_GOOD", 1L), "FG after dispatch must be 88 pkts");

        // Step 7 & 8: Salesman B order of 120 packets for Distributor B (Karnataka, cust id 2)
        SalesOrderRequest soBReq = new SalesOrderRequest(
            2L, LocalDate.now(), "SO-BENCH-002",
            List.of(new OrderItemRequest(1L, new BigDecimal("120.000"), new BigDecimal("50.00")))
        );
        SalesOrderResponse orderB = salesOrderService.createOrder(soBReq, salesmanB);
        salesOrderService.submitOrder(orderB.id(), salesmanB);
        SalesOrderResponse appB = salesOrderService.approveOrder(orderB.id(), null, admin.getId());

        // System shows 32 packet shortage (120 - 88 available)
        assertEquals("PARTIALLY_FULFILLED", appB.status());
        var shortageItem = appB.items().get(0);
        assertEquals("PARTIAL", shortageItem.shortageStatus());
        assertEquals(new BigDecimal("88.000"), shortageItem.availableStock(), "Available stock must be 88");

        // Step 9: Record ₹4,000 payment from Retailer A
        paymentService.recordPayment(new PaymentRequest(
            1L, LocalDate.now(), new BigDecimal("4000.00"), "NEFT", "UTR-4000", "PAY-BENCH-001",
            List.of(new AllocationRequest(invA.id(), new BigDecimal("4000.00")))
        ), admin.getId());

        // Retailer A outstanding: 7,875 - 4,000 = 3,875
        List<OutstandingResponse> outA = paymentService.getCustomerOutstanding(1L);
        assertEquals(1, outA.size());
        assertEquals(new BigDecimal("3875.00"), outA.get(0).outstandingAmount(), "Outstanding must be ₹3,875");

        System.out.println("ALL 11 MANDATORY BENCHMARK VALUES VERIFIED & ASSERTED EXACTLY!");
    }
}
