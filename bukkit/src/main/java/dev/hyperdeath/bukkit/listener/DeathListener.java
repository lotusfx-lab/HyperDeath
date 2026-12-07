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
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.projectiles.ProjectileSource;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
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
        if (player.hasPermission("hyperdeath.exempt")) return;
        if (!cfg.isWorldEnabled(player.getWorld() == null ? null : player.getWorld().getName())) return;

        double finalDamage = getFinalDamageCompat(event);
        double health = player.getHealth();
        if (finalDamage < health) return;

        event.setCancelled(true);
        try {
            double max = player.getMaxHealth();
            player.setHealth(Math.max(1.0D, Math.min(max, cfg.getRespawnHealth())));
        } catch (Throwable ignored) {
            try { player.setHealth(1.0D); } catch (Throwable ignored2) {}
        }

        handleFakeDeath(player, event, cfg);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeath(PlayerDeathEvent event) {
        HyperDeathConfig cfg = core.getConfig();
        if (!cfg.isEnabled()) return;
        if (cfg.getDeathMode() != DeathMode.AUTO_RESPAWN) return;

        final Player player = event.getEntity();
        if (player.hasPermission("hyperdeath.exempt")) return;
        if (!cfg.isWorldEnabled(player.getWorld() == null ? null : player.getWorld().getName())) return;

        try { event.setKeepInventory(cfg.isKeepInventory()); } catch (Throwable ignored) {}
        try {
            if (cfg.isKeepExperience()) {
                event.setKeepLevel(true);
                event.setDroppedExp(0);
            }
        } catch (Throwable ignored) {}
        try { if (cfg.isClearDrops()) event.getDrops().clear(); } catch (Throwable ignored) {}

        // Suppress vanilla death message; we send our own configurable one.
        if (cfg.isSuppressVanillaDeathMessage()) {
            try { event.setDeathMessage(null); } catch (Throwable ignored) {}
        }

        EntityDamageEvent last = player.getLastDamageCause();
        String causeKey = resolveCauseKey(player, last);
        Map<String, String> ph = buildPlaceholders(player, last, causeKey);

        core.debug("PlayerDeathEvent for " + player.getName() + " cause=" + causeKey + " (AUTO_RESPAWN)");
        sendDeathMessages(player, ph, causeKey);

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
        if (!cfg.isWorldEnabled(player.getWorld() == null ? null : player.getWorld().getName())) return;

        Location target = resolveRespawnLocation(player, player.getLocation(), cfg);
        if (target != null) {
            event.setRespawnLocation(target);
        }

        Bukkit.getScheduler().runTaskLater(plugin, new Runnable() {
            @Override
            public void run() {
                Player online = Bukkit.getPlayer(player.getUniqueId());
                if (online == null) return;
                applyPostRespawn(online, cfg);
            }
        }, 1L);
    }

    private void handleFakeDeath(final Player player, final EntityDamageEvent damageEvent, final HyperDeathConfig cfg) {
        final UUID uuid = player.getUniqueId();
        if (!processing.add(uuid)) return;

        core.debug("Lethal damage intercepted for " + player.getName() + " (CANCEL_DAMAGE)");
        final Location deathLocation = player.getLocation().clone();
        final String causeKey = resolveCauseKey(player, damageEvent);
        final Map<String, String> ph = buildPlaceholders(player, damageEvent, causeKey);

        sendDeathMessages(player, ph, causeKey);

        long delay = Math.max(0L, cfg.getRespawnDelayTicks());
        Runnable action = new Runnable() {
            @Override
            public void run() {
                try {
                    Player online = Bukkit.getPlayer(uuid);
                    if (online == null || !online.isOnline()) return;

                    Location target = resolveRespawnLocation(online, deathLocation, cfg);
                    if (target != null) safeTeleport(online, target);

                    BukkitPlayer wrapped = new BukkitPlayer(online);
                    core.applyRespawnState(wrapped);
                    sendRespawnMessages(online, ph);
                    try { online.closeInventory(); } catch (Throwable ignored) {}
                    try { online.setNoDamageTicks(Math.max(online.getNoDamageTicks(), cfg.getRespawnInvulnerabilityTicks())); } catch (Throwable ignored) {}
                } finally {
                    processing.remove(uuid);
                }
            }
        };

        if (delay <= 0) Bukkit.getScheduler().runTask(plugin, action);
        else Bukkit.getScheduler().runTaskLater(plugin, action, delay);
    }

    private void sendDeathMessages(Player victim, Map<String, String> placeholders, String causeKey) {
        HyperDeathConfig cfg = core.getConfig();
        if (!cfg.isMessagesEnabled() || !cfg.isDeathMessagesEnabled()) return;
        if (!cfg.isCauseMessageEnabled(causeKey)) return;

        // Legacy explicit override
        if (notEmpty(cfg.getDeathChatMessage())) {
            sendToPlayerOrBroadcast(victim, cfg.getDeathChatMessage(), placeholders, cfg.isUseChat(), cfg.isUseActionbar(), cfg.isUseTitle(), false);
            return;
        }

        String message = resolveDeathMessage(causeKey);
        if (!notEmpty(message)) return;
        message = plugin.getMessageService().applyPlaceholders(victim, message, placeholders);

        // Respect per-player client-side toggle: don't send to opted-out viewers.
        if (cfg.isUseChat()) {
            broadcastChatRespectingToggle(message, victim, placeholders, causeKey);
        }
        if (cfg.isUseActionbar()) {
            if (plugin.getPlayerSettings().isDeathMessagesVisible(victim.getUniqueId())) {
                plugin.getMessageService().sendActionBar(victim, message);
            }
        }
        if (cfg.isUseTitle()) {
            if (plugin.getPlayerSettings().isDeathMessagesVisible(victim.getUniqueId())) {
                plugin.getMessageService().sendTitle(victim, "", message);
            }
        }
    }

    private void sendRespawnMessages(Player player, Map<String, String> placeholders) {
        HyperDeathConfig cfg = core.getConfig();
        if (!cfg.isMessagesEnabled()) return;
        if (notEmpty(cfg.getRespawnChatMessage())) {
            plugin.getMessageService().sendChat(player, plugin.getMessageService().applyPlaceholders(player, cfg.getRespawnChatMessage(), placeholders));
        }
        if (notEmpty(cfg.getRespawnTitle()) || notEmpty(cfg.getRespawnSubtitle())) {
            String t = plugin.getMessageService().applyPlaceholders(player, cfg.getRespawnTitle(), placeholders);
            String s = plugin.getMessageService().applyPlaceholders(player, cfg.getRespawnSubtitle(), placeholders);
            plugin.getMessageService().sendTitle(player, t, s);
        }
        if (notEmpty(cfg.getRespawnSound())) {
            plugin.getPlatformAdapter().playSound(new BukkitPlayer(player), cfg.getRespawnSound());
        }
    }

    private void broadcastChatRespectingToggle(String rawMessage, Player victim, Map<String, String> placeholders, String causeKey) {
        // Send to each online player who has death messages visible (client-side toggle).
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            if (plugin.getPlayerSettings().isDeathMessagesVisible(viewer.getUniqueId())) {
                String msg = resolveDeathMessageFor(viewer, causeKey, victim, placeholders);
                plugin.getMessageService().sendChat(viewer, msg);
            }
        }
        // Also log to console.
        try { Bukkit.getConsoleSender().sendMessage(rawMessage.replaceAll("<[^>]+>", "")); } catch (Throwable ignored) {}
    }

    private void sendToPlayerOrBroadcast(Player victim, String raw, Map<String, String> placeholders, boolean chat, boolean actionbar, boolean title, boolean global) {
        String msg = plugin.getMessageService().applyPlaceholders(victim, raw, placeholders);
        if (chat) {
            if (global) {
                for (Player viewer : Bukkit.getOnlinePlayers()) {
                    if (plugin.getPlayerSettings().isDeathMessagesVisible(viewer.getUniqueId())) {
                        plugin.getMessageService().sendChat(viewer, msg);
                    }
                }
            } else {
                plugin.getMessageService().sendChat(victim, msg);
            }
        }
        if (actionbar) plugin.getMessageService().sendActionBar(victim, msg);
        if (title) plugin.getMessageService().sendTitle(victim, "", msg);
    }

    private String resolveDeathMessage(String causeKey) {
        // Try specific key first, then fallback.
        String msg = plugin.getLanguageManager().get("death." + causeKey);
        if (notEmpty(msg)) return msg;
        msg = plugin.getLanguageManager().get("death." + causeKey.toUpperCase());
        if (notEmpty(msg)) return msg;
        return plugin.getLanguageManager().get("death.default");
    }

    private String resolveDeathMessageFor(Player viewer, String causeKey, Player victim, Map<String, String> placeholders) {
        String locale = getPlayerLocale(viewer);
        String msg = plugin.getLanguageManager().getForLocale(locale, "death." + causeKey);
        if (!notEmpty(msg)) msg = plugin.getLanguageManager().getForLocale(locale, "death." + causeKey.toUpperCase());
        if (!notEmpty(msg)) msg = plugin.getLanguageManager().getForLocale(locale, "death.default");
        return plugin.getMessageService().applyPlaceholders(victim, msg, placeholders);
    }

    private static String getPlayerLocale(Player player) {
        try {
            Method m = player.getClass().getMethod("getLocale");
            Object v = m.invoke(player);
            if (v != null) return String.valueOf(v);
        } catch (Throwable ignored) {}
        return "en";
    }

    private String resolveCauseKey(Player victim, EntityDamageEvent event) {
        if (event == null) return "custom";
        EntityDamageEvent.DamageCause cause = event.getCause();
        String causeName = cause == null ? "CUSTOM" : cause.name();

        if (event instanceof EntityDamageByEntityEvent) {
            Entity damager = ((EntityDamageByEntityEvent) event).getDamager();
            if (damager instanceof Projectile) {
                ProjectileSource shooter = ((Projectile) damager).getShooter();
                if (shooter instanceof Player) return "projectile-player";
                if (shooter instanceof Entity) return "projectile-mob";
                return "projectile-mob";
            }
            if (damager instanceof Player) {
                if ("ENTITY_ATTACK".equals(causeName)) return "player-attack";
                if ("THORNS".equals(causeName)) return "thorns";
                if ("MAGIC".equals(causeName)) return "magic-player";
                return "player-attack";
            }
            if (damager != null) {
                if ("ENTITY_EXPLOSION".equals(causeName)) return "entity-explosion";
                return "mob-attack";
            }
        }

        // Map some common names to friendly keys, but also allow raw cause name lookup.
        if ("ENTITY_ATTACK".equals(causeName)) return "mob-attack";
        if ("PROJECTILE".equals(causeName)) return "projectile-mob";
        if ("ENTITY_EXPLOSION".equals(causeName)) return "entity-explosion";
        if ("BLOCK_EXPLOSION".equals(causeName)) return "BLOCK_EXPLOSION";
        if ("FIRE_TICK".equals(causeName)) return "FIRE_TICK";
        // Default: use raw cause name (matches keys like FALL, VOID, LAVA etc.)
        return causeName;
    }

    private Map<String, String> buildPlaceholders(Player victim, EntityDamageEvent event, String causeKey) {
        Map<String, String> ph = new HashMap<String, String>();
        ph.put("player", victim.getName());
        ph.put("displayname", victim.getDisplayName());
        ph.put("uuid", victim.getUniqueId().toString());
        ph.put("world", victim.getWorld() == null ? "" : victim.getWorld().getName());
        ph.put("x", String.valueOf(victim.getLocation().getBlockX()));
        ph.put("y", String.valueOf(victim.getLocation().getBlockY()));
        ph.put("z", String.valueOf(victim.getLocation().getBlockZ()));
        ph.put("cause", causeKey);
        ph.put("mode", core.getConfig().getDeathMode().name());
        ph.put("killer", resolveKillerName(event));
        ph.put("health", String.valueOf((int) Math.max(0, victim.getHealth())));
        return ph;
    }

    private String resolveKillerName(EntityDamageEvent event) {
        if (!(event instanceof EntityDamageByEntityEvent)) return "";
        Entity damager = ((EntityDamageByEntityEvent) event).getDamager();
        if (damager instanceof Player) return ((Player) damager).getName();
        if (damager instanceof Projectile) {
            ProjectileSource shooter = ((Projectile) damager).getShooter();
            if (shooter instanceof Player) return ((Player) shooter).getName();
            if (shooter instanceof Entity) return getEntityName((Entity) shooter);
        }
        if (damager != null) return getEntityName(damager);
        return "";
    }

    private static String getEntityName(Entity entity) {
        try {
            String custom = entity.getCustomName();
            if (custom != null && !custom.isEmpty()) return custom;
        } catch (Throwable ignored) {}
        try {
            return entity.getType().name().toLowerCase().replace('_', ' ');
        } catch (Throwable ignored) {}
        return "unknown";
    }

    private void applyPostRespawn(Player player, HyperDeathConfig cfg) {
        if (player == null || !player.isOnline()) return;
        BukkitPlayer wrapped = new BukkitPlayer(player);
        core.applyRespawnState(wrapped);
        try { player.setNoDamageTicks(Math.max(player.getNoDamageTicks(), cfg.getRespawnInvulnerabilityTicks())); } catch (Throwable ignored) {}
        Map<String, String> ph = new HashMap<String, String>();
        ph.put("player", player.getName());
        ph.put("displayname", player.getDisplayName());
        ph.put("uuid", player.getUniqueId().toString());
        ph.put("world", player.getWorld() == null ? "" : player.getWorld().getName());
        ph.put("x", String.valueOf(player.getLocation().getBlockX()));
        ph.put("y", String.valueOf(player.getLocation().getBlockY()));
        ph.put("z", String.valueOf(player.getLocation().getBlockZ()));
        ph.put("mode", cfg.getDeathMode().name());
        ph.put("killer", "");
        ph.put("cause", "");
        ph.put("health", String.valueOf((int) Math.max(0, player.getHealth())));
        sendRespawnMessages(player, ph);
    }

    private Location resolveRespawnLocation(Player player, Location deathLocation, HyperDeathConfig cfg) {
        RespawnLocationMode mode = cfg.getRespawnLocationMode();
        try {
            if (mode == RespawnLocationMode.BED) {
                Location bed = getBedSpawnCompat(player);
                if (bed != null) return bed;
                return getWorldSpawn(player);
            }
            if (mode == RespawnLocationMode.WORLD_SPAWN) return getWorldSpawn(player);
            if (mode == RespawnLocationMode.DEATH_LOCATION) return deathLocation != null ? deathLocation.clone() : getWorldSpawn(player);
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
        try { player.teleport(location); } catch (Throwable t) { core.debug("Teleport failed: " + t.getMessage()); }
    }

    private static double getFinalDamageCompat(EntityDamageEvent event) {
        try { return event.getFinalDamage(); } catch (Throwable ignored) {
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
            try { player.setHealth(player.getMaxHealth()); } catch (Throwable ignored2) {}
        }
    }

    private static Location getBedSpawnCompat(Player player) {
        try { return player.getBedSpawnLocation(); } catch (Throwable ignored) { return null; }
    }

    private static boolean notEmpty(String s) {
        return s != null && !s.trim().isEmpty();
    }
}
