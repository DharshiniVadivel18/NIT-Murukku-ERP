package com.nitc.murukku.billing;

import com.nitc.murukku.billing.service.GstCalculationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class GstCalculationServiceTest {

    private GstCalculationService gstService;

    @BeforeEach
    void setUp() {
        gstService = new GstCalculationService();
        // Seller company is registered in Tamil Nadu (state code 33)
        ReflectionTestUtils.setField(gstService, "companyStateCode", "33");
    }

    @Test
    @DisplayName("Assert benchmark intra-state tax for Retailer A (Tamil Nadu, 33): taxable ₹7,500, 5% GST = CGST ₹187.50, SGST ₹187.50")
    void testIntraStateGst() {
        boolean interState = gstService.isInterState("33");
        assertFalse(interState, "Tamil Nadu to Tamil Nadu must be intra-state");

        BigDecimal taxable = new BigDecimal("7500.00");
        BigDecimal rate = new BigDecimal("5.00");

        var taxes = gstService.calculateTaxes(taxable, rate, interState);

        assertEquals(new BigDecimal("187.50"), taxes.cgst());
        assertEquals(new BigDecimal("187.50"), taxes.sgst());
        assertEquals(new BigDecimal("0.00"), taxes.igst());
    }

    @Test
    @DisplayName("Assert benchmark inter-state tax for Distributor B (Karnataka, 29): taxable ₹6,000, 5% GST = IGST ₹300.00")
    void testInterStateGst() {
        boolean interState = gstService.isInterState("29");
        assertTrue(interState, "Tamil Nadu to Karnataka must be inter-state");

        BigDecimal taxable = new BigDecimal("6000.00");
        BigDecimal rate = new BigDecimal("5.00");

        var taxes = gstService.calculateTaxes(taxable, rate, interState);

        assertEquals(new BigDecimal("0.00"), taxes.cgst());
        assertEquals(new BigDecimal("0.00"), taxes.sgst());
        assertEquals(new BigDecimal("300.00"), taxes.igst());
    }
}
