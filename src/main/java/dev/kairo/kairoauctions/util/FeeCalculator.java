package dev.kairo.kairoauctions.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class FeeCalculator {
    private FeeCalculator() {
    }

    public static FeeBreakdown sale(BigDecimal gross, BigDecimal feePercent, BigDecimal taxPercent, int decimals) {
        BigDecimal fee = percent(gross, feePercent, decimals);
        BigDecimal tax = percent(gross, taxPercent, decimals);
        BigDecimal net = gross.subtract(fee).subtract(tax).setScale(decimals, RoundingMode.HALF_UP);
        return new FeeBreakdown(gross.setScale(decimals, RoundingMode.HALF_UP), fee, tax, net);
    }

    public static BigDecimal percent(BigDecimal amount, BigDecimal percent, int decimals) {
        return amount.multiply(percent).divide(BigDecimal.valueOf(100), decimals, RoundingMode.HALF_UP);
    }

    public record FeeBreakdown(BigDecimal gross, BigDecimal fee, BigDecimal tax, BigDecimal sellerNet) {
    }
}
