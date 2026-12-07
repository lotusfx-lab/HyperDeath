package dev.hyperdeath.bukkit;

import dev.hyperdeath.common.config.SimpleYaml;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerSettingsStore {

    private final JavaPlugin plugin;
    private final File file;
    private final Map<UUID, Boolean> deathMessagesVisible = new HashMap<UUID, Boolean>();

    public PlayerSettingsStore(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "player-settings.yml");
    }

    public synchronized void load() {
        deathMessagesVisible.clear();
        if (!file.exists()) return;
        Reader reader = null;
        try {
            reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
            Map<String, Object> root = SimpleYaml.parse(reader);
            Object playersObj = root.get("death-messages");
            if (playersObj instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) playersObj;
                for (Map.Entry<String, Object> e : map.entrySet()) {
                    try {
                        UUID uuid = UUID.fromString(e.getKey());
                        boolean val = Boolean.parseBoolean(String.valueOf(e.getValue()));
                        deathMessagesVisible.put(uuid, val);
                    } catch (Exception ignored) {}
                }
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to load player-settings.yml: " + e.getMessage());
        } finally {
            if (reader != null) try { reader.close(); } catch (Exception ignored) {}
        }
    }

    public synchronized void save() {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        Map<String, Object> root = new LinkedHashMap<String, Object>();
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        for (Map.Entry<UUID, Boolean> e : deathMessagesVisible.entrySet()) {
            map.put(e.getKey().toString(), e.getValue());
        }
        root.put("death-messages", map);
        Writer writer = null;
        try {
            writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
            writer.write(SimpleYaml.toYaml(root));
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to save player-settings.yml: " + e.getMessage());
        } finally {
            if (writer != null) try { writer.close(); } catch (Exception ignored) {}
        }
    }

    public synchronized boolean isDeathMessagesVisible(UUID uuid) {
        Boolean v = deathMessagesVisible.get(uuid);
        return v == null ? true : v.booleanValue();
    }

    public synchronized void setDeathMessagesVisible(UUID uuid, boolean visible) {
        deathMessagesVisible.put(uuid, visible);
    }

    public synchronized Map<UUID, Boolean> snapshot() {
        return Collections.unmodifiableMap(new HashMap<UUID, Boolean>(deathMessagesVisible));
    }
}
