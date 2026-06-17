package dev.kairo.kairoauctions.economy;

import dev.kairo.kairoauctions.config.CurrencyConfig;
import dev.kairo.kairoauctions.util.NumberUtil;
import java.math.BigDecimal;

public final class MoneyFormatter {
    private final CurrencyConfig config;

    public MoneyFormatter(CurrencyConfig config) {
        this.config = config;
    }

    public String format(String currency, BigDecimal amount) {
        return config.symbol(currency) + NumberUtil.roundCurrency(amount, config.decimals(currency)).toPlainString();
    }
}
