package com.nitc.murukku.production.service;

import com.nitc.murukku.common.util.BigDecimalUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class VarianceService {
    public static final BigDecimal DEFAULT_THRESHOLD_PCT = new BigDecimal("3.00");

    public BigDecimal computeVariancePct(BigDecimal actual, BigDecimal standard) {
        if (standard == null || standard.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        }
        return actual.subtract(standard)
            .multiply(new BigDecimal(100))
            .divide(standard, 4, RoundingMode.HALF_UP);
    }

    public boolean isFlagged(BigDecimal variancePct, BigDecimal threshold) {
        if (variancePct == null) return false;
        BigDecimal th = threshold != null ? threshold : DEFAULT_THRESHOLD_PCT;
        return variancePct.abs().compareTo(th) > 0;
    }

    public BigDecimal computeYieldPct(BigDecimal goodOutput, BigDecimal plannedOutput) {
        if (plannedOutput == null || plannedOutput.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        }
        return goodOutput.subtract(plannedOutput)
            .multiply(new BigDecimal(100))
            .divide(plannedOutput, 4, RoundingMode.HALF_UP);
    }
}
