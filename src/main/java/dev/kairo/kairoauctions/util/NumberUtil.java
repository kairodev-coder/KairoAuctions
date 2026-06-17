package dev.kairo.kairoauctions.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

public final class NumberUtil {
    private NumberUtil() {
    }

    public static Optional<BigDecimal> parsePositiveDecimal(String input) {
        try {
            BigDecimal value = new BigDecimal(input);
            if (value.signum() <= 0 || !Double.isFinite(value.doubleValue())) {
                return Optional.empty();
            }
            return Optional.of(value);
        } catch (NumberFormatException exception) {
            return Optional.empty();
        }
    }

    public static BigDecimal roundCurrency(BigDecimal value, int decimals) {
        return value.setScale(decimals, RoundingMode.HALF_UP);
    }
}
