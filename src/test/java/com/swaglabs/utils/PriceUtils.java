package com.swaglabs.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class PriceUtils {

    public static final BigDecimal TAX_RATE = new BigDecimal("0.08");

    private PriceUtils() {
    }

    public static BigDecimal parse(String text) {
        int index = text.indexOf('$');
        if (index < 0) {
            throw new IllegalArgumentException("No price found in: " + text);
        }
        return new BigDecimal(text.substring(index + 1).trim());
    }

    public static BigDecimal taxFor(BigDecimal subtotal) {
        return subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
    }
}