package dev.hyperdeath.common.config;

import dev.hyperdeath.common.model.DeathMode;
import dev.hyperdeath.common.model.RespawnLocationMode;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Platform-agnostic configuration for HyperDeath.
 * All values have safe defaults so the plugin works out of the box.
 */
public class HyperDeathConfig {

    private boolean enabled = true;

    // death
    private DeathMode deathMode = DeathMode.AUTO_RESPAWN;
    private boolean bypassDeathScreen = true;
    private int respawnDelayTicks = 1;
    private double respawnHealth = 20.0D;
    private int respawnFoodLevel = 20;
    private float respawnSaturation = 5.0F;
    private boolean keepInventory = false;
    private boolean keepExperience = false;
    private boolean clearDrops = false;

    // respawn
    private RespawnLocationMode respawnLocationMode = RespawnLocationMode.BED;
    private String respawnWorld = "";
    private double respawnX = 0.0D;
    private double respawnY = 64.0D;
    private double respawnZ = 0.0D;
    private float respawnYaw = 0.0F;
    private float respawnPitch = 0.0F;

    // effects
    private boolean clearPotionEffects = false;
    private boolean clearFire = true;
    private boolean clearFallDistance = true;
    private boolean restoreFood = true;

    // messages (MiniMessage/legacy-friendly strings; empty = disabled)
    private boolean messagesEnabled = true;
    private String deathChatMessage = "";
    private String deathActionbarMessage = "<red>You died.</red> <gray>Respawning...";
    private String respawnChatMessage = "";
    private String respawnTitle = "";
    private String respawnSubtitle = "";
    private String respawnSound = "";

    // advanced
    private boolean usePackets = true;
    private boolean debug = false;

    public boolean isEnabled() { return enabled; }
    public DeathMode getDeathMode() { return deathMode; }
    public boolean isBypassDeathScreen() { return bypassDeathScreen; }
    public int getRespawnDelayTicks() { return respawnDelayTicks; }
    public double getRespawnHealth() { return respawnHealth; }
    public int getRespawnFoodLevel() { return respawnFoodLevel; }
    public float getRespawnSaturation() { return respawnSaturation; }
    public boolean isKeepInventory() { return keepInventory; }
    public boolean isKeepExperience() { return keepExperience; }
    public boolean isClearDrops() { return clearDrops; }
    public RespawnLocationMode getRespawnLocationMode() { return respawnLocationMode; }
    public String getRespawnWorld() { return respawnWorld; }
    public double getRespawnX() { return respawnX; }
    public double getRespawnY() { return respawnY; }
    public double getRespawnZ() { return respawnZ; }
    public float getRespawnYaw() { return respawnYaw; }
    public float getRespawnPitch() { return respawnPitch; }
    public boolean isClearPotionEffects() { return clearPotionEffects; }
    public boolean isClearFire() { return clearFire; }
    public boolean isClearFallDistance() { return clearFallDistance; }
    public boolean isRestoreFood() { return restoreFood; }
    public boolean isMessagesEnabled() { return messagesEnabled; }
    public String getDeathChatMessage() { return deathChatMessage; }
    public String getDeathActionbarMessage() { return deathActionbarMessage; }
    public String getRespawnChatMessage() { return respawnChatMessage; }
    public String getRespawnTitle() { return respawnTitle; }
    public String getRespawnSubtitle() { return respawnSubtitle; }
    public String getRespawnSound() { return respawnSound; }
    public boolean isUsePackets() { return usePackets; }
    public boolean isDebug() { return debug; }

    public void loadFromMap(Map<String, Object> root) {
        this.enabled = getBoolean(root, "enabled", enabled);

        Map<String, Object> death = getSection(root, "death");
        this.deathMode = DeathMode.fromString(getString(death, "mode", deathMode.name()));
        this.bypassDeathScreen = getBoolean(death, "bypass-death-screen", bypassDeathScreen);
        this.respawnDelayTicks = Math.max(0, getInt(death, "respawn-delay-ticks", respawnDelayTicks));
        this.respawnHealth = getDouble(death, "respawn-health", respawnHealth);
        this.respawnFoodLevel = clamp(getInt(death, "respawn-food-level", respawnFoodLevel), 0, 20);
        this.respawnSaturation = (float) getDouble(death, "respawn-saturation", respawnSaturation);
        this.keepInventory = getBoolean(death, "keep-inventory", keepInventory);
        this.keepExperience = getBoolean(death, "keep-experience", keepExperience);
        this.clearDrops = getBoolean(death, "clear-drops", clearDrops);

        Map<String, Object> respawn = getSection(root, "respawn");
        this.respawnLocationMode = RespawnLocationMode.fromString(getString(respawn, "location-mode", respawnLocationMode.name()));
        this.respawnWorld = getString(respawn, "world", respawnWorld);
        this.respawnX = getDouble(respawn, "x", respawnX);
        this.respawnY = getDouble(respawn, "y", respawnY);
        this.respawnZ = getDouble(respawn, "z", respawnZ);
        this.respawnYaw = (float) getDouble(respawn, "yaw", respawnYaw);
        this.respawnPitch = (float) getDouble(respawn, "pitch", respawnPitch);

        Map<String, Object> effects = getSection(root, "effects");
        this.clearPotionEffects = getBoolean(effects, "clear-potion-effects", clearPotionEffects);
        this.clearFire = getBoolean(effects, "clear-fire", clearFire);
        this.clearFallDistance = getBoolean(effects, "clear-fall-distance", clearFallDistance);
        this.restoreFood = getBoolean(effects, "restore-food", restoreFood);

        Map<String, Object> messages = getSection(root, "messages");
        this.messagesEnabled = getBoolean(messages, "enabled", messagesEnabled);
        this.deathChatMessage = getString(messages, "death-chat", deathChatMessage);
        this.deathActionbarMessage = getString(messages, "death-actionbar", deathActionbarMessage);
        this.respawnChatMessage = getString(messages, "respawn-chat", respawnChatMessage);
        this.respawnTitle = getString(messages, "respawn-title", respawnTitle);
        this.respawnSubtitle = getString(messages, "respawn-subtitle", respawnSubtitle);
        this.respawnSound = getString(messages, "respawn-sound", respawnSound);

        Map<String, Object> advanced = getSection(root, "advanced");
        this.usePackets = getBoolean(advanced, "use-packets", usePackets);
        this.debug = getBoolean(advanced, "debug", debug);
    }

    public Map<String, Object> toMap() {
        Map<String, Object> root = new LinkedHashMap<String, Object>();
        root.put("enabled", enabled);

        Map<String, Object> death = new LinkedHashMap<String, Object>();
        death.put("mode", deathMode.name());
        death.put("bypass-death-screen", bypassDeathScreen);
        death.put("respawn-delay-ticks", respawnDelayTicks);
        death.put("respawn-health", respawnHealth);
        death.put("respawn-food-level", respawnFoodLevel);
        death.put("respawn-saturation", respawnSaturation);
        death.put("keep-inventory", keepInventory);
        death.put("keep-experience", keepExperience);
        death.put("clear-drops", clearDrops);
        root.put("death", death);

        Map<String, Object> respawn = new LinkedHashMap<String, Object>();
        respawn.put("location-mode", respawnLocationMode.name());
        respawn.put("world", respawnWorld);
        respawn.put("x", respawnX);
        respawn.put("y", respawnY);
        respawn.put("z", respawnZ);
        respawn.put("yaw", respawnYaw);
        respawn.put("pitch", respawnPitch);
        root.put("respawn", respawn);

        Map<String, Object> effects = new LinkedHashMap<String, Object>();
        effects.put("clear-potion-effects", clearPotionEffects);
        effects.put("clear-fire", clearFire);
        effects.put("clear-fall-distance", clearFallDistance);
        effects.put("restore-food", restoreFood);
        root.put("effects", effects);

        Map<String, Object> messages = new LinkedHashMap<String, Object>();
        messages.put("enabled", messagesEnabled);
        messages.put("death-chat", deathChatMessage);
        messages.put("death-actionbar", deathActionbarMessage);
        messages.put("respawn-chat", respawnChatMessage);
        messages.put("respawn-title", respawnTitle);
        messages.put("respawn-subtitle", respawnSubtitle);
        messages.put("respawn-sound", respawnSound);
        root.put("messages", messages);

        Map<String, Object> advanced = new LinkedHashMap<String, Object>();
        advanced.put("use-packets", usePackets);
        advanced.put("debug", debug);
        root.put("advanced", advanced);
        return root;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> getSection(Map<String, Object> root, String key) {
        Object value = root.get(key);
        if (value instanceof Map) {
            return (Map<String, Object>) value;
        }
        return new LinkedHashMap<String, Object>();
    }

    private static String getString(Map<String, Object> map, String key, String def) {
        Object value = map.get(key);
        return value == null ? def : String.valueOf(value);
    }

    private static boolean getBoolean(Map<String, Object> map, String key, boolean def) {
        Object value = map.get(key);
        if (value instanceof Boolean) return (Boolean) value;
        if (value == null) return def;
        return Boolean.parseBoolean(String.valueOf(value));
    }

    private static int getInt(Map<String, Object> map, String key, int def) {
        Object value = map.get(key);
        if (value instanceof Number) return ((Number) value).intValue();
        if (value == null) return def;
        try { return Integer.parseInt(String.valueOf(value).trim()); } catch (NumberFormatException e) { return def; }
    }

    private static double getDouble(Map<String, Object> map, String key, double def) {
        Object value = map.get(key);
        if (value instanceof Number) return ((Number) value).doubleValue();
        if (value == null) return def;
        try { return Double.parseDouble(String.valueOf(value).trim()); } catch (NumberFormatException e) { return def; }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
