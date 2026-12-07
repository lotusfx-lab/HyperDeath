package dev.hyperdeath.bukkit;

import dev.hyperdeath.common.config.SimpleYaml;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

public class LanguageManager {

    private final JavaPlugin plugin;
    private final Map<String, String> messages = new HashMap<String, String>();
    private String language = "en";

    public LanguageManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load(String languageCode) {
        this.language = (languageCode == null || languageCode.trim().isEmpty()) ? "en" : languageCode.trim().toLowerCase();
        messages.clear();
        saveDefault("en");
        saveDefault("ru");
        // load fallback then selected
        Map<String, Object> fallback = readYamlFile(new File(plugin.getDataFolder(), "languages/en.yml"));
        Map<String, Object> selected = readYamlFile(new File(plugin.getDataFolder(), "languages/" + this.language + ".yml"));
        flatten("", fallback, messages);
        flatten("", selected, messages);
    }

    public String get(String key) {
        String value = messages.get(key);
        return value != null ? value : "";
    }

    public String format(String key, Map<String, String> placeholders) {
        String msg = get(key);
        if (msg == null || msg.isEmpty()) return "";
        if (placeholders != null) {
            for (Map.Entry<String, String> e : placeholders.entrySet()) {
                msg = msg.replace("%" + e.getKey() + "%", e.getValue() == null ? "" : e.getValue());
            }
        }
        // prefix support
        String prefix = get("prefix");
        msg = msg.replace("%prefix%", prefix == null ? "" : prefix);
        return msg;
    }

    public String getLanguage() {
        return language;
    }

    private void saveDefault(String name) {
        File dir = new File(plugin.getDataFolder(), "languages");
        if (!dir.exists()) dir.mkdirs();
        File out = new File(dir, name + ".yml");
        if (out.exists()) return;
        InputStream in = plugin.getResource("languages/" + name + ".yml");
        if (in == null) return;
        try {
            Files.copy(in, out.toPath());
        } catch (IOException ignored) {
        } finally {
            try { in.close(); } catch (IOException ignored) {}
        }
    }

    private Map<String, Object> readYamlFile(File file) {
        if (!file.exists()) return new HashMap<String, Object>();
        Reader reader = null;
        try {
            reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
            return SimpleYaml.parse(reader);
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to read language file " + file.getName() + ": " + e.getMessage());
            return new HashMap<String, Object>();
        } finally {
            if (reader != null) try { reader.close(); } catch (IOException ignored) {}
        }
    }

    @SuppressWarnings("unchecked")
    private void flatten(String prefix, Map<String, Object> map, Map<String, String> out) {
        for (Map.Entry<String, Object> e : map.entrySet()) {
            String key = prefix.isEmpty() ? e.getKey() : prefix + "." + e.getKey();
            Object value = e.getValue();
            if (value instanceof Map) {
                flatten(key, (Map<String, Object>) value, out);
            } else {
                out.put(key, value == null ? "" : String.valueOf(value));
            }
        }
    }
}
