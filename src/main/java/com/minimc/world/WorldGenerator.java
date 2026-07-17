package com.minimc.world;

import com.minimc.block.Blocks;
import com.minimc.chunk.Chunk;
import com.minimc.utils.Hash;
import com.minimc.utils.SimplexNoise;

/**
 * Procedural, fully deterministic world generator.
 *
 * The generator is stateless: every feature is a pure function of (seed, x, y,
 * z). This means chunks can be generated in any order, in parallel or lazily,
 * and the same seed always produces the same world (spec section 8).
 *
 * Layers (spec section 14): grass surface, dirt, stone, ore layer.
 * Rivers and lakes carve the terrain down below sea level and are filled with
 * water. Oak trees are placed on a deterministic jittered grid. Caves are
 * carved with 3D simplex noise. Coal and iron ores are depth-dependent.
 */
public class WorldGenerator {

    /** Salt values keep feature hashes independent from each other. */
    private static final int SALT_TREE_CELL = 201;
    private static final int SALT_TREE_PRESENT = 202;
    private static final int SALT_TREE_HEIGHT = 203;
    private static final int SALT_COAL = 301;
    private static final int SALT_IRON = 302;

    private static final int TREE_CELL = 5;
    private static final double TREE_CHANCE = 0.30;

    private final long seed;
    private final SimplexNoise heightNoise;
    private final SimplexNoise riverNoise;
    private final SimplexNoise lakeNoise;
    private final SimplexNoise caveNoise;

    public WorldGenerator(long seed) {
        this.seed = seed;
        this.heightNoise = new SimplexNoise(seed);
        this.riverNoise = new SimplexNoise(seed * 31 + 1);
        this.lakeNoise = new SimplexNoise(seed * 31 + 2);
        this.caveNoise = new SimplexNoise(seed * 31 + 3);
    }

    public long getSeed() {
        return seed;
    }

    private static double fbm(SimplexNoise noise, double x, double z, int octaves) {
        double sum = 0, amp = 1, freq = 1, norm = 0;
        for (int i = 0; i < octaves; i++) {
            sum += noise.noise(x * freq, z * freq) * amp;
            norm += amp;
            amp *= 0.5;
            freq *= 2.0;
        }
        return sum / norm;
    }

    /**
     * Height of the highest solid terrain block at (x, z), before caves.
     * Values below World.SEA_LEVEL mean the column is underwater.
     */
    public int heightAt(int x, int z) {
        double n = fbm(heightNoise, x * 0.006, z * 0.006, 4);
        double h = 66.0 + n * 14.0;

        // Lakes: broad depressions that dip below sea level.
        double l = lakeNoise.noise(x * 0.008, z * 0.008);
        if (l > 0.55) {
            h -= (l - 0.55) * 90.0;
        }

        // Rivers: long winding bands where the river noise crosses zero.
        double rf = riverNoise.noise(x * 0.0035, z * 0.0035);
        double riverness = 1.0 - Math.min(1.0, Math.abs(rf) / 0.05);
        if (riverness > 0) {
            double t = riverness * riverness * (3 - 2 * riverness); // smoothstep
            double bed = World.SEA_LEVEL - 4.0 - riverness * 4.0;
            h = h * (1 - t) + bed * t;
        }

        if (h < 8) h = 8;
        if (h > 100) h = 100;
        return (int) Math.round(h);
    }

    public boolean isWaterAt(int x, int z) {
        return heightAt(x, z) < World.SEA_LEVEL;
    }

    /** Fills the given chunk with generated terrain, caves, ores and trees. */
    public void generate(Chunk chunk) {
        int baseX = chunk.cx * Chunk.SIZE;
        int baseZ = chunk.cz * Chunk.SIZE;

        for (int lx = 0; lx < Chunk.SIZE; lx++) {
            for (int lz = 0; lz < Chunk.SIZE; lz++) {
                int wx = baseX + lx;
                int wz = baseZ + lz;
                int h = heightAt(wx, wz);
                boolean beach = h <= World.SEA_LEVEL + 1;

                for (int y = 0; y <= h; y++) {
                    int id;
                    if (y == h) {
                        id = beach ? Blocks.SAND_ID : Blocks.GRASS_ID;
                    } else if (y > h - 4) {
                        id = beach ? Blocks.SAND_ID : Blocks.DIRT_ID;
                    } else {
                        id = stoneWithOre(wx, y, wz);
                    }
                    chunk.setLocal(lx, y, lz, id);
                }

                // Water fill up to sea level for rivers and lakes.
                for (int y = h + 1; y <= World.SEA_LEVEL; y++) {
                    chunk.setLocal(lx, y, lz, Blocks.WATER_ID);
                }

                carveCaves(chunk, lx, lz, wx, wz, h);
            }
        }

        generateTrees(chunk, baseX, baseZ);
    }

    private int stoneWithOre(int wx, int y, int wz) {
        // Ore generation is depth dependent (spec section 15).
        if (y < 30 && Hash.random(seed, wx, y, wz, SALT_IRON) < 0.008) {
            return Blocks.IRON_ORE_ID;
        }
        if (y < 58 && Hash.random(seed, wx, y, wz, SALT_COAL) < 0.011) {
            return Blocks.COAL_ORE_ID;
        }
        return Blocks.STONE_ID;
    }

    private void carveCaves(Chunk chunk, int lx, int lz, int wx, int wz, int surfaceHeight) {
        int maxY = Math.min(surfaceHeight - 4, 46);
        for (int y = 5; y <= maxY; y++) {
            int id = chunk.getLocal(lx, y, lz);
            if (id != Blocks.STONE_ID && id != Blocks.DIRT_ID
                    && id != Blocks.COAL_ORE_ID && id != Blocks.IRON_ORE_ID) {
                continue;
            }
            double v = caveNoise.noise(wx * 0.05, y * 0.11, wz * 0.05);
            if (v > 0.62) {
                chunk.setLocal(lx, y, lz, Blocks.AIR_ID);
            }
        }
    }

    /**
     * Trees live on a deterministic jittered grid of 5x5 block cells. Cells
     * overlapping this chunk (with a 3 block margin for the leaf canopy) are
     * evaluated, so canopies crossing chunk borders are generated correctly
     * regardless of chunk generation order.
     */
    private void generateTrees(Chunk chunk, int baseX, int baseZ) {
        int cellMinX = Math.floorDiv(baseX - 3, TREE_CELL);
        int cellMaxX = Math.floorDiv(baseX + Chunk.SIZE + 2, TREE_CELL);
        int cellMinZ = Math.floorDiv(baseZ - 3, TREE_CELL);
        int cellMaxZ = Math.floorDiv(baseZ + Chunk.SIZE + 2, TREE_CELL);

        for (int ccx = cellMinX; ccx <= cellMaxX; ccx++) {
            for (int ccz = cellMinZ; ccz <= cellMaxZ; ccz++) {
                if (Hash.random(seed, ccx, 0, ccz, SALT_TREE_PRESENT) >= TREE_CHANCE) {
                    continue;
                }
                int px = ccx * TREE_CELL + Hash.randomInt(seed, ccx, 0, ccz, SALT_TREE_CELL, TREE_CELL);
                int pz = ccz * TREE_CELL + Hash.randomInt(seed, ccx, 1, ccz, SALT_TREE_CELL, TREE_CELL);
                if (px < 2 || pz < 2 || px >= World.WIDTH - 2 || pz >= World.DEPTH - 2) {
                    continue;
                }
                int ground = heightAt(px, pz);
                if (ground <= World.SEA_LEVEL + 1) {
                    continue; // no trees in rivers, lakes or beaches
                }
                int trunk = 4 + Hash.randomInt(seed, ccx, 2, ccz, SALT_TREE_HEIGHT, 3);
                placeTree(chunk, px, ground, pz, trunk, baseX, baseZ);
            }
        }
    }

    private void placeTree(Chunk chunk, int px, int ground, int pz, int trunk, int baseX, int baseZ) {
        int top = ground + trunk;
        // Leaf canopy: two wide layers, then two narrow layers.
        for (int dy = top - 2; dy <= top + 1; dy++) {
            int radius = dy <= top - 1 ? 2 : 1;
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (dy == top + 1 && Math.abs(dx) + Math.abs(dz) > 1) {
                        continue; // rounded crown
                    }
                    if (dx == 0 && dz == 0 && dy <= top) {
                        continue; // keep space for the trunk
                    }
                    setIfAir(chunk, px + dx - baseX, dy, pz + dz - baseZ);
                }
            }
        }
        for (int y = ground + 1; y <= top; y++) {
            int lx = px - baseX;
            int lz = pz - baseZ;
            if (lx >= 0 && lx < Chunk.SIZE && lz >= 0 && lz < Chunk.SIZE) {
                chunk.setLocal(lx, y, lz, Blocks.OAK_LOG_ID);
            }
        }
    }

    private void setIfAir(Chunk chunk, int lx, int y, int lz) {
        if (lx < 0 || lx >= Chunk.SIZE || lz < 0 || lz >= Chunk.SIZE
                || y < 0 || y >= Chunk.HEIGHT) {
            return;
        }
        if (chunk.getLocal(lx, y, lz) == Blocks.AIR_ID) {
            chunk.setLocal(lx, y, lz, Blocks.OAK_LEAVES_ID);
        }
    }
}
