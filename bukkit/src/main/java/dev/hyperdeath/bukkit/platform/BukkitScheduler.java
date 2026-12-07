package dev.hyperdeath.bukkit.platform;

import dev.hyperdeath.common.platform.PlatformScheduler;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class BukkitScheduler implements PlatformScheduler {

    private final JavaPlugin plugin;

    public BukkitScheduler(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void runLater(Runnable task, long delayTicks) {
        if (delayTicks <= 0) {
            runNow(task);
            return;
        }
        Bukkit.getScheduler().runTaskLater(plugin, task, delayTicks);
    }

    @Override
    public void runNow(Runnable task) {
        // Use main thread for Bukkit API safety.
        if (Bukkit.isPrimaryThread()) {
            task.run();
        } else {
            Bukkit.getScheduler().runTask(plugin, task);
        }
    }
}
