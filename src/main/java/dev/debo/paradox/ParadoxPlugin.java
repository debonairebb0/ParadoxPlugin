package dev.debo.paradox;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.WorldCreator;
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
            getLogger().severe("Could not create the Paradox world!");
            return;
        }

        getLogger().info("Paradox world loaded successfully!");
    }

    @Override
    public void onDisable() {
        getLogger().info("Paradox shutting down.");
    }
}
