package com.minimc;

import com.minimc.block.Blocks;
import com.minimc.chunk.Chunk;
import com.minimc.world.World;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class RleRoundTripTest {

    @Test
    void roundTripRandomChunk() {
        Chunk original = new Chunk(5, 7);
        Random r = new Random(7);
        for (int i = 0; i < Chunk.VOLUME; i++) {
            // Mostly long runs of air/stone with a few random blocks.
            int id;
            float f = r.nextFloat();
            if (f < 0.55) {
                id = Blocks.AIR_ID;
            } else if (f < 0.85) {
                id = Blocks.STONE_ID;
            } else {
                id = r.nextInt(Blocks.CRAFTING_TABLE_ID + 1);
            }
            original.rawBlocks()[i] = (byte) id;
        }

        byte[] encoded = World.encodeRle(original);
        Chunk decoded = new Chunk(5, 7);
        World.decodeRle(encoded, decoded);
        assertArrayEquals(original.rawBlocks(), decoded.rawBlocks());
    }
}
