package dev.hyperdeath.common.platform;

import java.util.UUID;

/**
 * Minimal player abstraction used by the HyperDeath core.
 */
public interface PlatformPlayer {
    UUID getUniqueId();
    String getName();
    boolean hasPermission(String permission);
    void sendMessage(String message);
    void sendActionBar(String message);
    boolean isOnline();
    double getHealth();
    void setHealth(double health);
    void setFoodLevel(int foodLevel);
    void setSaturation(float saturation);
    void clearFire();
    void clearFallDistance();
    void clearPotionEffects();
}
