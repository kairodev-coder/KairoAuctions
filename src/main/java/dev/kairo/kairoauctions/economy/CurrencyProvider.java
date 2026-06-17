package dev.kairo.kairoauctions.economy;

import java.math.BigDecimal;
import java.util.UUID;
import org.bukkit.OfflinePlayer;

public interface CurrencyProvider {
    String id();

    boolean available();

    BigDecimal balance(OfflinePlayer player);

    boolean withdraw(OfflinePlayer player, BigDecimal amount);

    boolean deposit(OfflinePlayer player, BigDecimal amount);

    default boolean withdraw(UUID playerId, BigDecimal amount) {
        return false;
    }
}
