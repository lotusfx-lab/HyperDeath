package dev.hyperdeath.common.model;

/**
 * Where to place the player after the custom death flow.
 */
public enum RespawnLocationMode {
    /** Use bed/spawn anchor if available, otherwise world spawn. */
    BED,
    /** Always use world spawn. */
    WORLD_SPAWN,
    /** Use a fixed configured location. */
    LOCATION,
    /** Respawn at the location where the player died. */
    DEATH_LOCATION;

    public static RespawnLocationMode fromString(String value) {
        if (value == null) return BED;
        for (RespawnLocationMode mode : values()) {
            if (mode.name().equalsIgnoreCase(value.trim())) {
                return mode;
            }
        }
        return BED;
    }
}
