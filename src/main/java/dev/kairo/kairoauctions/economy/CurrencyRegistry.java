package dev.kairo.kairoauctions.economy;

import dev.kairo.kairoauctions.hook.VaultHook;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.OfflinePlayer;

public final class CurrencyRegistry {
    private final Map<String, CurrencyProvider> providers = new ConcurrentHashMap<>();
    private final MoneyFormatter formatter;

    public CurrencyRegistry(VaultHook vaultHook, MoneyFormatter formatter) {
        this.formatter = formatter;
        vaultHook.provider().ifPresent(provider -> providers.put(provider.id(), provider));
    }

    public Optional<CurrencyProvider> provider(String id) {
        return Optional.ofNullable(providers.get(id));
    }

    public boolean available(String id) {
        return provider(id).map(CurrencyProvider::available).orElse(false);
    }

    public boolean withdraw(OfflinePlayer player, String currency, BigDecimal amount) {
        return provider(currency).filter(CurrencyProvider::available).map(provider -> provider.withdraw(player, amount)).orElse(false);
    }

    public boolean deposit(OfflinePlayer player, String currency, BigDecimal amount) {
        return provider(currency).filter(CurrencyProvider::available).map(provider -> provider.deposit(player, amount)).orElse(false);
    }

    public boolean has(OfflinePlayer player, String currency, BigDecimal amount) {
        return provider(currency).filter(CurrencyProvider::available).map(provider -> provider.balance(player).compareTo(amount) >= 0).orElse(false);
    }

    public String format(String currency, BigDecimal amount) {
        return formatter.format(currency, amount);
    }

    public int providerCount() {
        return providers.size();
    }
}
