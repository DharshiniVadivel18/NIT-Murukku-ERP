package com.nitc.murukku.common.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class BigDecimalUtils {
    public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    public static final BigDecimal ONE_HUNDRED = new BigDecimal("100.00");

    private BigDecimalUtils() {}

    public static BigDecimal moneyScale(BigDecimal val) {
        if (val == null) return ZERO;
        return val.setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal qtyScale(BigDecimal val) {
        if (val == null) return BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
        return val.setScale(3, RoundingMode.HALF_UP);
    }

    public static BigDecimal rateScale(BigDecimal val) {
        if (val == null) return BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        return val.setScale(4, RoundingMode.HALF_UP);
    }

    public static BigDecimal pct(BigDecimal numerator, BigDecimal denominator) {
        if (denominator == null || denominator.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP);
        }
        return numerator.multiply(ONE_HUNDRED)
                .divide(denominator, 4, RoundingMode.HALF_UP);
    }
}
