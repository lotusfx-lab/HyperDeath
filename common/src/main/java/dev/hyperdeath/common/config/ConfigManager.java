package dev.hyperdeath.common.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Loads and saves HyperDeath configuration using a platform-agnostic YAML subset.
 */
public class ConfigManager {

    private final File configFile;
    private final HyperDeathConfig config = new HyperDeathConfig();

    public ConfigManager(File dataFolder) {
        this.configFile = new File(dataFolder, "config.yml");
    }

    public HyperDeathConfig getConfig() {
        return config;
    }

    public File getConfigFile() {
        return configFile;
    }

    public void load() throws IOException {
        File parent = configFile.getParentFile();
        if (parent != null && !parent.exists()) {
            //noinspection ResultOfMethodCallIgnored
            parent.mkdirs();
        }
        if (!configFile.exists()) {
            saveDefault();
        }
        Reader reader = new InputStreamReader(new FileInputStream(configFile), StandardCharsets.UTF_8);
        try {
            Map<String, Object> map = SimpleYaml.parse(reader);
            config.loadFromMap(map);
        } finally {
            try { reader.close(); } catch (IOException ignored) {}
        }
    }

    public void saveDefault() throws IOException {
        File parent = configFile.getParentFile();
        if (parent != null && !parent.exists()) {
            //noinspection ResultOfMethodCallIgnored
            parent.mkdirs();
        }
        Writer writer = new OutputStreamWriter(new FileOutputStream(configFile), StandardCharsets.UTF_8);
        try {
            writer.write(defaultConfig());
        } finally {
            try { writer.close(); } catch (IOException ignored) {}
        }
    }

    public static String defaultConfig() {
        return "# HyperDeath - platform & version agnostic death management\n"
                + "# Works across Bukkit-family servers (1.8 - 26.3) with a platform-agnostic core.\n"
                + "\n"
                + "enabled: true\n"
                + "# Language file from plugins/HyperDeath/languages/<language>.yml (built-ins: en, ru)\n"
                + "language: en\n"
                + "\n"
                + "death:\n"
                + "  # AUTO_RESPAWN: allow vanilla death then respawn instantly.\n"
                + "  # CANCEL_DAMAGE: cancel lethal damage and run a custom death flow (no death screen).\n"
                + "  # VANILLA: do nothing.\n"
                + "  mode: AUTO_RESPAWN\n"
                + "  # Best-effort client-side death screen bypass (uses packets when available).\n"
                + "  bypass-death-screen: true\n"
                + "  # Delay in ticks before respawn handling (0 = immediate).\n"
                + "  respawn-delay-ticks: 1\n"
                + "  # Health/food restored after respawn.\n"
                + "  respawn-health: 20.0\n"
                + "  respawn-food-level: 20\n"
                + "  respawn-saturation: 5.0\n"
                + "  # Death handling options (used mainly by CANCEL_DAMAGE mode).\n"
                + "  keep-inventory: false\n"
                + "  keep-experience: false\n"
                + "  clear-drops: false\n"
                + "  # Hide vanilla death message (AUTO_RESPAWN mode) so HyperDeath can send its own.\n"
                + "  suppress-vanilla-death-message: true\n"
                + "\n"
                + "respawn:\n"
                + "  # BED: bed/spawn anchor if available, else world spawn.\n"
                + "  # WORLD_SPAWN: world spawn.\n"
                + "  # LOCATION: fixed coordinates below.\n"
                + "  # DEATH_LOCATION: where the player died.\n"
                + "  location-mode: BED\n"
                + "  world: \"\"\n"
                + "  x: 0.0\n"
                + "  y: 64.0\n"
                + "  z: 0.0\n"
                + "  yaw: 0.0\n"
                + "  pitch: 0.0\n"
                + "\n"
                + "effects:\n"
                + "  clear-potion-effects: false\n"
                + "  clear-fire: true\n"
                + "  clear-fall-distance: true\n"
                + "  restore-food: true\n"
                + "\n"
                + "messages:\n"
                + "  enabled: true\n"
                + "  # Enable HyperDeath's own death messages (cause-based, from language file).\n"
                + "  death-messages-enabled: true\n"
                + "  # Where to show the death message (can enable multiple).\n"
                + "  use-chat: true\n"
                + "  use-actionbar: false\n"
                + "  use-title: false\n"
                + "  # Legacy override (empty = use language/cause message).\n"
                + "  death-chat: \"\"\n"
                + "  death-actionbar: \"&cYou died. &7Respawning...\"\n"
                + "  respawn-chat: \"\"\n"
                + "  respawn-title: \"\"\n"
                + "  respawn-subtitle: \"\"\n"
                + "  # Bukkit sound name (e.g. ENTITY_PLAYER_LEVELUP). Empty disables.\n"
                + "  respawn-sound: \"\"\n"
                + "\n"
                + "rules:\n"
                + "  # Per-world rules. Empty enabled-worlds means all worlds enabled.\n"
                + "  enabled-worlds: []\n"
                + "  disabled-worlds: []\n"
                + "  # Per-cause death message rules (use DamageCause names or special keys like player-attack).\n"
                + "  # Empty enabled-causes means all causes enabled.\n"
                + "  enabled-causes: []\n"
                + "  disabled-causes: []\n"
                + "\n"
                + "advanced:\n"
                + "  # Use PacketEvents for packet-level client-side handling when available.\n"
                + "  use-packets: true\n"
                + "  # Hide death-related system chat packets for players who toggled death messages off.\n"
                + "  hide-death-packets-for-opted-out-players: true\n"
                + "  debug: false\n";
    }
}
