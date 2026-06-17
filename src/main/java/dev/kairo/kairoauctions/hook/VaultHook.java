package dev.kairo.kairoauctions.hook;

import dev.kairo.kairoauctions.economy.VaultCurrencyProvider;
import java.util.Optional;
import org.bukkit.plugin.java.JavaPlugin;

public final class VaultHook {
    private final JavaPlugin plugin;

    public VaultHook(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public Optional<VaultCurrencyProvider> provider() {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null) {
            plugin.getLogger().warning("Vault is required for economy actions.");
            return Optional.empty();
        }
        try {
            Class<?> economyClass = Class.forName("net.milkbowl.vault.economy.Economy");
            Object registration = plugin.getServer().getServicesManager().getRegistration(economyClass);
            if (registration == null) {
                plugin.getLogger().warning("Vault is installed, but no economy provider is registered.");
                return Optional.empty();
            }
            Object provider = registration.getClass().getMethod("getProvider").invoke(registration);
            if (provider == null) {
                plugin.getLogger().warning("Vault is installed, but no economy provider is registered.");
                return Optional.empty();
            }
            return Optional.of(new VaultCurrencyProvider(provider));
        } catch (ReflectiveOperationException exception) {
            plugin.getLogger().warning("Vault economy classes are unavailable.");
            return Optional.empty();
        }
    }
}
