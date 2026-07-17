package com.minimc.rendering;

import com.badlogic.gdx.utils.FloatArray;
import com.badlogic.gdx.utils.ShortArray;
import com.minimc.block.Block;
import com.minimc.block.Blocks;
import com.minimc.chunk.Chunk;
import com.minimc.utils.Direction;
import com.minimc.world.World;

/**
 * Builds render meshes for a chunk with visible-face culling (spec section
 * 10): only faces adjacent to air or a different transparent block are
 * emitted, so underground solid regions cost zero geometry. Opaque and
 * transparent (water) geometry go into separate meshes so transparency can be
 * rendered in a second, blended pass.
 */
public final class ChunkMesher {

    private ChunkMesher() {
    }

    /** Result of meshing one chunk. */
    public static class MeshData {
        public FloatArray opaqueVertices = new FloatArray();
        public ShortArray opaqueIndices = new ShortArray();
        public FloatArray transparentVertices = new FloatArray();
        public ShortArray transparentIndices = new ShortArray();
    }

    // Per-face vertex offsets, ordered (bottom-left, top-left, top-right, bottom-right)
    // viewed from outside the cube. Indices are always (0,1,2, 2,3,0).
    private static final float[][][] FACES = {
            {{0, 1, 1}, {0, 1, 0}, {1, 1, 0}, {1, 1, 1}},  // UP
            {{0, 0, 0}, {0, 0, 1}, {1, 0, 1}, {1, 0, 0}},  // DOWN
            {{1, 0, 0}, {1, 1, 0}, {0, 1, 0}, {0, 0, 0}},  // NORTH (-z)
            {{0, 0, 1}, {0, 1, 1}, {1, 1, 1}, {1, 0, 1}},  // SOUTH (+z)
            {{1, 0, 1}, {1, 1, 1}, {1, 1, 0}, {1, 0, 0}},  // EAST (+x)
            {{0, 0, 0}, {0, 1, 0}, {0, 1, 1}, {0, 0, 1}},  // WEST (-x)
    };

    /** Simple directional shading: fakes sun light without a lighting engine. */
    private static final float[] FACE_SHADE = {1.0f, 0.5f, 0.8f, 0.8f, 0.65f, 0.65f};

    /** Hard cap to stay inside 16-bit index space. */
    private static final int MAX_VERTICES = 60000;

    public static MeshData build(World world, Chunk chunk) {
        MeshData data = new MeshData();
        int baseX = chunk.cx * Chunk.SIZE;
        int baseZ = chunk.cz * Chunk.SIZE;

        for (int y = 0; y < Chunk.HEIGHT; y++) {
            for (int z = 0; z < Chunk.SIZE; z++) {
                for (int x = 0; x < Chunk.SIZE; x++) {
                    int id = chunk.getLocal(x, y, z);
                    if (id == Blocks.AIR_ID) {
                        continue;
                    }
                    Block block = Blocks.byId(id);
                    int wx = baseX + x;
                    int wz = baseZ + z;

                    if (block.shape == Block.Shape.TORCH) {
                        addTorch(data, block, wx, y, wz);
                        continue;
                    }

                    boolean transparentTarget = id == Blocks.WATER_ID;
                    for (Direction dir : Direction.ALL) {
                        int neighbor = world.getBlockIdForMeshing(
                                wx + dir.dx, y + dir.dy, wz + dir.dz);
                        if (!shouldDrawFace(id, neighbor)) {
                            continue;
                        }
                        int tile = dir == Direction.UP ? block.tileTop
                                : dir == Direction.DOWN ? block.tileBottom
                                : block.tileSide;
                        addFace(data, transparentTarget, FACES[dir.ordinal()], dir.ordinal(),
                                wx, y, wz, tile, 1f, 1f, 1f);
                    }
                }
            }
        }
        return data;
    }

    /**
     * Face visibility rule: a face is drawn only when the neighbor is air or a
     * different transparent block. Faces against opaque blocks and faces
     * between two blocks of the same transparent type are culled.
     */
    private static boolean shouldDrawFace(int id, int neighborId) {
        if (neighborId == Blocks.AIR_ID) {
            return true;
        }
        if (neighborId == id) {
            return false;
        }
        Block neighbor = Blocks.byId(neighborId);
        return neighbor.transparent;
    }

    private static void addFace(MeshData data, boolean transparent, float[][] corners,
                                int dirIndex, int wx, int y, int wz, int tile,
                                float r, float g, float b) {
        FloatArray verts = transparent ? data.transparentVertices : data.opaqueVertices;
        ShortArray indices = transparent ? data.transparentIndices : data.opaqueIndices;
        if (verts.size / 9 >= MAX_VERTICES) {
            return; // 16-bit index safety valve; practically never hit
        }

        float shade = FACE_SHADE[dirIndex];
        int base = verts.size / 9;
        float u0 = (tile % TextureAtlasBuilder.COLS) / (float) TextureAtlasBuilder.COLS;
        float v0 = (tile / TextureAtlasBuilder.COLS) / (float) TextureAtlasBuilder.ROWS;
        float u1 = u0 + 1f / TextureAtlasBuilder.COLS;
        float v1 = v0 + 1f / TextureAtlasBuilder.ROWS;
        float[] uvs = {u0, v1, u0, v0, u1, v0, u1, v1};

        for (int i = 0; i < 4; i++) {
            verts.add(corners[i][0] + wx);
            verts.add(corners[i][1] + y);
            verts.add(corners[i][2] + wz);
            verts.add(r * shade);
            verts.add(g * shade);
            verts.add(b * shade);
            verts.add(1f); // alpha lives in the texture (water)
            verts.add(uvs[i * 2]);
            verts.add(uvs[i * 2 + 1]);
        }
        indices.add((short) base);
        indices.add((short) (base + 1));
        indices.add((short) (base + 2));
        indices.add((short) (base + 2));
        indices.add((short) (base + 3));
        indices.add((short) base);
    }

    /** Torches are small centered boxes; all faces are always drawn. */
    private static void addTorch(MeshData data, Block block, int wx, int y, int wz) {
        float min = 0.375f, max = 0.625f, top = 0.625f;
        float[][][] box = {
                {{min, top, max}, {min, top, min}, {max, top, min}, {max, top, max}}, // UP
                {{min, 0, min}, {min, 0, max}, {max, 0, max}, {max, 0, min}},         // DOWN
                {{max, 0, min}, {max, top, min}, {min, top, min}, {min, 0, min}},     // NORTH
                {{min, 0, max}, {min, top, max}, {max, top, max}, {max, 0, max}},     // SOUTH
                {{max, 0, max}, {max, top, max}, {max, top, min}, {max, 0, min}},     // EAST
                {{min, 0, min}, {min, top, min}, {min, top, max}, {min, 0, max}},     // WEST
        };
        for (int d = 0; d < 6; d++) {
            addFace(data, false, box[d], d, wx, y, wz, block.tileSide, 1f, 1f, 1f);
        }
    }
}
