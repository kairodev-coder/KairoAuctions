package dev.kairo.kairoauctions.economy;

import java.math.BigDecimal;
import org.bukkit.OfflinePlayer;

public final class VaultCurrencyProvider implements CurrencyProvider, EconomyService {
    private final Object economy;

    public VaultCurrencyProvider(Object economy) {
        this.economy = economy;
    }

    @Override
    public String id() {
        return "vault";
    }

    @Override
    public boolean available() {
        return economy != null;
    }

    @Override
    public BigDecimal balance(OfflinePlayer player) {
        return BigDecimal.valueOf((double) invoke("getBalance", new Class<?>[] {OfflinePlayer.class}, player));
    }

    @Override
    public boolean has(OfflinePlayer player, BigDecimal amount) {
        return (boolean) invoke("has", new Class<?>[] {OfflinePlayer.class, double.class}, player, amount.doubleValue());
    }

    @Override
    public boolean withdraw(OfflinePlayer player, BigDecimal amount) {
        return transactionSuccess(invoke("withdrawPlayer", new Class<?>[] {OfflinePlayer.class, double.class}, player, amount.doubleValue()));
    }

    @Override
    public boolean deposit(OfflinePlayer player, BigDecimal amount) {
        return transactionSuccess(invoke("depositPlayer", new Class<?>[] {OfflinePlayer.class, double.class}, player, amount.doubleValue()));
    }

    private Object invoke(String name, Class<?>[] parameterTypes, Object... args) {
        try {
            return economy.getClass().getMethod(name, parameterTypes).invoke(economy, args);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Vault economy call failed", exception);
        }
    }

    private boolean transactionSuccess(Object response) {
        try {
            return (boolean) response.getClass().getMethod("transactionSuccess").invoke(response);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Vault economy response could not be read", exception);
        }
    }
}
