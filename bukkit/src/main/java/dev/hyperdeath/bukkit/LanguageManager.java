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
import java.util.Locale;
import java.util.Map;

public class LanguageManager {

    private final JavaPlugin plugin;
    private final Map<String, String> messages = new HashMap<String, String>();
    private final Map<String, Map<String, String>> localeCache = new HashMap<String, Map<String, String>>();
    private String language = "en";

    public LanguageManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load(String languageCode) {
        this.language = (languageCode == null || languageCode.trim().isEmpty()) ? "en" : languageCode.trim().toLowerCase();
        messages.clear();
        String[] builtIns = new String[]{"en","ru","es","de","fr","pt_br","pl","tr","it","uk","zh_cn"};
        for (String b : builtIns) saveDefault(b);
        // load fallback then selected
        Map<String, Object> fallback = readYamlFile(new File(plugin.getDataFolder(), "languages/en.yml"));
        flatten("", fallback, messages);
        if (!"auto".equals(this.language)) {
            Map<String, Object> selected = readYamlFile(new File(plugin.getDataFolder(), "languages/" + this.language + ".yml"));
            flatten("", selected, messages);
        }
        // preload built-ins for auto mode
        for (String b : builtIns) {
            localeCache.put(b, loadLocaleMap(b, fallback));
        }
    }

    private Map<String, String> loadLocaleMap(String code, Map<String, Object> fallback) {
        Map<String, String> out = new HashMap<String, String>();
        flatten("", fallback, out);
        if (!"en".equals(code)) {
            Map<String, Object> selected = readYamlFile(new File(plugin.getDataFolder(), "languages/" + code + ".yml"));
            flatten("", selected, out);
        }
        return out;
    }

    public String get(String key) {
        String value = messages.get(key);
        return value != null ? value : "";
    }

    public String format(String key, Map<String, String> placeholders) {
        return formatForLocale(null, key, placeholders);
    }

    public String formatForLocale(String locale, String key, Map<String, String> placeholders) {
        String msg = getForLocale(locale, key);
        if (msg == null || msg.isEmpty()) return "";
        if (placeholders != null) {
            for (Map.Entry<String, String> e : placeholders.entrySet()) {
                msg = msg.replace("%" + e.getKey() + "%", e.getValue() == null ? "" : e.getValue());
            }
        }
        String prefix = getForLocale(locale, "prefix");
        msg = msg.replace("%prefix%", prefix == null ? "" : prefix);
        return msg;
    }

    public String getForLocale(String locale, String key) {
        if ("auto".equals(this.language) && locale != null && !locale.isEmpty()) {
            String norm = normalizeLocale(locale);
            Map<String, String> map = localeCache.get(norm);
            if (map == null) {
                // try base language (e.g. pt from pt_br)
                String base = norm.contains("_") ? norm.substring(0, norm.indexOf('_')) : norm;
                map = localeCache.get(base);
            }
            if (map != null) {
                String v = map.get(key);
                if (v != null && !v.isEmpty()) return v;
            }
        }
        return get(key);
    }

    private static String normalizeLocale(String locale) {
        String l = locale.toLowerCase(Locale.ROOT).replace('-', '_');
        return l;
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
