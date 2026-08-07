package com.example.mosscarpet;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class MossCarpetPlugin extends JavaPlugin {

    private final Set<UUID> allowedPlayers = new HashSet<>();
    private String denyMessage = "&cYou are not allowed to pass this Moss Carpet!";

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadConfigValues();

        getServer().getPluginManager().registerEvents(new MossMoveListener(this), this);

        MossAddCommand addCommand = new MossAddCommand(this);
        getCommand("mossadd").setExecutor(addCommand);
        getCommand("mossadd").setTabCompleter(addCommand);

        MossRemoveCommand removeCommand = new MossRemoveCommand(this);
        getCommand("mossremove").setExecutor(removeCommand);
        getCommand("mossremove").setTabCompleter(removeCommand);

        getLogger().info("MossCarpetPlugin enabled. " + allowedPlayers.size() + " player(s) whitelisted.");
    }

    @Override
    public void onDisable() {
        getLogger().info("MossCarpetPlugin disabled.");
    }

    private void loadConfigValues() {
        FileConfiguration config = getConfig();

        denyMessage = ChatColor.translateAlternateColorCodes('&',
                config.getString("deny-message", "&cYou are not allowed to pass this Moss Carpet!"));

        allowedPlayers.clear();
        for (String raw : config.getStringList("allowed-players")) {
            try {
                allowedPlayers.add(UUID.fromString(raw));
            } catch (IllegalArgumentException ex) {
                getLogger().warning("Skipping invalid UUID in config: " + raw);
            }
        }
    }

    public void persistAllowedPlayers() {
        getConfig().set("allowed-players",
                allowedPlayers.stream().map(UUID::toString).toList());
        saveConfig();
    }

    public boolean addAllowedPlayer(UUID uuid) {
        boolean added = allowedPlayers.add(uuid);
        if (added) {
            persistAllowedPlayers();
        }
        return added;
    }

    public boolean removeAllowedPlayer(UUID uuid) {
        boolean removed = allowedPlayers.remove(uuid);
        if (removed) {
            persistAllowedPlayers();
        }
        return removed;
    }

    public boolean isAllowed(UUID uuid) {
        return allowedPlayers.contains(uuid);
    }

    public String getDenyMessage() {
        return denyMessage;
    }
}
