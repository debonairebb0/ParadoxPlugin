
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

import java.io.File;

public final class ParadoxPlugin extends JavaPlugin {

    private World paradoxWorld;

    @Override
    public void onEnable() {
        getLogger().info("Starting Paradox 0.5.0...");

        File worldFolder = new File(
                Bukkit.getWorldContainer(), "paradox_gen"
        );

        boolean newWorld = !worldFolder.exists();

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

        if (newWorld) {
            getLogger().info("Building the Paradox Citadel...");
            buildCitadel();
            getLogger().info("Citadel construction complete!");
        }

        getLogger().info("Paradox 0.5.0 ready!");
    }

    private void buildCitadel() {

        // Floating foundation
        for (int y = 76; y <= 100; y++) {
            for (int x = -65; x <= 65; x++) {
                for (int z = -65; z <= 65; z++) {

                    double distance = Math.sqrt(x * x + z * z);

                    double edge =
                            62
                            + Math.sin(x * 0.13) * 5
                            + Math.cos(z * 0.11) * 4
                            + Math.sin((x + z) * 0.08) * 3;

                    if (distance > edge) continue;

                    // Jagged underside
                    if (y < 87 && distance > 43
                            && Math.sin(x * 0.3 + z * 0.2) > 0.5) {
                        continue;
                    }

                    Material block;

                    if (y < 84) {
                        block = Material.DEEPSLATE;
                    } else if (y < 94) {
                        block = Material.POLISHED_BLACKSTONE_BRICKS;
                    } else {
                        block = Material.STONE_BRICKS;
                    }

                    paradoxWorld.getBlockAt(x, y, z).setType(block);
                }
            }
        }

        // Main courtyard floor, leaving the central crystal area open
        for (int x = -48; x <= 48; x++) {
            for (int z = -48; z <= 48; z++) {

                double distance = Math.sqrt(x * x + z * z);

                if (distance > 48 || distance < 18) continue;

                paradoxWorld.getBlockAt(x, 101, z)
                        .setType(Material.POLISHED_BLACKSTONE_BRICKS);

                if (distance > 42) {
                    paradoxWorld.getBlockAt(x, 102, z)
                            .setType(Material.STONE_BRICKS);
                }
            }
        }

        // Four towers
        buildTower(-30, 0);
        buildTower(30, 0);
        buildTower(0, -30);
        buildTower(0, 30);

        // Walkways leading from each tower to the courtyard
        buildWalkway(-21, 0, -19, 0);
        buildWalkway(21, 0, 19, 0);
        buildWalkway(0, -21, 0, -19);
        buildWalkway(0, 21, 0, 19);

        // Crystal pedestal
        for (int y = 102; y <= 116; y++) {
            int radius = y < 111 ? 7 : 5;

            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    if (Math.abs(x) == radius ||
                            Math.abs(z) == radius ||
                            y == 102 || y == 116) {

                        paradoxWorld.getBlockAt(x, y, z)
                                .setType(Material.POLISHED_BLACKSTONE_BRICKS);
                    }
                }
            }
        }

        // Floating crystal
        buildCrystal();

        // Courtyard lighting
        for (int x = -16; x <= 16; x += 8) {
            for (int z = -16; z <= 16; z += 8) {
                if (Math.abs(x) == 16 || Math.abs(z) == 16) {
                    paradoxWorld.getBlockAt(x, 102, z)
                            .setType(Material.SEA_LANTERN);
                }
            }
        }
    }

    private void buildTower(int cx, int cz) {

        int bottom = 101;
        int top = 175;

        for (int y = bottom; y <= top; y++) {
            for (int x = -8; x <= 8; x++) {
                for (int z = -8; z <= 8; z++) {

                    boolean outer =
                            Math.abs(x) == 8 || Math.abs(z) == 8;

                    boolean corner =
                            Math.abs(x) == 8 && Math.abs(z) == 8;

                    if (y == bottom || y == top ||
                            y % 12 == 0) {

                        if (outer || y == bottom || y == top) {
                            paradoxWorld.getBlockAt(
                                    cx + x, y, cz + z
                            ).setType(Material.POLISHED_BLACKSTONE_BRICKS);
                        }
                    } else if (outer) {

                        boolean window =
                                (Math.abs(x) == 8 && z == 0) ||
                                (Math.abs(z) == 8 && x == 0);

                        Material block = window
                                ? Material.PURPLE_STAINED_GLASS
                                : Material.STONE_BRICKS;

                        paradoxWorld.getBlockAt(
                                cx + x, y, cz + z
                        ).setType(block);
                    }

                    if (corner && y > bottom) {
                        paradoxWorld.getBlockAt(
                                cx + x, y, cz + z
                        ).setType(Material.POLISHED_BLACKSTONE_BRICKS);
                    }
                }
            }
        }

        // Tower roof lights
        paradoxWorld.getBlockAt(cx, top + 1, cz)
                .setType(Material.SEA_LANTERN);
    }

    private void buildWalkway(
            int startX, int startZ, int endX, int endZ
    ) {

        int steps = Math.max(
                Math.abs(endX - startX),
                Math.abs(endZ - startZ)
        );

        for (int i = 0; i <= steps; i++) {

            double progress = steps == 0 ? 0 : (double) i / steps;

            int x = (int) Math.round(
                    startX + (endX - startX) * progress
            );

            int z = (int) Math.round(
                    startZ + (endZ - startZ) * progress
            );

            for (int width = -3; width <= 3; width++) {

                int bx = x + (startZ == endZ ? 0 : width);
                int bz = z + (startX == endX ? 0 : width);

                paradoxWorld.getBlockAt(bx, 110, bz)
                        .setType(Material.STONE_BRICKS);

                if (width == -3 || width == 3) {
                    paradoxWorld.getBlockAt(bx, 111, bz)
                            .setType(Material.PURPLE_STAINED_GLASS);
                }
            }

            if (i % 5 == 0) {
                paradoxWorld.getBlockAt(x, 112, z)
                        .setType(Material.END_ROD);
            }
        }
    }

    private void buildCrystal() {

        int centerY = 145;

        for (int y = -13; y <= 13; y++) {

            int radius = 13 - Math.abs(y);

            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {

                    if (Math.abs(x) + Math.abs(z) > radius + 2) {
                        continue;
                    }

                    Material block;

                    if (Math.abs(y) < 3) {
                        block = Material.AMETHYST_BLOCK;
                    } else if ((x + z + y) % 3 == 0) {
                        block = Material.PURPLE_STAINED_GLASS;
                    } else {
                        block = Material.AMETHYST_BLOCK;
                    }

                    paradoxWorld.getBlockAt(
                            x, centerY + y, z
                    ).setType(block);
                }
            }
        }

        // Crystal fragments floating around the main crystal
        int[][] fragments = {
                {16, 145, 3},
                {-16, 148, -4},
                {5, 159, 12},
                {-8, 132, 15},
                {12, 136, -12},
                {-13, 153, 8}
        };

        for (int[] fragment : fragments) {
            paradoxWorld.getBlockAt(
                    fragment[0],
                    fragment[1],
                    fragment[2]
            ).setType(Material.AMETHYST_BLOCK);
        }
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
                sender.sendMessage(
                        "§cUsage: /paradox tp <north/east/south/west/citadel>"
                );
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
                    y = 103;
                    player.sendMessage("§5Entering The Paradox Citadel...");
                    break;

                default:
                    player.sendMessage("§cUnknown destination!");
                    player.sendMessage(
                            "§7Use: north, east, south, west or citadel."
                    );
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
