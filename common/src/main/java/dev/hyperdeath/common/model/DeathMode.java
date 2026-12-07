package dev.hyperdeath.common.model;

/**
 * How HyperDeath handles a lethal situation.
 */
public enum DeathMode {
    /**
     * Intercept lethal damage and run the death flow without a real vanilla death.
     * This avoids the death screen client-side.
     */
    CANCEL_DAMAGE,

    /**
     * Allow vanilla death, then auto-respawn the player immediately.
     */
    AUTO_RESPAWN,

    /**
     * Do not interfere with vanilla death.
     */
    VANILLA;

    public static DeathMode fromString(String value) {
        if (value == null) return AUTO_RESPAWN;
        for (DeathMode mode : values()) {
            if (mode.name().equalsIgnoreCase(value.trim())) {
                return mode;
            }
        }
        return AUTO_RESPAWN;
    }
}
