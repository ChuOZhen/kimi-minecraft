package com.minimc;

import com.minimc.block.Blocks;
import com.minimc.chunk.Chunk;
import com.minimc.entity.EntityManager;
import com.minimc.inventory.Inventory;
import com.minimc.inventory.ItemStack;
import com.minimc.inventory.Items;
import com.minimc.player.Player;
import com.minimc.save.SaveManager;
import com.minimc.world.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Save and reload: modified blocks, player state and inventory must persist.
 */
class SaveLoadTest {

    private Path tempDir;

    @AfterEach
    void cleanup() throws Exception {
        if (tempDir != null && Files.exists(tempDir)) {
            deleteTree(tempDir);
        }
    }

    private static void deleteTree(Path dir) throws Exception {
        Files.walk(dir).sorted(java.util.Comparator.reverseOrder())
                .forEach(p -> {
                    try {
                        Files.delete(p);
                    } catch (Exception ignored) {
                    }
                });
    }

    @Test
    void modifiedBlockAndInventorySurviveReload() throws Exception {
        tempDir = Files.createTempDirectory("minimc-test");
        String saveName = "test-save";
        long seed = 987654321L;

        // --- create and modify
        SaveManager saver = new SaveManager(tempDir, saveName);
        World world = new World(seed);
        world.setChunkIO(saver);
        world.updateStreaming(260, 260);

        Player player = new Player();
        player.setSpawnPoint(260, 80, 260);
        player.respawn();
        player.inventory.add(Blocks.OAK_LOG_ID, 12);
        player.inventory.add(Items.STICK_ID, 10);

        EntityManager entities = new EntityManager();
        int bx = 260;
        int by = world.findSpawnY(bx, 265) - 1; // solid block underfoot
        int bz = 265;
        int originalId = world.getBlockId(bx, by, bz);
        assertTrue(world.setBlock(bx, by, bz, Blocks.AIR_ID));

        saver.saveWorld(world, player, entities);

        // --- reload
        SaveManager loader = new SaveManager(tempDir, saveName);
        assertTrue(loader.hasWorldFile());

        Player loadedPlayer = new Player();
        EntityManager loadedEntities = new EntityManager();
        long loadedSeed = loader.loadWorld(loadedPlayer, loadedEntities);
        assertEquals(seed, loadedSeed);

        World loadedWorld = new World(loadedSeed);
        loadedWorld.setChunkIO(loader);
        loadedWorld.updateStreaming(bx, bz);

        assertEquals(Blocks.AIR_ID, loadedWorld.getBlockId(bx, by, bz));
        assertEquals(12, loadedPlayer.inventory.countOf(Blocks.OAK_LOG_ID));
        assertEquals(10, loadedPlayer.inventory.countOf(Items.STICK_ID));
    }

    @Test
    void rleCompressesRepeatedBlocks() {
        Chunk chunk = new Chunk(1, 1);
        for (int i = 0; i < Chunk.VOLUME; i++) {
            chunk.rawBlocks()[i] = (byte) Blocks.STONE_ID;
        }
        byte[] encoded = World.encodeRle(chunk);
        // 32k raw -> 3 bytes per run, and there is only one run.
        assertEquals(3, encoded.length);
    }
}
