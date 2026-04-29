package com.posapp.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class CurrencyUtil {

    // A reusable US dollar formatter (e.g. 9.5 → "$9.50")
    private static final NumberFormat CURRENCY_FORMAT = 
        NumberFormat.getCurrencyInstance(Locale.US);

    // Formats a BigDecimal amount as a currency string (e.g. "$10.00")
    // Returns "$0.00" if the amount is null
    public static String format(BigDecimal amount) {
        if (amount == null) {
            return "$0.00";
        }
        return CURRENCY_FORMAT.format(amount);
    }

    // Formats a double amount as a currency string (e.g. "$9.99")
    public static String format(double amount) {
        return CURRENCY_FORMAT.format(amount);
    }

    // Converts a String into a BigDecimal (e.g. "9.99" → 9.99)
    // Returns 0 if the string is not a valid number
    public static BigDecimal parse(String value) {
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
}