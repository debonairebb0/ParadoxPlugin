
package dev.debo.paradox;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class ParadoxPlugin extends JavaPlugin {

    private World paradoxWorld;

    @Override
    public void onEnable() {
        getLogger().info("Starting Paradox 0.4.0...");

        paradoxWorld = Bukkit.getWorld("paradox_gen");

        if (paradoxWorld == null) {
            WorldCreator creator = new WorldCreator("paradox_gen");
            creator.generator(new ParadoxWorldGenerator());
            paradoxWorld = creator.createWorld();
        }

        if (paradoxWorld == null) {
            getLogger().severe("Could not load Paradox!");
            return;
        }

        // Temporary safe landing platform at the Citadel centre.
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                paradoxWorld.getBlockAt(x, 100, z)
                        .setType(Material.OBSIDIAN);
            }
        }

        getLogger().info("Paradox 0.4.0 ready!");
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (!command.getName().equalsIgnoreCase("paradox")) {
            return false;
        }

        if (args.length == 0) {
            sender.sendMessage("§5§l===== THE PARADOX =====");
            sender.sendMessage("§e/paradox info §7- World information");
            sender.sendMessage("§e/paradox regions §7- Region boundaries");
            sender.sendMessage("§e/paradox tp north");
            sender.sendMessage("§e/paradox tp east");
            sender.sendMessage("§e/paradox tp south");
            sender.sendMessage("§e/paradox tp west");
            sender.sendMessage("§e/paradox tp citadel");
            return true;
        }

        if (args[0].equalsIgnoreCase("info")) {
            sender.sendMessage("§5§l===== PARADOX INFO =====");
            sender.sendMessage("§7World: §dparadox_gen");
            sender.sendMessage("§7Centre: §fX: 0, Z: 0");
            sender.sendMessage("§7Regions: §f4");
            sender.sendMessage("§7Citadel: §fCentre of the dimension");
            sender.sendMessage("§7World boundaries: §fApproximately 15,000 blocks");
            return true;
        }

        if (args[0].equalsIgnoreCase("regions")) {
            sender.sendMessage("§5§l===== FOUR REGIONS =====");
            sender.sendMessage("§bNorth: The Fractured Reach");
            sender.sendMessage("§7X: -4000 to 4000 | Z: -15000 to -7000");
            sender.sendMessage("§eEast: The Inversion");
            sender.sendMessage("§7X: 7000 to 15000 | Z: -4000 to 4000");
            sender.sendMessage("§6South: The Hollow Expanse");
            sender.sendMessage("§7X: -4000 to 4000 | Z: 7000 to 15000");
            sender.sendMessage("§8West: The Voidfall");
            sender.sendMessage("§7X: -15000 to -7000 | Z: -4000 to 4000");
            return true;
        }

        if (args[0].equalsIgnoreCase("tp")) {

            if (!(sender instanceof Player)) {
                sender.sendMessage("Players only!");
                return true;
            }

            if (args.length < 2) {
                sender.sendMessage("§cUsage: /paradox tp <north/east/south/west/citadel>");
                return true;
            }

            Player player = (Player) sender;

            if (paradoxWorld == null) {
                sender.sendMessage("§cParadox world is unavailable!");
                return true;
            }

            String destination = args[1].toLowerCase();

            int x;
            int z;
            int y;

            switch (destination) {
                case "north":
                    x = 0;
                    z = -11000;
                    y = 110;
                    player.sendMessage("§bEntering The Fractured Reach...");
                    break;

                case "east":
                    x = 11000;
                    z = 0;
                    y = 110;
                    player.sendMessage("§eEntering The Inversion...");
                    break;

                case "south":
                    x = 0;
                    z = 11000;
                    y = 110;
                    player.sendMessage("§6Entering The Hollow Expanse...");
                    break;

                case "west":
                    x = -11000;
                    z = 0;
                    y = 110;
                    player.sendMessage("§8Entering The Voidfall...");
                    break;

                case "citadel":
                    x = 0;
                    z = 0;
                    y = 101;
                    player.sendMessage("§5Entering The Paradox Citadel...");
                    break;

                default:
                    player.sendMessage("§cUnknown destination!");
                    player.sendMessage("§7Use: north, east, south, west or citadel.");
                    return true;
            }

            paradoxWorld.getChunkAt(x >> 4, z >> 4).load();

            if (!destination.equals("citadel")) {
                y = paradoxWorld.getHighestBlockYAt(x, z) + 2;
            }

            Location location = new Location(
                    paradoxWorld,
                    x + 0.5,
                    y,
                    z + 0.5
            );

            player.teleport(location);
            return true;
        }

        sender.sendMessage("§cUnknown command. Use /paradox");
        return true;
    }
}
