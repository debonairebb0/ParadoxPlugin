package dev.debo.paradox;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public final class ParadoxPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("Paradox 0.2.0 starting...");

        World world = Bukkit.getWorld("paradox");

        if (world == null) {
            world = new WorldCreator("paradox").createWorld();
        }

        if (world == null) {
            getLogger().severe("Could not create Paradox world!");
            return;
        }

        getLogger().info("Paradox world loaded!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command,
                             String label, String[] args) {

        if (command.getName().equalsIgnoreCase("paradox")) {
            sender.sendMessage("§5§lTHE PARADOX");
            sender.sendMessage("§7Version: 0.2.0");
            sender.sendMessage("§aPlugin is running!");
            sender.sendMessage("§7World: paradox");
            return true;
        }

        return false;
    }
}
