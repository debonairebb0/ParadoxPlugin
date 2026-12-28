
package dev.debo.paradox;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.generator.ChunkGenerator;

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

                int wx = chunkX * 16 + x;
                int wz = chunkZ * 16 + z;

                int region = getRegion(wx, wz);

                if (region == 0) continue;

                double broad =
                    Math.sin(wx * 0.0025) * 35
                    + Math.cos(wz * 0.002) * 30;

                double detail =
                    Math.sin(wx * 0.012) * 9
                    + Math.cos(wz * 0.015) * 8;

                double ridges =
                    Math.sin((wx + wz) * 0.006) * 15;

                int height;
                Material surface;
                Material underground;

                switch (region) {

                    case 1:
                        height = 95 + (int)(broad + detail + ridges);
                        surface = Material.STONE;
                        underground = Material.DEEPSLATE;
                        break;

                    case 2:
                        height = 100 + (int)(broad + detail);
                        surface = Material.END_STONE;
                        underground = Material.END_STONE;
                        break;

                    case 3:
                        height = 65 + (int)(broad * 0.7 + detail + ridges);
                        surface = Material.DEEPSLATE;
                        underground = Material.TUFF;
                        break;

                    case 4:
                        height = 90 + (int)(broad + detail * 1.5 + ridges);
                        surface = Material.BLACKSTONE;
                        underground = Material.CRYING_OBSIDIAN;
                        break;

                    default:
                        continue;
                }

                // Build terrain
                for (int y = minY; y <= height; y++) {
                    if (y >= height - 3) {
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

        if (x >= -4000 && x < 4000 &&
            z >= -15000 && z < -7000) return 1;

        if (x >= 7000 && x < 15000 &&
            z >= -4000 && z < 4000) return 2;

        if (x >= -4000 && x < 4000 &&
            z >= 7000 && z < 15000) return 3;

        if (x >= -15000 && x < -7000 &&
            z >= -4000 && z < 4000) return 4;

        return 0;
    }
}
