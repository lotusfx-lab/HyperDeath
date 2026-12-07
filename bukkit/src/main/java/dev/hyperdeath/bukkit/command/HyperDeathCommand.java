package dev.hyperdeath.bukkit.command;

import dev.hyperdeath.common.HyperDeathCore;
import dev.hyperdeath.common.config.HyperDeathConfig;
import dev.hyperdeath.common.model.DeathMode;
import dev.hyperdeath.common.util.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class HyperDeathCommand implements CommandExecutor, TabCompleter {

    private final HyperDeathCore core;

    public HyperDeathCommand(HyperDeathCore core) {
        this.core = core;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("hyperdeath.admin")) {
            sender.sendMessage(color("&cYou do not have permission."));
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("info")) {
            HyperDeathConfig cfg = core.getConfig();
            sender.sendMessage(color("&6&lHyperDeath &7- platform/version agnostic death management"));
            sender.sendMessage(color("&7Mode: &f" + cfg.getDeathMode().name()));
            sender.sendMessage(color("&7Bypass death screen: &f" + cfg.isBypassDeathScreen()));
            sender.sendMessage(color("&7Respawn location: &f" + cfg.getRespawnLocationMode().name()));
            sender.sendMessage(color("&7Use packets: &f" + cfg.isUsePackets()));
            sender.sendMessage(color("&7Config: &f" + core.getPlatform().getDataFolder().getAbsolutePath() + "/config.yml"));
            sender.sendMessage(color("&7Use &f/" + label + " reload &7to reload config."));
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            core.reload();
            sender.sendMessage(color("&aHyperDeath config reloaded. Mode: &f" + core.getConfig().getDeathMode().name()));
            return true;
        }

        sender.sendMessage(color("&cUsage: /" + label + " <info|reload>"));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("hyperdeath.admin")) return Collections.emptyList();
        if (args.length == 1) {
            return filter(Arrays.asList("info", "reload"), args[0]);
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
