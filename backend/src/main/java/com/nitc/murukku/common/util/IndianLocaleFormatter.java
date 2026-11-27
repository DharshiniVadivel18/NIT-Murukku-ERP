package com.nitc.murukku.common.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class IndianLocaleFormatter {
    private static final Locale INDIA_LOCALE = new Locale("en", "IN");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private IndianLocaleFormatter() {}

    public static String formatMoney(BigDecimal amount) {
        if (amount == null) return "₹0.00";
        NumberFormat nf = NumberFormat.getCurrencyInstance(INDIA_LOCALE);
        return nf.format(amount);
    }

    public static String formatDate(LocalDate date) {
        if (date == null) return "";
        return date.format(DATE_FMT);
    }

    public static String formatQty(BigDecimal qty, String unit) {
        if (qty == null) return "0 " + (unit != null ? unit : "");
        return BigDecimalUtils.qtyScale(qty).toPlainString() + " " + (unit != null ? unit : "");
    }

    public static String amountInWords(BigDecimal amount) {
        if (amount == null) return "Zero Rupees Only";
        long rupees = amount.longValue();
        int paise = amount.remainder(BigDecimal.ONE).multiply(new BigDecimal(100)).intValue();

        String res = convertNumber(rupees) + " Rupees";
        if (paise > 0) {
            res += " and " + convertNumber(paise) + " Paise";
        }
        return res + " Only";
    }

    private static final String[] units = {
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
        "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"
    };

    private static final String[] tens = {
        "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"
    };

    private static String convertNumber(long n) {
        if (n == 0) return "Zero";
        if (n < 0) return "Minus " + convertNumber(-n);

        if (n < 20) return units[(int) n];
        if (n < 100) return tens[(int) n / 10] + ((n % 10 != 0) ? " " + units[(int) n % 10] : "");
        if (n < 1000) return units[(int) n / 100] + " Hundred" + ((n % 100 != 0) ? " " + convertNumber(n % 100) : "");
        if (n < 100000) return convertNumber(n / 1000) + " Thousand" + ((n % 1000 != 0) ? " " + convertNumber(n % 1000) : "");
        if (n < 10000000) return convertNumber(n / 100000) + " Lakh" + ((n % 100000 != 0) ? " " + convertNumber(n % 100000) : "");
        return convertNumber(n / 10000000) + " Crore" + ((n % 10000000 != 0) ? " " + convertNumber(n % 10000000) : "");
    }
}
