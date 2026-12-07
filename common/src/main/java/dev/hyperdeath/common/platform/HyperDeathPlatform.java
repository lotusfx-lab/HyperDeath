package dev.hyperdeath.common.platform;

import java.io.File;
import java.util.logging.Logger;

/**
 * Platform adapter contract. Implemented by Bukkit/Sponge/Fabric/Forge modules.
 */
public interface HyperDeathPlatform {
    String getPlatformName();
    String getServerVersion();
    File getDataFolder();
    Logger getLogger();
    PlatformScheduler getScheduler();

    /**
     * Sends a title/subtitle to a player. Empty strings are ignored.
     */
    void sendTitle(PlatformPlayer player, String title, String subtitle, int fadeIn, int stay, int fadeOut);

    /**
     * Plays a sound by platform sound key/name. No-op if unsupported.
     */
    void playSound(PlatformPlayer player, String soundName);
}
