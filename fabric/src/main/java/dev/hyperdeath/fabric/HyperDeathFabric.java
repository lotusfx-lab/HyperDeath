package dev.hyperdeath.fabric;

import dev.hyperdeath.common.HyperDeathCore;
import dev.hyperdeath.common.platform.HyperDeathPlatform;
import dev.hyperdeath.common.platform.PlatformPlayer;
import dev.hyperdeath.common.platform.PlatformScheduler;

import java.io.File;
import java.util.logging.Logger;

/**
 * Fabric adapter skeleton.
 *
 * In a full Fabric build (with fabric-loom + Fabric API), this class would be
 * a ModInitializer and would register ServerLivingEntityEvents / respawn hooks.
 * The shared HyperDeath core and config are platform-agnostic and reusable here.
 */
public class HyperDeathFabric {

    private HyperDeathCore core;

    public void onInitialize() {
        this.core = new HyperDeathCore(new FabricPlatform());
        this.core.load();
        Logger.getLogger("HyperDeath").info("HyperDeath Fabric adapter initialized (skeleton). Mode=" + core.getConfig().getDeathMode());
    }

    public HyperDeathCore getCore() {
        return core;
    }

    static class FabricPlatform implements HyperDeathPlatform {
        @Override public String getPlatformName() { return "Fabric"; }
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
