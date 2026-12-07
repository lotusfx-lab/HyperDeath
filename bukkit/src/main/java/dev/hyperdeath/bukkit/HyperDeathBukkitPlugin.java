package dev.hyperdeath.bukkit;

import dev.hyperdeath.bukkit.command.HyperDeathCommand;
import dev.hyperdeath.bukkit.listener.DeathListener;
import dev.hyperdeath.bukkit.platform.BukkitPlatform;
import dev.hyperdeath.common.HyperDeathCore;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class HyperDeathBukkitPlugin extends JavaPlugin {

    private HyperDeathCore core;
    private BukkitPlatform platform;

    @Override
    public void onEnable() {
        this.platform = new BukkitPlatform(this);
        this.core = new HyperDeathCore(platform);
        this.core.load();

        Bukkit.getPluginManager().registerEvents(new DeathListener(this, core), this);

        if (getCommand("hyperdeath") != null) {
            HyperDeathCommand command = new HyperDeathCommand(core);
            getCommand("hyperdeath").setExecutor(command);
            getCommand("hyperdeath").setTabCompleter(command);
        }

        getLogger().info("HyperDeath enabled. Platform: " + platform.getPlatformName()
                + " | Server: " + platform.getServerVersion()
                + " | Mode: " + core.getConfig().getDeathMode());
        getLogger().info("PacketEvents hook: " + (isPacketEventsPresent() ? "detected" : "not detected (using Bukkit-only flow)"));
    }

    @Override
    public void onDisable() {
        getLogger().info("HyperDeath disabled.");
    }

    public HyperDeathCore getCore() {
        return core;
    }

    public BukkitPlatform getPlatformAdapter() {
        return platform;
    }

    public boolean isPacketEventsPresent() {
        try {
            Class.forName("com.github.retrooper.packetevents.PacketEvents");
            return Bukkit.getPluginManager().getPlugin("packetevents") != null
                    || Bukkit.getPluginManager().getPlugin("PacketEvents") != null;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
