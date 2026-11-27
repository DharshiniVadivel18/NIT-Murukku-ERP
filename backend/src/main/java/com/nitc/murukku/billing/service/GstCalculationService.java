package com.nitc.murukku.billing.service;

import com.nitc.murukku.common.util.BigDecimalUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class GstCalculationService {
    @Value("${app.company.state-code:33}")
    private String companyStateCode;

    public boolean isInterState(String customerStateCode) {
        if (customerStateCode == null) return false;
        return !companyStateCode.trim().equalsIgnoreCase(customerStateCode.trim());
    }

    public TaxBreakup calculateTaxes(BigDecimal taxableAmount, BigDecimal gstRate, boolean isInterState) {
        if (taxableAmount == null || gstRate == null || gstRate.compareTo(BigDecimal.ZERO) == 0) {
            return new TaxBreakup(BigDecimalUtils.ZERO, BigDecimalUtils.ZERO, BigDecimalUtils.ZERO);
        }

        if (isInterState) {
            // IGST = taxable * gstRate / 100
            BigDecimal igst = taxableAmount.multiply(gstRate)
                .divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
            return new TaxBreakup(BigDecimalUtils.ZERO, BigDecimalUtils.ZERO, igst);
        } else {
            // Intra-state: CGST = SGST = taxable * (gstRate / 2) / 100
            BigDecimal halfRate = gstRate.divide(new BigDecimal(2), 4, RoundingMode.HALF_UP);
            BigDecimal cgst = taxableAmount.multiply(halfRate)
                .divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);
            BigDecimal sgst = cgst; // symmetrical
            return new TaxBreakup(cgst, sgst, BigDecimalUtils.ZERO);
        }
    }

    public record TaxBreakup(BigDecimal cgst, BigDecimal sgst, BigDecimal igst) {}
}
