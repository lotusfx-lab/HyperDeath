package dev.hyperdeath.bukkit.listener;

import dev.hyperdeath.bukkit.HyperDeathBukkitPlugin;
import dev.hyperdeath.bukkit.platform.BukkitPlayer;
import dev.hyperdeath.common.HyperDeathCore;
import dev.hyperdeath.common.config.HyperDeathConfig;
import dev.hyperdeath.common.model.DeathMode;
import dev.hyperdeath.common.model.RespawnLocationMode;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class DeathListener implements Listener {

    private final HyperDeathBukkitPlugin plugin;
    private final HyperDeathCore core;
    private final Set<UUID> processing = new HashSet<UUID>();

    public DeathListener(HyperDeathBukkitPlugin plugin, HyperDeathCore core) {
        this.plugin = plugin;
        this.core = core;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        HyperDeathConfig cfg = core.getConfig();
        if (!cfg.isEnabled()) return;
        if (cfg.getDeathMode() != DeathMode.CANCEL_DAMAGE) return;

        Entity entity = event.getEntity();
        if (!(entity instanceof Player)) return;
        Player player = (Player) entity;
        if (!player.hasPermission("hyperdeath.bypass.manage")) {
            // permission means "manage"; not used for bypass. Ignore.
        }
        // Do not bypass players with explicit exempt permission.
        if (player.hasPermission("hyperdeath.exempt")) return;

        double finalDamage = getFinalDamageCompat(event);
        double health = player.getHealth();
        if (finalDamage < health) return;

        // Lethal damage: cancel and run fake death flow.
        event.setCancelled(true);
        // Stabilize health immediately to prevent repeated lethal hits in the same tick.
        try {
            double max = player.getMaxHealth();
            player.setHealth(Math.max(1.0D, Math.min(max, cfg.getRespawnHealth())));
        } catch (Throwable ignored) {
            try { player.setHealth(1.0D); } catch (Throwable ignored2) {}
        }
        handleFakeDeath(player, cfg);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        HyperDeathConfig cfg = core.getConfig();
        if (!cfg.isEnabled()) return;
        if (cfg.getDeathMode() != DeathMode.AUTO_RESPAWN) return;

        final Player player = event.getEntity();
        if (player.hasPermission("hyperdeath.exempt")) return;

        // Apply configurable death options.
        try { event.setKeepInventory(cfg.isKeepInventory()); } catch (Throwable ignored) {}
        try {
            if (cfg.isKeepExperience()) {
                event.setKeepLevel(true);
                event.setDroppedExp(0);
            }
        } catch (Throwable ignored) {}
        try {
            if (cfg.isClearDrops()) {
                event.getDrops().clear();
            }
        } catch (Throwable ignored) {}

        core.debug("PlayerDeathEvent for " + player.getName() + " (AUTO_RESPAWN)");
        core.sendDeathMessages(new BukkitPlayer(player));

        // Auto-respawn after configured delay.
        final UUID uuid = player.getUniqueId();
        if (!processing.add(uuid)) return;
        long delay = Math.max(1L, cfg.getRespawnDelayTicks());
        Bukkit.getScheduler().runTaskLater(plugin, new Runnable() {
            @Override
            public void run() {
                try {
                    Player online = Bukkit.getPlayer(uuid);
                    if (online == null) return;
                    if (!online.isDead()) {
                        // Already respawned by something else.
                        applyPostRespawn(online, cfg);
                        return;
                    }
                    forceRespawn(online);
                } finally {
                    processing.remove(uuid);
                }
            }
        }, delay);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        HyperDeathConfig cfg = core.getConfig();
        if (!cfg.isEnabled()) return;
        if (cfg.getDeathMode() == DeathMode.VANILLA) return;

        Player player = event.getPlayer();
        if (player.hasPermission("hyperdeath.exempt")) return;

        Location target = resolveRespawnLocation(player, player.getLocation(), cfg);
        if (target != null) {
            event.setRespawnLocation(target);
        }

        // Apply state after the respawn location is set.
        Bukkit.getScheduler().runTaskLater(plugin, new Runnable() {
            @Override
            public void run() {
                Player online = Bukkit.getPlayer(player.getUniqueId());
                if (online == null) return;
                applyPostRespawn(online, cfg);
            }
        }, 1L);
    }

    private void handleFakeDeath(final Player player, final HyperDeathConfig cfg) {
        final UUID uuid = player.getUniqueId();
        if (!processing.add(uuid)) return;

        core.debug("Lethal damage intercepted for " + player.getName() + " (CANCEL_DAMAGE)");

        // Capture death location before moving.
        final Location deathLocation = player.getLocation().clone();

        // Optional: simulate drops/exp clearing (basic). We don't duplicate vanilla drop logic
        // because CANCEL_DAMAGE mode is a custom flow; server owners can control via config.
        if (cfg.isClearDrops()) {
            // No vanilla drops are generated because death is cancelled.
        }

        // "Death" moment: messages.
        core.sendDeathMessages(new BukkitPlayer(player));

        long delay = Math.max(0L, cfg.getRespawnDelayTicks());
        Runnable action = new Runnable() {
            @Override
            public void run() {
                try {
                    Player online = Bukkit.getPlayer(uuid);
                    if (online == null || !online.isOnline()) return;

                    // Move to respawn location.
                    Location target = resolveRespawnLocation(online, deathLocation, cfg);
                    if (target != null) {
                        safeTeleport(online, target);
                    }

                    // Restore state.
                    BukkitPlayer wrapped = new BukkitPlayer(online);
                    core.applyRespawnState(wrapped);
                    core.sendRespawnMessages(wrapped);

                    // Client-side refresh: close inventory/death-like visuals if any.
                    try { online.closeInventory(); } catch (Throwable ignored) {}
                } finally {
                    processing.remove(uuid);
                }
            }
        };

        if (delay <= 0) {
            Bukkit.getScheduler().runTask(plugin, action);
        } else {
            Bukkit.getScheduler().runTaskLater(plugin, action, delay);
        }
    }

    private void applyPostRespawn(Player player, HyperDeathConfig cfg) {
        if (player == null || !player.isOnline()) return;
        BukkitPlayer wrapped = new BukkitPlayer(player);
        core.applyRespawnState(wrapped);
        core.sendRespawnMessages(wrapped);
    }

    private Location resolveRespawnLocation(Player player, Location deathLocation, HyperDeathConfig cfg) {
        RespawnLocationMode mode = cfg.getRespawnLocationMode();
        try {
            if (mode == RespawnLocationMode.BED) {
                Location bed = getBedSpawnCompat(player);
                if (bed != null) return bed;
                return getWorldSpawn(player);
            }
            if (mode == RespawnLocationMode.WORLD_SPAWN) {
                return getWorldSpawn(player);
            }
            if (mode == RespawnLocationMode.DEATH_LOCATION) {
                return deathLocation != null ? deathLocation.clone() : getWorldSpawn(player);
            }
            if (mode == RespawnLocationMode.LOCATION) {
                World world = null;
                if (cfg.getRespawnWorld() != null && !cfg.getRespawnWorld().trim().isEmpty()) {
                    world = Bukkit.getWorld(cfg.getRespawnWorld().trim());
                }
                if (world == null) world = player.getWorld();
                if (world == null) world = getMainWorld();
                if (world == null) return getWorldSpawn(player);
                return new Location(world, cfg.getRespawnX(), cfg.getRespawnY(), cfg.getRespawnZ(), cfg.getRespawnYaw(), cfg.getRespawnPitch());
            }
        } catch (Throwable t) {
            core.debug("Failed to resolve respawn location: " + t.getMessage());
        }
        return getWorldSpawn(player);
    }

    private Location getWorldSpawn(Player player) {
        World world = player.getWorld();
        if (world == null) world = getMainWorld();
        return world != null ? world.getSpawnLocation() : null;
    }

    private World getMainWorld() {
        if (Bukkit.getWorlds().isEmpty()) return null;
        return Bukkit.getWorlds().get(0);
    }

    private void safeTeleport(Player player, Location location) {
        try {
            player.teleport(location);
        } catch (Throwable t) {
            core.debug("Teleport failed: " + t.getMessage());
        }
    }

    private static double getFinalDamageCompat(EntityDamageEvent event) {
        try {
            return event.getFinalDamage();
        } catch (Throwable ignored) {
            // Very old API fallback.
            try {
                Method m = event.getClass().getMethod("getDamage");
                Object v = m.invoke(event);
                if (v instanceof Number) return ((Number) v).doubleValue();
            } catch (Throwable ignored2) {}
        }
        return 0.0D;
    }

    private static void forceRespawn(Player player) {
        try {
            Method spigot = player.getClass().getMethod("spigot");
            Object spigotObj = spigot.invoke(player);
            Method respawn = spigotObj.getClass().getMethod("respawn");
            respawn.invoke(spigotObj);
        } catch (Throwable ignored) {
            // Fallback: try packet-less hard respawn by setting health (only works in some cases).
            try {
                player.setHealth(player.getMaxHealth());
            } catch (Throwable ignored2) {}
        }
    }

    private static Location getBedSpawnCompat(Player player) {
        try {
            // 1.15+ Player#getBedSpawnLocation() exists; also exists in older versions.
            return player.getBedSpawnLocation();
        } catch (Throwable ignored) {
            return null;
        }
    }
}
