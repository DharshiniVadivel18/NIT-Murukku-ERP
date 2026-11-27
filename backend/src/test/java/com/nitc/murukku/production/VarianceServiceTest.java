package com.nitc.murukku.production;

import com.nitc.murukku.production.service.VarianceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class VarianceServiceTest {

    private VarianceService varianceService;

    @BeforeEach
    void setUp() {
        varianceService = new VarianceService();
    }

    @Test
    @DisplayName("Assert benchmark oil variance: actual 10.5L vs standard 10L = +5% (FLAGGED > 3%)")
    void testOilVariance() {
        BigDecimal standard = new BigDecimal("10.000");
        BigDecimal actual = new BigDecimal("10.500");

        BigDecimal varPct = varianceService.computeVariancePct(actual, standard);
        assertEquals(new BigDecimal("5.0000"), varPct);

        boolean flagged = varianceService.isFlagged(varPct, new BigDecimal("3.00"));
        assertTrue(flagged, "Oil variance of +5% must be flagged (>3%)");
    }

    @Test
    @DisplayName("Assert benchmark flour variance: actual 40kg vs standard 40kg = 0% (NOT flagged)")
    void testFlourVariance() {
        BigDecimal standard = new BigDecimal("40.000");
        BigDecimal actual = new BigDecimal("40.000");

        BigDecimal varPct = varianceService.computeVariancePct(actual, standard);
        assertEquals(new BigDecimal("0.0000"), varPct);

        boolean flagged = varianceService.isFlagged(varPct, new BigDecimal("3.00"));
        assertFalse(flagged, "Flour variance of 0% must not be flagged");
    }

    @Test
    @DisplayName("Assert benchmark yield variance: good 188 vs planned 200 = -6% (FLAGGED > 3%)")
    void testYieldVariance() {
        BigDecimal planned = new BigDecimal("200.000");
        BigDecimal good = new BigDecimal("188.000");

        BigDecimal yieldPct = varianceService.computeYieldPct(good, planned);
        assertEquals(new BigDecimal("-6.0000"), yieldPct);

        boolean flagged = varianceService.isFlagged(yieldPct, new BigDecimal("3.00"));
        assertTrue(flagged, "Yield variance of -6% must be flagged (>3%)");
    }
}
