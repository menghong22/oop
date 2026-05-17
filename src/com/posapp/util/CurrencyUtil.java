package com.posapp.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utility class for all currency/money operations.
 * 
 * WHY THIS EXISTS:
 * Money must be EXACT. Using double or float for currency causes
 * rounding errors that make accountants very angry.
 * 
 * Example of the problem:
 *   double price = 0.10;
 *   double total = price * 3;  // You'd expect 0.30
 *   System.out.println(total); // Actually prints: 0.30000000000000004
 * 
 * BigDecimal solves this by storing numbers as exact decimal values.
 * 
 * RULES FOR THIS PROJECT:
 * 1. All prices, totals, taxes use BigDecimal
 * 2. BigDecimal objects are created from STRINGS: new BigDecimal("2.50")
 *    (NEVER from doubles: new BigDecimal(2.50) ← BAD!)
 * 3. Use CurrencyUtil.format() for display
 * 4. Use CurrencyUtil.parse() for input
 */
public class CurrencyUtil {
    
    // US Dollar format: $1,234.56
    private static final NumberFormat CURRENCY_FORMAT = 
            NumberFormat.getCurrencyInstance(Locale.US);
    
    // Plain decimal format for calculations: 1234.56
    private static final DecimalFormat DECIMAL_FORMAT = 
            new DecimalFormat("#,##0.00");
    
    // Tax rate: 10% (multiply subtotal by this to get tax)
    public static final BigDecimal TAX_RATE = new BigDecimal("0.10");
    
    /**
     * Formats a BigDecimal as US currency string.
     * 
     * Examples:
     *   format(new BigDecimal("2.50"))   → "$2.50"
     *   format(new BigDecimal("0"))      → "$0.00"
     *   format(new BigDecimal("1234.5")) → "$1,234.50"
     * 
     * @param amount The amount to format
     * @return Formatted currency string with $ sign
     */
    public static String format(BigDecimal amount) {
        if (amount == null) {
            return "$0.00";
        }
        return CURRENCY_FORMAT.format(amount);
    }
    
    /**
     * Formats a BigDecimal as plain number without $ sign.
     * Useful for table displays where the column already says "Price".
     * 
     * @param amount The amount to format
     * @return Formatted number string like "1,234.50"
     */
    public static String formatPlain(BigDecimal amount) {
        if (amount == null) {
            return "0.00";
        }
        return DECIMAL_FORMAT.format(amount);
    }
    
    /**
     * Parses a string into BigDecimal.
     * Handles user input with or without $ sign.
     * 
     * Examples:
     *   parse("$2.50")  → BigDecimal("2.50")
     *   parse("2.50")   → BigDecimal("2.50")
     *   parse("abc")    → BigDecimal.ZERO (returns zero on error)
     * 
     * @param amount The string to parse
     * @return BigDecimal value, or ZERO if parsing fails
     */
    public static BigDecimal parse(String amount) {
        if (amount == null || amount.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        try {
            // Remove $ sign and commas, then parse
            String cleaned = amount.replace("$", "")
                                   .replace(",", "")
                                   .trim();
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            System.err.println("Invalid currency input: " + amount);
            return BigDecimal.ZERO;
        }
    }
    
    /**
     * Creates a BigDecimal from a string safely.
     * Use this instead of new BigDecimal() to handle nulls.
     * 
     * @param value The string value (e.g., "2.50")
     * @return BigDecimal, or ZERO if null/empty
     */
    public static BigDecimal fromString(String value) {
        if (value == null || value.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(value.trim());
    }
    
    /**
     * Multiplies two BigDecimals and rounds to 2 decimal places.
     * Used for: quantity × unit_price = line_total
     * 
     * Example: multiply(new BigDecimal("2"), new BigDecimal("2.50"))
     *          → BigDecimal("5.00")
     * 
     * @param a First number (e.g., quantity)
     * @param b Second number (e.g., unit price)
     * @return a × b, rounded to 2 decimal places
     */
    public static BigDecimal multiply(BigDecimal a, BigDecimal b) {
        return a.multiply(b).setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Calculates tax on a subtotal.
     * 
     * Example: calculateTax(new BigDecimal("100.00"))
     *          → BigDecimal("10.00")
     * 
     * @param subtotal The pre-tax amount
     * @return Tax amount, rounded to 2 decimal places
     */
    public static BigDecimal calculateTax(BigDecimal subtotal) {
        return subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
    }
    
    /**
     * Calculates change from a payment.
     * 
     * Example: calculateChange(new BigDecimal("10.00"), new BigDecimal("7.15"))
     *          → BigDecimal("2.85")
     * 
     * @param amountPaid What the customer gave
     * @param total      What they owe
     * @return Change to give back (never negative)
     */
    public static BigDecimal calculateChange(BigDecimal amountPaid, BigDecimal total) {
        BigDecimal change = amountPaid.subtract(total);
        if (change.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO; // Customer didn't pay enough
        }
        return change.setScale(2, RoundingMode.HALF_UP);
    }
}