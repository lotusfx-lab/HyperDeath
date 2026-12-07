package dev.hyperdeath.bukkit.platform;

import dev.hyperdeath.common.platform.PlatformPlayer;
import dev.hyperdeath.common.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

import java.util.UUID;

public class BukkitPlayer implements PlatformPlayer {

    private final UUID uuid;
    private final String name;

    public BukkitPlayer(Player player) {
        this.uuid = player.getUniqueId();
        this.name = player.getName();
    }

    private Player player() {
        return Bukkit.getPlayer(uuid);
    }

    @Override
    public UUID getUniqueId() {
        return uuid;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean hasPermission(String permission) {
        Player p = player();
        return p != null && p.hasPermission(permission);
    }

    @Override
    public void sendMessage(String message) {
        Player p = player();
        if (p != null && MessageUtil.hasText(message)) {
            p.sendMessage(MessageUtil.colorizeLegacy(message));
        }
    }

    @Override
    public void sendActionBar(String message) {
        Player p = player();
        if (p != null && MessageUtil.hasText(message)) {
            BukkitPlatform.sendActionBarCompat(p, message);
        }
    }

    @Override
    public boolean isOnline() {
        Player p = player();
        return p != null && p.isOnline();
    }

    @Override
    public double getHealth() {
        Player p = player();
        return p == null ? 0.0D : p.getHealth();
    }

    @Override
    public void setHealth(double health) {
        Player p = player();
        if (p == null) return;
        double max = getMaxHealthCompat(p);
        double value = Math.max(0.0D, Math.min(health, max));
        try {
            p.setHealth(value);
        } catch (Throwable ignored) {
            // If health scale/modifiers make this invalid, clamp to 1.
            try { p.setHealth(Math.min(1.0D, max)); } catch (Throwable ignored2) {}
        }
    }

    @Override
    public void setFoodLevel(int foodLevel) {
        Player p = player();
        if (p != null) p.setFoodLevel(Math.max(0, Math.min(20, foodLevel)));
    }

    @Override
    public void setSaturation(float saturation) {
        Player p = player();
        if (p != null) p.setSaturation(saturation);
    }

    @Override
    public void clearFire() {
        Player p = player();
        if (p != null) p.setFireTicks(0);
    }

    @Override
    public void clearFallDistance() {
        Player p = player();
        if (p != null) p.setFallDistance(0.0F);
    }

    @Override
    public void clearPotionEffects() {
        Player p = player();
        if (p == null) return;
        for (PotionEffect effect : p.getActivePotionEffects()) {
            p.removePotionEffect(effect.getType());
        }
    }

    @SuppressWarnings({"unchecked","rawtypes"})
    private static double getMaxHealthCompat(Player player) {
        try {
            // Works on 1.8.8 API (deprecated on newer but still present).
            return player.getMaxHealth();
        } catch (Throwable ignored) {
        }
        try {
            // 1.9+ attribute path via reflection to keep 1.8.8 compile compatibility.
            Class<?> attributeClass = Class.forName("org.bukkit.attribute.Attribute");
            Object genericMaxHealth = Enum.valueOf((Class<? extends Enum>) attributeClass.asSubclass(Enum.class), "GENERIC_MAX_HEALTH");
            java.lang.reflect.Method getAttribute = player.getClass().getMethod("getAttribute", attributeClass);
            Object attr = getAttribute.invoke(player, genericMaxHealth);
            if (attr != null) {
                Object value = attr.getClass().getMethod("getValue").invoke(attr);
                if (value instanceof Number) return ((Number) value).doubleValue();
            }
        } catch (Throwable ignored) {
        }
        return 20.0D;
    }
}
