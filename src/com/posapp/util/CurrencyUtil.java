package com.posapp.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

public class CurrencyUtil {
    
    private static final NumberFormat CURRENCY_FORMAT = 
            NumberFormat.getCurrencyInstance(Locale.US);
    
    private static final DecimalFormat DECIMAL_FORMAT = 
            new DecimalFormat("#,##0.00");
    
    public static final BigDecimal TAX_RATE = new BigDecimal("0.10");
    
    public static String format(BigDecimal amount) {
        if (amount == null) {
            return "$0.00";
        }
        return CURRENCY_FORMAT.format(amount);
    }
    
    public static String formatPlain(BigDecimal amount) {
        if (amount == null) {
            return "0.00";
        }
        return DECIMAL_FORMAT.format(amount);
    }
    
    public static BigDecimal parse(String amount) {
        if (amount == null || amount.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        try {
            String cleaned = amount.replace("$", "")
                                   .replace(",", "")
                                   .trim();
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            System.err.println("Invalid currency input: " + amount);
            return BigDecimal.ZERO;
        }
    }
    
    public static BigDecimal fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(value.trim());
    }
    
    public static BigDecimal multiply(BigDecimal a, BigDecimal b) {
        return a.multiply(b).setScale(2, RoundingMode.HALF_UP);
    }
    
    public static BigDecimal calculateTax(BigDecimal subtotal) {
        return subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
    }
    
    public static BigDecimal calculateChange(BigDecimal amountPaid, BigDecimal total) {
        BigDecimal change = amountPaid.subtract(total);
        if (change.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        return change.setScale(2, RoundingMode.HALF_UP);
    }
}