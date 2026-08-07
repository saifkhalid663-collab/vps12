package com.example.mosscarpet;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public final class MossMoveListener implements Listener {

    private final MossCarpetPlugin plugin;

    public MossMoveListener(MossCarpetPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        // Only bother re-checking when the player actually moved to a new block.
        if (!event.hasChangedBlock()) {
            return;
        }

        Player player = event.getPlayer();
        if (plugin.isAllowed(player.getUniqueId())) {
            return;
        }

        Location to = event.getTo();
        if (to == null) {
            return;
        }

        if (!isMossCarpet(to.getBlock())) {
            return;
        }

        // Send the player back to where they came from.
        Location from = event.getFrom();
        event.setTo(from);
        player.teleport(from);

        player.spigot().sendMessage(ChatMessageType.ACTION_BAR,
                TextComponent.fromLegacyText(plugin.getDenyMessage()));
    }

    private boolean isMossCarpet(Block block) {
        Material type = block.getType();
        if (type == Material.MOSS_CARPET) {
            return true;
        }
        // Pale Moss Carpet was added in 1.21.2 ("Winter Drop"); guard with
        // a name check so this still compiles against older Paper APIs.
        return type.name().equals("PALE_MOSS_CARPET");
    }
}
