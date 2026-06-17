package dev.kairo.kairoauctions.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class FeeCalculatorTest {
    @Test
    void calculatesFeeTaxAndNet() {
        FeeCalculator.FeeBreakdown breakdown = FeeCalculator.sale(new BigDecimal("100.00"), new BigDecimal("2.5"), new BigDecimal("1.0"), 2);
        assertThat(breakdown.fee()).isEqualByComparingTo("2.50");
        assertThat(breakdown.tax()).isEqualByComparingTo("1.00");
        assertThat(breakdown.sellerNet()).isEqualByComparingTo("96.50");
    }
}
