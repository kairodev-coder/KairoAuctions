package dev.kairo.kairoauctions.config;

import java.io.File;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public final class DatabaseConfig {
    private final JavaPlugin plugin;
    private final FileConfiguration config;

    public DatabaseConfig(JavaPlugin plugin, FileConfiguration config) {
        this.plugin = plugin;
        this.config = config;
    }

    public String type() {
        return config.getString("type", "sqlite").toLowerCase();
    }

    public String jdbcUrl() {
        if ("mysql".equals(type())) {
            String host = config.getString("mysql.host", "localhost");
            int port = config.getInt("mysql.port", 3306);
            String database = config.getString("mysql.database", "kairoauctions");
            boolean ssl = config.getBoolean("mysql.use-ssl", false);
            return "jdbc:mysql://" + host + ":" + port + "/" + database + "?useSSL=" + ssl + "&characterEncoding=utf8&useUnicode=true";
        }
        String fileName = config.getString("sqlite.file", "auctions.db");
        File file = new File(plugin.getDataFolder(), fileName);
        return "jdbc:sqlite:" + file.getAbsolutePath();
    }

    public String username() {
        return config.getString("mysql.username", "kairoauctions");
    }

    public String password() {
        return config.getString("mysql.password", "");
    }

    public int maximumPoolSize() {
        return config.getInt("pool.maximum-pool-size", 10);
    }

    public int minimumIdle() {
        return config.getInt("pool.minimum-idle", 2);
    }

    public long connectionTimeoutMs() {
        return config.getLong("pool.connection-timeout-ms", 10000L);
    }

    public long idleTimeoutMs() {
        return config.getLong("pool.idle-timeout-ms", 600000L);
    }

    public long maxLifetimeMs() {
        return config.getLong("pool.max-lifetime-ms", 1800000L);
    }

    public boolean runMigrations() {
        return config.getBoolean("migrations.run-on-startup", true);
    }

    public boolean redisEnabled() {
        return config.getBoolean("redis.enabled", false);
    }

    public String redisHost() {
        return config.getString("redis.host", "localhost");
    }

    public int redisPort() {
        return config.getInt("redis.port", 6379);
    }

    public String redisPassword() {
        return config.getString("redis.password", "");
    }

    public String redisChannel() {
        return config.getString("redis.channel", "kairoauctions");
    }
}
