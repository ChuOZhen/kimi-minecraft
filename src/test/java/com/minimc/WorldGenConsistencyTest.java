package com.minimc;

import com.minimc.world.World;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * Same seed must produce exactly the same loaded chunk data regardless of
 * generation order (spec section 8).
 */
class WorldGenConsistencyTest {

    private static final long SEED = 123456789L;

    @Test
    void sameSeedSameWorld() {
        List<String> a = snapshot(SEED);
        List<String> b = snapshot(SEED);
        assertEquals(a, b);
    }

    @Test
    void differentSeedDifferentWorld() {
        List<String> a = snapshot(SEED);
        List<String> b = snapshot(SEED + 1);
        assertNotEquals(a, b);
    }

    private List<String> snapshot(long seed) {
        World world = new World(seed);
        world.updateStreaming(256, 256);
        return world.snapshotLoadedChunks();
    }
}
