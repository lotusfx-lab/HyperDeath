package dev.hyperdeath.bukkit;

import dev.hyperdeath.bukkit.command.HyperDeathCommand;
import dev.hyperdeath.bukkit.listener.DeathListener;
import dev.hyperdeath.bukkit.packet.PacketEventsHook;
import dev.hyperdeath.bukkit.platform.BukkitPlatform;
import dev.hyperdeath.common.HyperDeathCore;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class HyperDeathBukkitPlugin extends JavaPlugin {

    private HyperDeathCore core;
    private BukkitPlatform platform;
    private LanguageManager languageManager;
    private MessageService messageService;
    private PlayerSettingsStore playerSettings;
    private PacketEventsHook packetEventsHook;

    @Override
    public void onEnable() {
        this.platform = new BukkitPlatform(this);
        this.core = new HyperDeathCore(platform);
        this.core.load();

        this.languageManager = new LanguageManager(this);
        this.languageManager.load(core.getConfig().getLanguage());

        this.playerSettings = new PlayerSettingsStore(this);
        this.playerSettings.load();

        this.messageService = new MessageService(this);

        Bukkit.getPluginManager().registerEvents(new DeathListener(this, core), this);

        if (getCommand("hyperdeath") != null) {
            HyperDeathCommand command = new HyperDeathCommand(this);
            getCommand("hyperdeath").setExecutor(command);
            getCommand("hyperdeath").setTabCompleter(command);
        }

        // PacketEvents hook (optional)
        if (core.getConfig().isUsePackets() && isPacketEventsPresent()) {
            try {
                this.packetEventsHook = new PacketEventsHook(this);
                this.packetEventsHook.register();
                getLogger().info("PacketEvents hook: enabled.");
            } catch (Throwable t) {
                getLogger().warning("PacketEvents hook failed to initialize: " + t.getMessage());
                this.packetEventsHook = null;
            }
        } else {
            getLogger().info("PacketEvents hook: " + (isPacketEventsPresent() ? "disabled by config" : "not detected (Bukkit-only fallback)"));
        }

        getLogger().info("HyperDeath enabled. Platform: " + platform.getPlatformName()
                + " | Server: " + platform.getServerVersion()
                + " | Mode: " + core.getConfig().getDeathMode()
                + " | Lang: " + languageManager.getLanguage()
                + " | PAPI: " + messageService.isPlaceholderApi());
    }

    @Override
    public void onDisable() {
        if (packetEventsHook != null) {
            try { packetEventsHook.unregister(); } catch (Throwable ignored) {}
        }
        if (playerSettings != null) {
            try { playerSettings.save(); } catch (Throwable ignored) {}
        }
        if (messageService != null) {
            try { messageService.close(); } catch (Throwable ignored) {}
        }
        getLogger().info("HyperDeath disabled.");
    }

    public void reloadAll() {
        core.reload();
        languageManager.load(core.getConfig().getLanguage());
        playerSettings.load();
    }

    public HyperDeathCore getCore() { return core; }
    public BukkitPlatform getPlatformAdapter() { return platform; }
    public LanguageManager getLanguageManager() { return languageManager; }
    public MessageService getMessageService() { return messageService; }
    public PlayerSettingsStore getPlayerSettings() { return playerSettings; }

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
