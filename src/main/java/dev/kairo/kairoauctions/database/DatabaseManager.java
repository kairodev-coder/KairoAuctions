package dev.kairo.kairoauctions.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import dev.kairo.kairoauctions.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.bukkit.plugin.java.JavaPlugin;

public final class DatabaseManager implements AutoCloseable {
    private final JavaPlugin plugin;
    private final DatabaseConfig config;
    private final ExecutorService executor = Executors.newFixedThreadPool(4, runnable -> {
        Thread thread = new Thread(runnable, "KairoAuctions-Database");
        thread.setDaemon(true);
        return thread;
    });
    private HikariDataSource dataSource;

    public DatabaseManager(JavaPlugin plugin, DatabaseConfig config) {
        this.plugin = plugin;
        this.config = config;
    }

    public void start() {
        HikariConfig hikari = new HikariConfig();
        hikari.setJdbcUrl(config.jdbcUrl());
        if ("mysql".equals(config.type())) {
            hikari.setUsername(config.username());
            hikari.setPassword(config.password());
        }
        hikari.setMaximumPoolSize(config.maximumPoolSize());
        hikari.setMinimumIdle(config.minimumIdle());
        hikari.setConnectionTimeout(config.connectionTimeoutMs());
        hikari.setIdleTimeout(config.idleTimeoutMs());
        hikari.setMaxLifetime(config.maxLifetimeMs());
        hikari.setPoolName("KairoAuctions");
        this.dataSource = new HikariDataSource(hikari);
    }

    public CompletableFuture<Void> migrate() {
        if (!config.runMigrations()) {
            return CompletableFuture.completedFuture(null);
        }
        return CompletableFuture.runAsync(() -> new MigrationManager(this, databaseType()).migrate(), executor);
    }

    public Connection connection() throws SQLException {
        return dataSource.getConnection();
    }

    public ExecutorService executor() {
        return executor;
    }

    public DatabaseType databaseType() {
        return "mysql".equals(config.type()) ? DatabaseType.MYSQL : DatabaseType.SQLITE;
    }

    @Override
    public void close() {
        if (dataSource != null) {
            dataSource.close();
        }
        executor.shutdown();
        plugin.getLogger().info("KairoAuctions database closed.");
    }
}
