package com.mehraab.ecommerce.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Money helpers. All PKR amounts use scale 2 and HALF_UP rounding (NUMERIC(12,2) in the database). */
public final class MoneyUtil {

    public static final int SCALE = 2;
    public static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
    public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(SCALE);

    private MoneyUtil() {
    }

    public static BigDecimal scale(BigDecimal value) {
        return value.setScale(SCALE, ROUNDING);
    }

    public static BigDecimal percentOf(BigDecimal amount, BigDecimal percent) {
        return scale(amount.multiply(percent).divide(BigDecimal.valueOf(100), 6, ROUNDING));
    }

    public static BigDecimal lineTotal(BigDecimal unitPrice, int quantity) {
        return scale(unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }
}
