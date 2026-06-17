package dev.kairo.kairoauctions.economy;

import java.math.BigDecimal;
import org.bukkit.OfflinePlayer;

public interface EconomyService {
    boolean available();

    boolean has(OfflinePlayer player, BigDecimal amount);

    boolean withdraw(OfflinePlayer player, BigDecimal amount);

    boolean deposit(OfflinePlayer player, BigDecimal amount);
}
