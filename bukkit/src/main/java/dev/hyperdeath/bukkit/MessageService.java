package dev.hyperdeath.bukkit;

import dev.hyperdeath.common.util.MessageUtil;
import net.kyori.adventure.platform.bukkit.BukkitAudiences;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;

public class MessageService {

    private final JavaPlugin plugin;
    private final BukkitAudiences audiences;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    private final LegacyComponentSerializer legacy = LegacyComponentSerializer.legacySection();
    private final boolean placeholderApi;

    public MessageService(JavaPlugin plugin) {
        this.plugin = plugin;
        this.audiences = BukkitAudiences.create(plugin);
        this.placeholderApi = Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null;
    }

    public void close() {
        try { audiences.close(); } catch (Throwable ignored) {}
    }

    public String applyPlaceholders(Player player, String message, Map<String, String> placeholders) {
        if (message == null) return "";
        String out = message;
        if (placeholders != null) {
            for (Map.Entry<String, String> e : placeholders.entrySet()) {
                out = out.replace("%" + e.getKey() + "%", e.getValue() == null ? "" : e.getValue());
            }
        }
        if (placeholderApi && player != null) {
            try {
                Class<?> papi = Class.forName("me.clip.placeholderapi.PlaceholderAPI");
                java.lang.reflect.Method m = papi.getMethod("setPlaceholders", org.bukkit.OfflinePlayer.class, String.class);
                Object r = m.invoke(null, player, out);
                if (r instanceof String) out = (String) r;
            } catch (Throwable ignored) {
            }
        }
        return out;
    }

    public Component parse(String message) {
        if (message == null || message.isEmpty()) return Component.empty();
        // If it looks like MiniMessage tags, parse as MiniMessage; also support legacy & codes.
        String normalized = message.replace('§', '&');
        if (normalized.indexOf('<') >= 0 && normalized.indexOf('>') > normalized.indexOf('<')) {
            // Convert legacy & codes to minimessage-friendly? easier: convert legacy section to plain then parse minimessage.
            // We'll first translate & codes into section signs for legacy-only parts by using a hybrid approach.
            try {
                return miniMessage.deserialize(replaceLegacyWithMiniMessage(normalized));
            } catch (Throwable ignored) {
                return legacy.deserialize(MessageUtil.colorizeLegacy(normalized));
            }
        }
        return legacy.deserialize(MessageUtil.colorizeLegacy(normalized));
    }

    public void sendChat(Player player, String message) {
        if (player == null || message == null || message.isEmpty()) return;
        audiences.player(player).sendMessage(parse(message));
    }

    public void sendActionBar(Player player, String message) {
        if (player == null || message == null || message.isEmpty()) return;
        audiences.player(player).sendActionBar(parse(message));
    }

    public void sendTitle(Player player, String title, String subtitle) {
        if (player == null) return;
        Component t = parse(title == null ? "" : title);
        Component s = parse(subtitle == null ? "" : subtitle);
        audiences.player(player).sendTitlePart(net.kyori.adventure.title.TitlePart.TITLE, t);
        audiences.player(player).sendTitlePart(net.kyori.adventure.title.TitlePart.SUBTITLE, s);
    }

    public boolean isPlaceholderApi() {
        return placeholderApi;
    }

    /**
     * Minimal legacy '&' to MiniMessage conversion for common codes.
     */
    private static String replaceLegacyWithMiniMessage(String input) {
        String s = input;
        s = s.replace("&0", "<black>").replace("&1", "<dark_blue>").replace("&2", "<dark_green>")
                .replace("&3", "<dark_aqua>").replace("&4", "<dark_red>").replace("&5", "<dark_purple>")
                .replace("&6", "<gold>").replace("&7", "<gray>").replace("&8", "<dark_gray>")
                .replace("&9", "<blue>").replace("&a", "<green>").replace("&b", "<aqua>")
                .replace("&c", "<red>").replace("&d", "<light_purple>").replace("&e", "<yellow>")
                .replace("&f", "<white>")
                .replace("&k", "<obfuscated>").replace("&l", "<bold>").replace("&m", "<strikethrough>")
                .replace("&n", "<underlined>").replace("&o", "<italic>").replace("&r", "<reset>");
        // also uppercase
        s = s.replace("&A", "<green>").replace("&B", "<aqua>")
                .replace("&C", "<red>").replace("&D", "<light_purple>").replace("&E", "<yellow>")
                .replace("&F", "<white>").replace("&K", "<obfuscated>").replace("&L", "<bold>")
                .replace("&M", "<strikethrough>").replace("&N", "<underlined>").replace("&O", "<italic>")
                .replace("&R", "<reset>");
        return s;
    }
}
