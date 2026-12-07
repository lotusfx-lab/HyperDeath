package dev.hyperdeath.forge;

import dev.hyperdeath.common.HyperDeathCore;
import dev.hyperdeath.common.platform.HyperDeathPlatform;
import dev.hyperdeath.common.platform.PlatformPlayer;
import dev.hyperdeath.common.platform.PlatformScheduler;

import java.io.File;
import java.util.logging.Logger;

/**
 * Forge adapter skeleton.
 *
 * In a full Forge/NeoForge build, this class would be annotated with @Mod
 * and would subscribe to LivingDamageEvent/PlayerEvent.Clone/Respawn events.
 * The shared HyperDeath core and config are platform-agnostic and reusable here.
 */
public class HyperDeathForge {

    private HyperDeathCore core;

    public HyperDeathForge() {
        this.core = new HyperDeathCore(new ForgePlatform());
        this.core.load();
        Logger.getLogger("HyperDeath").info("HyperDeath Forge adapter initialized (skeleton). Mode=" + core.getConfig().getDeathMode());
    }

    public HyperDeathCore getCore() {
        return core;
    }

    static class ForgePlatform implements HyperDeathPlatform {
        @Override public String getPlatformName() { return "Forge"; }
        @Override public String getServerVersion() { return "unknown"; }
        @Override public File getDataFolder() { return new File("config/hyperdeath"); }
        @Override public Logger getLogger() { return Logger.getLogger("HyperDeath"); }
        @Override public PlatformScheduler getScheduler() {
            return new PlatformScheduler() {
                @Override public void runLater(Runnable task, long delayTicks) { task.run(); }
                @Override public void runNow(Runnable task) { task.run(); }
            };
        }
        @Override public void sendTitle(PlatformPlayer player, String title, String subtitle, int fadeIn, int stay, int fadeOut) { }
        @Override public void playSound(PlatformPlayer player, String soundName) { }
    }
}
