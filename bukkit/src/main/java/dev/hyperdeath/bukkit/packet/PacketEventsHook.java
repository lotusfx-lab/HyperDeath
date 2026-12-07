package dev.hyperdeath.bukkit.packet;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSystemChatMessage;
import dev.hyperdeath.bukkit.HyperDeathBukkitPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TranslatableComponent;
import org.bukkit.entity.Player;

public class PacketEventsHook extends PacketListenerAbstract {

    private final HyperDeathBukkitPlugin plugin;

    public PacketEventsHook(HyperDeathBukkitPlugin plugin) {
        super(PacketListenerPriority.HIGHEST);
        this.plugin = plugin;
    }

    public void register() {
        PacketEvents.getAPI().getEventManager().registerListener(this);
    }

    public void unregister() {
        try {
            PacketEvents.getAPI().getEventManager().unregisterListener(this);
        } catch (Throwable ignored) {}
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        try {
            if (!plugin.getCore().getConfig().isEnabled()) return;

            // 1) Client-side death screen bypass (DEATH_COMBAT_EVENT).
            if (event.getPacketType() == PacketType.Play.Server.DEATH_COMBAT_EVENT) {
                if (plugin.getCore().getConfig().isBypassDeathScreen() && plugin.getCore().getConfig().isUsePackets()) {
                    // Cancel death screen packet for managed players.
                    // For AUTO_RESPAWN mode this prevents the red death screen flash.
                    if (shouldManageViewer(event)) {
                        event.setCancelled(true);
                    }
                }
                return;
            }

            // 2) Hide death-related system chat for players who opted out.
            if (event.getPacketType() == PacketType.Play.Server.SYSTEM_CHAT_MESSAGE) {
                if (!plugin.getCore().getConfig().isHideDeathPacketsForOptedOutPlayers()) return;
                Player viewer = getViewer(event);
                if (viewer == null) return;
                if (plugin.getPlayerSettings().isDeathMessagesVisible(viewer.getUniqueId())) return;

                WrapperPlayServerSystemChatMessage wrapper = new WrapperPlayServerSystemChatMessage(event);
                Component message = wrapper.getMessage();
                if (isDeathMessage(message)) {
                    event.setCancelled(true);
                }
            }
        } catch (Throwable t) {
            // Never break packet pipeline.
            if (plugin.getCore().getConfig().isDebug()) {
                plugin.getLogger().warning("[HyperDeath][DEBUG] Packet hook error: " + t.getMessage());
            }
        }
    }

    private boolean shouldManageViewer(PacketSendEvent event) {
        Player viewer = getViewer(event);
        if (viewer == null) return true; // be safe
        return !viewer.hasPermission("hyperdeath.exempt");
    }

    private Player getViewer(PacketSendEvent event) {
        Object p = event.getPlayer();
        if (p instanceof Player) return (Player) p;
        return null;
    }

    private boolean isDeathMessage(Component component) {
        if (component == null) return false;
        if (component instanceof TranslatableComponent) {
            String key = ((TranslatableComponent) component).key();
            if (key != null && key.startsWith("death.")) return true;
        }
        // Check children
        for (Component child : component.children()) {
            if (isDeathMessage(child)) return true;
        }
        return false;
    }
}
