
package dev.debo.paradox;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.BlockPopulator;

import java.util.Random;

public class ParadoxWorldGenerator extends ChunkGenerator {

    @Override
    public ChunkData generateChunkData(
            World world,
            Random random,
            int chunkX,
            int chunkZ,
            BiomeGrid biome
    ) {
        ChunkData data = createChunkData(world);

        int minY = world.getMinHeight();

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {

                int worldX = chunkX * 16 + x;
                int worldZ = chunkZ * 16 + z;

                int region = getRegion(worldX, worldZ);

                // Everything outside the four regions is void.
                if (region == 0) continue;

                double hills =
                    Math.sin(worldX * 0.003) * 18
                    + Math.cos(worldZ * 0.004) * 14
                    + Math.sin((worldX + worldZ) * 0.002) * 12;

                int height = 65 + (int) hills;

                Material surface = getSurface(region);
                Material underground = getUnderground(region);

                for (int y = minY; y <= height; y++) {

                    if (y == height) {
                        data.setBlock(x, y, z, surface);
                    } else if (y > height - 4) {
                        data.setBlock(x, y, z, surface);
                    } else {
                        data.setBlock(x, y, z, underground);
                    }
                }
            }
        }

        return data;
    }

    private int getRegion(int x, int z) {

        // North: The Fractured Reach
        if (x >= -4000 && x < 4000
                && z >= -15000 && z < -7000) return 1;

        // East: The Inversion
        if (x >= 7000 && x < 15000
                && z >= -4000 && z < 4000) return 2;

        // South: The Hollow Expanse
        if (x >= -4000 && x < 4000
                && z >= 7000 && z < 15000) return 3;

        // West: The Voidfall
        if (x >= -15000 && x < -7000
                && z >= -4000 && z < 4000) return 4;

        return 0;
    }

    private Material getSurface(int region) {
        switch (region) {
            case 1: return Material.STONE;
            case 2: return Material.END_STONE;
            case 3: return Material.DEEPSLATE;
            case 4: return Material.CRYING_OBSIDIAN;
            default: return Material.STONE;
        }
    }

    private Material getUnderground(int region) {
        switch (region) {
            case 1: return Material.COBBLESTONE;
            case 2: return Material.END_STONE;
            case 3: return Material.DEEPSLATE;
            case 4: return Material.BLACKSTONE;
            default: return Material.STONE;
        }
    }
}
