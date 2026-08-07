package com.example.mosscarpet;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.List;

public final class MossRemoveCommand implements CommandExecutor, TabCompleter {

    private final MossCarpetPlugin plugin;

    public MossRemoveCommand(MossCarpetPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("mosscarpet.admin")) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to use this command.");
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage(ChatColor.RED + "Usage: /mossremove <offlineplayer>");
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            sender.sendMessage(ChatColor.RED + "That player has never played on this server.");
            return true;
        }

        boolean removed = plugin.removeAllowedPlayer(target.getUniqueId());
        if (removed) {
            sender.sendMessage(ChatColor.RED + displayName(target) + " can no longer pass through Moss Carpet.");
        } else {
            sender.sendMessage(ChatColor.YELLOW + displayName(target) + " was not on the allowed list.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }
        String partial = args[0].toLowerCase();
        List<String> names = new ArrayList<>();
        for (org.bukkit.entity.Player online : Bukkit.getOnlinePlayers()) {
            if (online.getName().toLowerCase().startsWith(partial)) {
                names.add(online.getName());
            }
        }
        return names;
    }

    private String displayName(OfflinePlayer player) {
        String name = player.getName();
        return name != null ? name : player.getUniqueId().toString();
    }
}
