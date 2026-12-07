package dev.hyperdeath.bukkit.platform;

import dev.hyperdeath.common.platform.HyperDeathPlatform;
import dev.hyperdeath.common.platform.PlatformPlayer;
import dev.hyperdeath.common.platform.PlatformScheduler;
import dev.hyperdeath.common.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.logging.Logger;

public class BukkitPlatform implements HyperDeathPlatform {

    private final JavaPlugin plugin;
    private final PlatformScheduler scheduler;

    public BukkitPlatform(JavaPlugin plugin) {
        this.plugin = plugin;
        this.scheduler = new BukkitScheduler(plugin);
    }

    @Override
    public String getPlatformName() {
        return "Bukkit";
    }

    @Override
    public String getServerVersion() {
        return Bukkit.getServer().getVersion();
    }

    @Override
    public File getDataFolder() {
        return plugin.getDataFolder();
    }

    @Override
    public Logger getLogger() {
        return plugin.getLogger();
    }

    @Override
    public PlatformScheduler getScheduler() {
        return scheduler;
    }

    @Override
    public void sendTitle(PlatformPlayer platformPlayer, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        Player player = Bukkit.getPlayer(platformPlayer.getUniqueId());
        if (player == null) return;
        String t = MessageUtil.colorizeLegacy(title == null ? "" : title);
        String s = MessageUtil.colorizeLegacy(subtitle == null ? "" : subtitle);
        try {
            // Modern/Spigot 1.11+ signature: sendTitle(String, String, int, int, int)
            Method m = Player.class.getMethod("sendTitle", String.class, String.class, int.class, int.class, int.class);
            m.invoke(player, t, s, fadeIn, stay, fadeOut);
            return;
        } catch (Throwable ignored) {
        }
        try {
            // Older Spigot signature: sendTitle(String, String)
            Method m = Player.class.getMethod("sendTitle", String.class, String.class);
            m.invoke(player, t, s);
        } catch (Throwable ignored) {
            // Last resort: chat fallback
            if (!t.isEmpty()) player.sendMessage(t);
            if (!s.isEmpty()) player.sendMessage(s);
        }
    }

    @Override
    public void playSound(PlatformPlayer platformPlayer, String soundName) {
        if (soundName == null || soundName.trim().isEmpty()) return;
        Player player = Bukkit.getPlayer(platformPlayer.getUniqueId());
        if (player == null) return;
        String name = soundName.trim().toUpperCase().replace('.', '_');
        try {
            Sound sound = Sound.valueOf(name);
            player.playSound(player.getLocation(), sound, 1.0F, 1.0F);
        } catch (Throwable ignored) {
            // Sound names differ across versions; ignore invalid names safely.
        }
    }

    public static void sendActionBarCompat(Player player, String message) {
        String colored = MessageUtil.colorizeLegacy(message);
        // Try Paper/modern Adventure-less Spigot API via reflection (1.9+ Spigot)
        try {
            Class<?> chatMessageTypeClass = Class.forName("net.md_5.bungee.api.ChatMessageType");
            Object actionBar = chatMessageTypeClass.getField("ACTION_BAR").get(null);
            Class<?> baseComponentClass = Class.forName("net.md_5.bungee.api.chat.BaseComponent");
            Class<?> textComponentClass = Class.forName("net.md_5.bungee.api.chat.TextComponent");
            Constructor<?> ctor = textComponentClass.getConstructor(String.class);
            Object component = ctor.newInstance(colored);
            Method spigotMethod = Player.class.getMethod("spigot");
            Object spigot = spigotMethod.invoke(player);
            Method sendMessage = spigot.getClass().getMethod("sendMessage", chatMessageTypeClass, baseComponentClass);
            sendMessage.invoke(spigot, actionBar, component);
            return;
        } catch (Throwable ignored) {
        }
        // Fallback: chat
        player.sendMessage(colored);
    }

    public JavaPlugin getPlugin() {
        return plugin;
    }
}
