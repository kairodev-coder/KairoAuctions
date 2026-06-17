package dev.kairo.kairoauctions.util;

import java.util.concurrent.Executor;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public final class SchedulerAdapter implements AutoCloseable {
    private final Plugin plugin;

    public SchedulerAdapter(Plugin plugin) {
        this.plugin = plugin;
    }

    public void runSync(Runnable runnable) {
        if (Bukkit.isPrimaryThread()) {
            runnable.run();
        } else {
            Bukkit.getScheduler().runTask(plugin, runnable);
        }
    }

    public void runAsync(Runnable runnable) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, runnable);
    }

    public Executor syncExecutor() {
        return this::runSync;
    }

    @Override
    public void close() {
        Bukkit.getScheduler().cancelTasks(plugin);
    }
}
