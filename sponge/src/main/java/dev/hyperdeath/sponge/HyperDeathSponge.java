package dev.hyperdeath.sponge;

import com.google.inject.Inject;
import dev.hyperdeath.common.HyperDeathCore;
import dev.hyperdeath.common.platform.HyperDeathPlatform;
import dev.hyperdeath.common.platform.PlatformPlayer;
import dev.hyperdeath.common.platform.PlatformScheduler;
import org.apache.logging.log4j.Logger;
import org.spongepowered.api.Server;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.command.Command;
import org.spongepowered.api.command.CommandResult;
import org.spongepowered.api.command.parameter.Parameter;
import org.spongepowered.api.config.ConfigDir;
import org.spongepowered.api.entity.living.player.Player;
import org.spongepowered.api.event.Listener;
import org.spongepowered.api.event.lifecycle.ConstructPluginEvent;
import org.spongepowered.api.event.lifecycle.RegisterCommandEvent;
import org.spongepowered.api.event.lifecycle.StartingEngineEvent;
import org.spongepowered.api.scheduler.Task;
import org.spongepowered.plugin.PluginContainer;
import org.spongepowered.plugin.builtin.jvm.Plugin;

import java.io.File;
import java.nio.file.Path;

/**
 * Sponge adapter (API 8+). Shares the HyperDeath core/config.
 * Death-flow wiring can be extended per Sponge version needs.
 */
@Plugin("hyperdeath")
public class HyperDeathSponge {

    private final PluginContainer container;
    private final Logger logger;
    private final Path configDir;
    private HyperDeathCore core;

    @Inject
    public HyperDeathSponge(PluginContainer container, Logger logger, @ConfigDir(sharedRoot = false) Path configDir) {
        this.container = container;
        this.logger = logger;
        this.configDir = configDir;
    }

    @Listener
    public void onConstruct(ConstructPluginEvent event) {
        this.core = new HyperDeathCore(new SpongePlatform());
        this.core.load();
        logger.info("[HyperDeath] Core loaded (Sponge adapter). Mode: " + core.getConfig().getDeathMode());
    }

    @Listener
    public void onServerStarting(StartingEngineEvent<Server> event) {
        logger.info("[HyperDeath] Sponge adapter active. Use Bukkit module for full 1.8-26.3 death-flow coverage.");
    }

    @Listener
    public void onRegisterCommands(RegisterCommandEvent<Command.Parameterized> event) {
        Command.Parameterized cmd = Command.builder()
                .executor(ctx -> {
                    core.reload();
                    logger.info("HyperDeath config reloaded. Mode: " + core.getConfig().getDeathMode().name());
                    return CommandResult.success();
                })
                .permission("hyperdeath.admin")
                .build();
        event.register(this.container, cmd, "hyperdeath");
    }

    private final class SpongePlatform implements HyperDeathPlatform {
        @Override public String getPlatformName() { return "Sponge"; }
        @Override public String getServerVersion() { return Sponge.platform().minecraftVersion().name(); }
        @Override public File getDataFolder() { return configDir.toFile(); }
        @Override public java.util.logging.Logger getLogger() { return java.util.logging.Logger.getLogger("HyperDeath"); }
        @Override public PlatformScheduler getScheduler() {
            return new PlatformScheduler() {
                @Override public void runLater(Runnable task, long delayTicks) {
                    long ms = Math.max(0, delayTicks) * 50L;
                    Sponge.server().scheduler().submit(Task.builder().plugin(container)
                            .delay(java.time.Duration.ofMillis(ms))
                            .execute(task)
                            .build());
                }
                @Override public void runNow(Runnable task) {
                    Sponge.server().scheduler().submit(Task.builder().plugin(container).execute(task).build());
                }
            };
        }
        @Override public void sendTitle(PlatformPlayer player, String title, String subtitle, int fadeIn, int stay, int fadeOut) { }
        @Override public void playSound(PlatformPlayer player, String soundName) { }
    }
}
