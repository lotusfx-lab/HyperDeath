package dev.hyperdeath.common.config;

import dev.hyperdeath.common.model.DeathMode;
import dev.hyperdeath.common.model.RespawnLocationMode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Platform-agnostic configuration for HyperDeath.
 * All values have safe defaults so the plugin works out of the box.
 */
public class HyperDeathConfig {

    private boolean enabled = true;
    private String language = "en";

    // death
    private DeathMode deathMode = DeathMode.AUTO_RESPAWN;
    private boolean bypassDeathScreen = true;
    private int respawnDelayTicks = 1;
    private double respawnHealth = 20.0D;
    private int respawnFoodLevel = 20;
    private float respawnSaturation = 5.0F;
    private int respawnInvulnerabilityTicks = 40;
    private boolean keepInventory = false;
    private boolean keepExperience = false;
    private boolean clearDrops = false;
    private boolean suppressVanillaDeathMessage = true;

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

    // messages
    private boolean messagesEnabled = true;
    private boolean deathMessagesEnabled = true;
    private boolean useActionbar = true;
    private boolean useChat = false;
    private boolean useTitle = false;
    private String deathChatMessage = ""; // legacy override; empty = use language cause message
    private String deathActionbarMessage = "<red>You died.</red> <gray>Respawning...";
    private String respawnChatMessage = "";
    private String respawnTitle = "";
    private String respawnSubtitle = "";
    private String respawnSound = "";
    private int titleFadeIn = 5;
    private int titleStay = 40;
    private int titleFadeOut = 10;

    // advanced
    private boolean usePackets = true;
    private boolean hideDeathPacketsForOptedOutPlayers = true;
    private boolean debug = false;

    // rules
    private Set<String> enabledWorlds = new HashSet<String>();
    private Set<String> disabledWorlds = new HashSet<String>();
    private Set<String> enabledCauses = new HashSet<String>();
    private Set<String> disabledCauses = new HashSet<String>();

    public boolean isEnabled() { return enabled; }
    public String getLanguage() { return language; }
    public DeathMode getDeathMode() { return deathMode; }
    public boolean isBypassDeathScreen() { return bypassDeathScreen; }
    public int getRespawnDelayTicks() { return respawnDelayTicks; }
    public double getRespawnHealth() { return respawnHealth; }
    public int getRespawnFoodLevel() { return respawnFoodLevel; }
    public float getRespawnSaturation() { return respawnSaturation; }
    public int getRespawnInvulnerabilityTicks() { return respawnInvulnerabilityTicks; }
    public boolean isKeepInventory() { return keepInventory; }
    public boolean isKeepExperience() { return keepExperience; }
    public boolean isClearDrops() { return clearDrops; }
    public boolean isSuppressVanillaDeathMessage() { return suppressVanillaDeathMessage; }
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
    public boolean isDeathMessagesEnabled() { return deathMessagesEnabled; }
    public boolean isUseActionbar() { return useActionbar; }
    public boolean isUseChat() { return useChat; }
    public boolean isUseTitle() { return useTitle; }
    public String getDeathChatMessage() { return deathChatMessage; }
    public String getDeathActionbarMessage() { return deathActionbarMessage; }
    public String getRespawnChatMessage() { return respawnChatMessage; }
    public String getRespawnTitle() { return respawnTitle; }
    public String getRespawnSubtitle() { return respawnSubtitle; }
    public String getRespawnSound() { return respawnSound; }
    public int getTitleFadeIn() { return titleFadeIn; }
    public int getTitleStay() { return titleStay; }
    public int getTitleFadeOut() { return titleFadeOut; }
    public boolean isUsePackets() { return usePackets; }
    public boolean isHideDeathPacketsForOptedOutPlayers() { return hideDeathPacketsForOptedOutPlayers; }
    public boolean isDebug() { return debug; }

    public boolean isWorldEnabled(String worldName) {
        if (worldName == null) return true;
        String w = worldName.toLowerCase(Locale.ROOT);
        if (!disabledWorlds.isEmpty() && disabledWorlds.contains(w)) return false;
        if (!enabledWorlds.isEmpty()) return enabledWorlds.contains(w);
        return true;
    }

    public boolean isCauseMessageEnabled(String causeKey) {
        if (causeKey == null) return true;
        String c = causeKey.toUpperCase(Locale.ROOT);
        String c2 = causeKey.toLowerCase(Locale.ROOT);
        if (disabledCauses.contains(c) || disabledCauses.contains(c2)) return false;
        if (!enabledCauses.isEmpty()) {
            return enabledCauses.contains(c) || enabledCauses.contains(c2);
        }
        return true;
    }

    public Set<String> getEnabledWorlds() { return Collections.unmodifiableSet(enabledWorlds); }
    public Set<String> getDisabledWorlds() { return Collections.unmodifiableSet(disabledWorlds); }
    public Set<String> getEnabledCauses() { return Collections.unmodifiableSet(enabledCauses); }
    public Set<String> getDisabledCauses() { return Collections.unmodifiableSet(disabledCauses); }

    public void loadFromMap(Map<String, Object> root) {
        this.enabled = getBoolean(root, "enabled", enabled);
        this.language = getString(root, "language", language);

        Map<String, Object> death = getSection(root, "death");
        this.deathMode = DeathMode.fromString(getString(death, "mode", deathMode.name()));
        this.bypassDeathScreen = getBoolean(death, "bypass-death-screen", bypassDeathScreen);
        this.respawnDelayTicks = Math.max(0, getInt(death, "respawn-delay-ticks", respawnDelayTicks));
        this.respawnHealth = getDouble(death, "respawn-health", respawnHealth);
        this.respawnFoodLevel = clamp(getInt(death, "respawn-food-level", respawnFoodLevel), 0, 20);
        this.respawnSaturation = (float) getDouble(death, "respawn-saturation", respawnSaturation);
        this.respawnInvulnerabilityTicks = Math.max(0, getInt(death, "respawn-invulnerability-ticks", respawnInvulnerabilityTicks));
        this.keepInventory = getBoolean(death, "keep-inventory", keepInventory);
        this.keepExperience = getBoolean(death, "keep-experience", keepExperience);
        this.clearDrops = getBoolean(death, "clear-drops", clearDrops);
        this.suppressVanillaDeathMessage = getBoolean(death, "suppress-vanilla-death-message", suppressVanillaDeathMessage);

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
        this.deathMessagesEnabled = getBoolean(messages, "death-messages-enabled", deathMessagesEnabled);
        this.useActionbar = getBoolean(messages, "use-actionbar", useActionbar);
        this.useChat = getBoolean(messages, "use-chat", useChat);
        this.useTitle = getBoolean(messages, "use-title", useTitle);
        this.deathChatMessage = getString(messages, "death-chat", deathChatMessage);
        this.deathActionbarMessage = getString(messages, "death-actionbar", deathActionbarMessage);
        this.respawnChatMessage = getString(messages, "respawn-chat", respawnChatMessage);
        this.respawnTitle = getString(messages, "respawn-title", respawnTitle);
        this.respawnSubtitle = getString(messages, "respawn-subtitle", respawnSubtitle);
        this.respawnSound = getString(messages, "respawn-sound", respawnSound);
        this.titleFadeIn = Math.max(0, getInt(messages, "title-fade-in", titleFadeIn));
        this.titleStay = Math.max(0, getInt(messages, "title-stay", titleStay));
        this.titleFadeOut = Math.max(0, getInt(messages, "title-fade-out", titleFadeOut));

        Map<String, Object> advanced = getSection(root, "advanced");
        this.usePackets = getBoolean(advanced, "use-packets", usePackets);
        this.hideDeathPacketsForOptedOutPlayers = getBoolean(advanced, "hide-death-packets-for-opted-out-players", hideDeathPacketsForOptedOutPlayers);
        this.debug = getBoolean(advanced, "debug", debug);

        Map<String, Object> rules = getSection(root, "rules");
        this.enabledWorlds = toStringSet(getListOrString(rules, "enabled-worlds"));
        this.disabledWorlds = toStringSet(getListOrString(rules, "disabled-worlds"));
        this.enabledCauses = toStringSet(getListOrString(rules, "enabled-causes"));
        this.disabledCauses = toStringSet(getListOrString(rules, "disabled-causes"));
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

    private static List<String> getListOrString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        List<String> out = new ArrayList<String>();
        if (value instanceof List) {
            for (Object o : (List<?>) value) {
                if (o != null) {
                    String s = String.valueOf(o).trim();
                    if (!s.isEmpty()) out.add(s);
                }
            }
        } else if (value instanceof String) {
            String s = ((String) value).trim();
            if (!s.isEmpty()) {
                String[] parts = s.split(",");
                for (String p : parts) {
                    String t = p.trim();
                    if (!t.isEmpty()) out.add(t);
                }
            }
        }
        return out;
    }

    private static Set<String> toStringSet(List<String> list) {
        Set<String> out = new HashSet<String>();
        for (String s : list) {
            if (s == null) continue;
            String t = s.trim();
            if (t.isEmpty()) continue;
            out.add(t.toLowerCase(Locale.ROOT));
            out.add(t.toUpperCase(Locale.ROOT));
        }
        return out;
    }
}
