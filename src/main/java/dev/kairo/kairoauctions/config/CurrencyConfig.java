package dev.kairo.kairoauctions.config;

import java.math.BigDecimal;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

public final class CurrencyConfig {
    private final FileConfiguration config;

    public CurrencyConfig(FileConfiguration config) {
        this.config = config;
    }

    public String symbol(String id) {
        return section(id).getString("symbol", "$");
    }

    public int decimals(String id) {
        return section(id).getInt("decimal-places", 2);
    }

    public BigDecimal minimum(String id) {
        return new BigDecimal(section(id).getString("minimum", "0.01"));
    }

    public BigDecimal maximum(String id) {
        return new BigDecimal(section(id).getString("maximum", "1000000000.00"));
    }

    private ConfigurationSection section(String id) {
        ConfigurationSection section = config.getConfigurationSection("currencies." + id);
        if (section == null) {
            throw new IllegalArgumentException("Currency not configured: " + id);
        }
        return section;
    }
}
