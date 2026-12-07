package dev.hyperdeath.bukkit.command;

import dev.hyperdeath.bukkit.HyperDeathBukkitPlugin;
import dev.hyperdeath.common.config.HyperDeathConfig;
import dev.hyperdeath.common.util.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HyperDeathCommand implements CommandExecutor, TabCompleter {

    private final HyperDeathBukkitPlugin plugin;

    public HyperDeathCommand(HyperDeathBukkitPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("info")) {
            if (!sender.hasPermission("hyperdeath.admin")) {
                send(sender, "no-permission", null);
                return true;
            }
            HyperDeathConfig cfg = plugin.getCore().getConfig();
            sender.sendMessage(color("&6&lHyperDeath &7- version & platform agnostic death management"));
            sender.sendMessage(color("&7Mode: &f" + cfg.getDeathMode().name()));
            sender.sendMessage(color("&7Language: &f" + plugin.getLanguageManager().getLanguage()));
            sender.sendMessage(color("&7Bypass death screen: &f" + cfg.isBypassDeathScreen()));
            sender.sendMessage(color("&7Respawn location: &f" + cfg.getRespawnLocationMode().name()));
            sender.sendMessage(color("&7Packets: &f" + cfg.isUsePackets() + " &7(PacketEvents: " + plugin.isPacketEventsPresent() + ")"));
            sender.sendMessage(color("&7PAPI: &f" + plugin.getMessageService().isPlaceholderApi()));
            sender.sendMessage(color("&7Use &f/" + label + " reload&7, &f/" + label + " messages <on|off|toggle>"));
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("hyperdeath.admin")) {
                send(sender, "no-permission", null);
                return true;
            }
            plugin.reloadAll();
            Map<String, String> ph = new HashMap<String, String>();
            ph.put("mode", plugin.getCore().getConfig().getDeathMode().name());
            send(sender, "reload", ph);
            return true;
        }

        if (args[0].equalsIgnoreCase("messages") || args[0].equalsIgnoreCase("toggle")) {
            if (!(sender instanceof Player)) {
                send(sender, "player-only", null);
                return true;
            }
            Player player = (Player) sender;
            if (!player.hasPermission("hyperdeath.toggle")) {
                send(sender, "no-permission", null);
                return true;
            }
            boolean current = plugin.getPlayerSettings().isDeathMessagesVisible(player.getUniqueId());
            boolean next;
            if (args.length >= 2) {
                String v = args[1].toLowerCase();
                if (v.equals("on") || v.equals("true") || v.equals("show")) next = true;
                else if (v.equals("off") || v.equals("false") || v.equals("hide")) next = false;
                else next = !current;
            } else {
                next = !current;
            }
            plugin.getPlayerSettings().setDeathMessagesVisible(player.getUniqueId(), next);
            plugin.getPlayerSettings().save();
            send(sender, next ? "toggle.on" : "toggle.off", null);
            return true;
        }

        send(sender, "usage", null);
        return true;
    }

    private void send(CommandSender sender, String key, Map<String, String> placeholders) {
        String msg = plugin.getLanguageManager().format(key, placeholders);
        if (msg == null || msg.trim().isEmpty()) {
            msg = plugin.getLanguageManager().format("usage", placeholders);
        }
        if (sender instanceof Player) {
            plugin.getMessageService().sendChat((Player) sender, msg);
        } else {
            sender.sendMessage(MessageUtil.colorizeLegacy(msg.replace("<", "").replace(">", "")));
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> base = new ArrayList<String>();
            if (sender.hasPermission("hyperdeath.admin")) {
                base.add("info");
                base.add("reload");
            }
            if (sender.hasPermission("hyperdeath.toggle")) {
                base.add("messages");
            }
            return filter(base, args[0]);
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("messages") || args[0].equalsIgnoreCase("toggle"))) {
            return filter(Arrays.asList("on", "off", "toggle"), args[1]);
        }
        return Collections.emptyList();
    }

    private static List<String> filter(List<String> options, String prefix) {
        String p = prefix == null ? "" : prefix.toLowerCase();
        List<String> out = new ArrayList<String>();
        for (String option : options) {
            if (option.toLowerCase().startsWith(p)) out.add(option);
        }
        return out;
    }

    private static String color(String msg) {
        return MessageUtil.colorizeLegacy(msg);
    }
}
