package com.relaymann.entityhunters;

import com.relaymann.entityhunters.storage.DatabaseManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class EntityHuntersPlugin extends JavaPlugin {
    private DatabaseManager database;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!verifyRequiredPlugins()) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        try {
            database = new DatabaseManager(this);
            database.open();
        } catch (Exception exception) {
            getLogger().severe("Could not initialize the Entity Hunters database: " + exception.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        Objects.requireNonNull(getCommand("entityhunters"), "entityhunters command missing from plugin.yml")
                .setExecutor(this::handleCommand);

        getLogger().info("Entity Hunters enabled. Database initialized; entity systems are being built.");
    }

    @Override
    public void onDisable() {
        if (database != null) {
            database.close();
        }
    }

    private boolean verifyRequiredPlugins() {
        String[] required = {"ModelEngine", "packetevents", "PlaceholderAPI", "MythicMobs"};
        for (String pluginName : required) {
            if (getServer().getPluginManager().getPlugin(pluginName) == null) {
                getLogger().severe("Missing required dependency: " + pluginName);
                return false;
            }
        }
        return true;
    }

    private boolean handleCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("status")) {
            sender.sendMessage("§8[§cEntity Hunters§8] §7Version: §f" + getPluginMeta().getVersion());
            sender.sendMessage("§7Categories: §fAnomalies, Classics, Realistic, Ghosts");
            sender.sendMessage("§7WorldGuard: §f" + (getServer().getPluginManager().getPlugin("WorldGuard") != null ? "detected" : "not installed"));
            sender.sendMessage("§7Entity spawning: §f" + getConfig().getBoolean("spawning.enabled", true));
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("entityhunters.admin")) {
                sender.sendMessage("§cYou do not have permission to do that.");
                return true;
            }
            reloadConfig();
            sender.sendMessage("§aEntity Hunters configuration reloaded.");
            return true;
        }

        sender.sendMessage("§cUsage: /" + label + " [status|reload]");
        return true;
    }
}
