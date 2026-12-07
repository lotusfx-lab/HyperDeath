package dev.hyperdeath.common;

import dev.hyperdeath.common.config.ConfigManager;
import dev.hyperdeath.common.config.HyperDeathConfig;
import dev.hyperdeath.common.platform.HyperDeathPlatform;
import dev.hyperdeath.common.platform.PlatformPlayer;
import dev.hyperdeath.common.util.MessageUtil;

import java.io.IOException;
import java.util.logging.Level;

/**
 * Platform-agnostic core for HyperDeath.
 * Holds configuration and shared helpers used by platform adapters.
 */
public class HyperDeathCore {

    private final HyperDeathPlatform platform;
    private final ConfigManager configManager;

    public HyperDeathCore(HyperDeathPlatform platform) {
        this.platform = platform;
        this.configManager = new ConfigManager(platform.getDataFolder());
    }

    public void load() {
        try {
            configManager.load();
            platform.getLogger().info("[HyperDeath] Configuration loaded.");
        } catch (IOException e) {
            platform.getLogger().log(Level.SEVERE, "[HyperDeath] Failed to load config.yml, using defaults.", e);
        }
    }

    public void reload() {
        load();
    }

    public HyperDeathConfig getConfig() {
        return configManager.getConfig();
    }

    public HyperDeathPlatform getPlatform() {
        return platform;
    }

    public void debug(String message) {
        if (getConfig().isDebug()) {
            platform.getLogger().info("[HyperDeath][DEBUG] " + message);
        }
    }

    public void sendDeathMessages(PlatformPlayer player) {
        HyperDeathConfig cfg = getConfig();
        if (!cfg.isMessagesEnabled()) return;

        if (MessageUtil.hasText(cfg.getDeathChatMessage())) {
            player.sendMessage(cfg.getDeathChatMessage());
        }
        if (MessageUtil.hasText(cfg.getDeathActionbarMessage())) {
            player.sendActionBar(cfg.getDeathActionbarMessage());
        }
    }

    public void sendRespawnMessages(PlatformPlayer player) {
        HyperDeathConfig cfg = getConfig();
        if (!cfg.isMessagesEnabled()) return;

        if (MessageUtil.hasText(cfg.getRespawnChatMessage())) {
            player.sendMessage(cfg.getRespawnChatMessage());
        }
        if (MessageUtil.hasText(cfg.getRespawnTitle()) || MessageUtil.hasText(cfg.getRespawnSubtitle())) {
            platform.sendTitle(player,
                    nullToEmpty(cfg.getRespawnTitle()),
                    nullToEmpty(cfg.getRespawnSubtitle()),
                    5, 40, 10);
        }
        if (MessageUtil.hasText(cfg.getRespawnSound())) {
            platform.playSound(player, cfg.getRespawnSound());
        }
    }

    public void applyRespawnState(PlatformPlayer player) {
        HyperDeathConfig cfg = getConfig();
        player.setHealth(Math.max(1.0D, cfg.getRespawnHealth()));
        if (cfg.isRestoreFood()) {
            player.setFoodLevel(cfg.getRespawnFoodLevel());
            player.setSaturation(cfg.getRespawnSaturation());
        }
        if (cfg.isClearFire()) {
            player.clearFire();
        }
        if (cfg.isClearFallDistance()) {
            player.clearFallDistance();
        }
        if (cfg.isClearPotionEffects()) {
            player.clearPotionEffects();
        }
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
