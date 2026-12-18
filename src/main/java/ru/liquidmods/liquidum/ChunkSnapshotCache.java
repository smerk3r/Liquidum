package ru.liquidmods.liquidum;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.Heightmap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.registry.Registries;

import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ChunkSnapshotCache {
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "Liquidum-Cache-IO");
        thread.setDaemon(true);
        return thread;
    });

    private ChunkSnapshotCache() {}

    public static void capture(ClientWorld world, net.minecraft.world.chunk.WorldChunk chunk) {
        ChunkPos pos = chunk.getPos();
        int[] heights = new int[256];
        String[] blocks = new String[256];

        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                int index = z * 16 + x;
                int worldX = pos.getStartX() + x;
                int worldZ = pos.getStartZ() + z;
                int y = world.getTopY(Heightmap.Type.WORLD_SURFACE, worldX, worldZ);
                heights[index] = y;
                if (y > world.getBottomY()) {
                    blocks[index] = Registries.BLOCK.getId(
                            world.getBlockState(new BlockPos(worldX, y - 1, worldZ)).getBlock()
                    ).toString();
                } else {
                    blocks[index] = "minecraft:air";
                }
            }
        }

        String dimension = world.getRegistryKey().getValue().toString().replace(':', '_');
        Path file = FabricLoader.getInstance().getConfigDir()
                .resolve("liquidum/cache")
                .resolve(dimension)
                .resolve(pos.x + "_" + pos.z + ".csv");

        IO.execute(() -> {
            try {
                Files.createDirectories(file.getParent());
                try (BufferedWriter writer = Files.newBufferedWriter(file,
                        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                    writer.write("# Liquidum surface snapshot v1; chunk=" + pos.x + "," + pos.z);
                    writer.newLine();
                    for (int i = 0; i < 256; i++) {
                        writer.write(heights[i] + "," + blocks[i]);
                        writer.newLine();
                    }
                }
            } catch (Exception exception) {
                LiquidumClient.LOGGER.error("Failed to cache chunk " + pos, exception);
            }
        });
    }
}
