package dev.kairo.kairoauctions.config;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.plugin.java.JavaPlugin;

public final class ConfigManager {
    private final JavaPlugin plugin;
    private final Map<String, ConfigFile> files = new ConcurrentHashMap<>();
    private MainConfig mainConfig;
    private MessageConfig messageConfig;
    private GuiConfig guiConfig;
    private CategoryConfig categoryConfig;
    private CurrencyConfig currencyConfig;
    private RuleConfig ruleConfig;
    private DatabaseConfig databaseConfig;

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void loadAll() {
        file("config.yml").load();
        file("messages.yml").load();
        file("guis.yml").load();
        file("categories.yml").load();
        file("currencies.yml").load();
        file("rules.yml").load();
        file("database.yml").load();
        this.mainConfig = new MainConfig(file("config.yml").yaml());
        this.messageConfig = new MessageConfig(file("messages.yml").yaml());
        this.guiConfig = new GuiConfig(file("guis.yml").yaml());
        this.categoryConfig = new CategoryConfig(file("categories.yml").yaml());
        this.currencyConfig = new CurrencyConfig(file("currencies.yml").yaml());
        this.ruleConfig = new RuleConfig(file("rules.yml").yaml());
        this.databaseConfig = new DatabaseConfig(plugin, file("database.yml").yaml());
    }

    public ConfigFile file(String name) {
        return files.computeIfAbsent(name, value -> new ConfigFile(plugin, value));
    }

    public MainConfig mainConfig() {
        return mainConfig;
    }

    public MessageConfig messageConfig() {
        return messageConfig;
    }

    public GuiConfig guiConfig() {
        return guiConfig;
    }

    public CategoryConfig categoryConfig() {
        return categoryConfig;
    }

    public CurrencyConfig currencyConfig() {
        return currencyConfig;
    }

    public RuleConfig ruleConfig() {
        return ruleConfig;
    }

    public DatabaseConfig databaseConfig() {
        return databaseConfig;
    }
}
