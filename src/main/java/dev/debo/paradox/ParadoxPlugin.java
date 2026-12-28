
package dev.debo.paradox;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public final class ParadoxPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("Starting Paradox 0.3.0...");

        World world = Bukkit.getWorld("paradox_gen");

        if (world == null) {
            WorldCreator creator = new WorldCreator("paradox_gen");
            creator.generator(new ParadoxWorldGenerator());
            world = creator.createWorld();
        }

        if (world == null) {
            getLogger().severe("Could not create Paradox generation world!");
            return;
        }

        world.setSpawnLocation(new Location(world, 0, 90, -8000));

        getLogger().info("Paradox generation world ready!");
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (command.getName().equalsIgnoreCase("paradox")) {

            sender.sendMessage("§5§lTHE PARADOX");
            sender.sendMessage("§7Version: 0.3.0");
            sender.sendMessage("§aPlugin is running!");

            World world = Bukkit.getWorld("paradox_gen");

            if (world != null) {
                sender.sendMessage("§aGeneration world: Loaded");
            }

            return true;
        }

        return false;
    }
}
