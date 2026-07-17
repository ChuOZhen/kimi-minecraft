package com.minimc.world;

import com.minimc.block.Blocks;
import com.minimc.chunk.Chunk;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * The voxel world: a 512 x 128 x 512 block volume divided into 16 x 16 x 128
 * chunks. Only chunks around the player are kept in memory (streaming); dirty
 * chunks are persisted through the ChunkIO hook when they unload.
 *
 * Block storage is byte-per-block: 32 KB per chunk, ~5 MB for the whole
 * streamed area, far below the 4 GB budget (spec section 11).
 */
public class World {

    public static final int WIDTH = 512;
    public static final int HEIGHT = 128;
    public static final int DEPTH = 512;
    public static final int SEA_LEVEL = 62;
    public static final int CHUNKS_X = WIDTH / Chunk.SIZE;
    public static final int CHUNKS_Z = DEPTH / Chunk.SIZE;

    /** Persistence hook implemented by the save system. */
    public interface ChunkIO {
        /** @return RLE-encoded chunk data, or null if the chunk was never saved. */
        byte[] loadChunk(int cx, int cz);

        void saveChunk(int cx, int cz, byte[] rleData);
    }

    private final long seed;
    private final WorldGenerator generator;
    private final Map<Long, Chunk> chunks = new HashMap<>();
    private ChunkIO chunkIO;

    private int viewDistance = 6;

    /** Chunk keys whose meshes need a rebuild. Drained by the renderer. */
    private final Set<Long> meshDirty = new HashSet<>();

    public World(long seed) {
        this.seed = seed;
        this.generator = new WorldGenerator(seed);
    }

    public long getSeed() {
        return seed;
    }

    public WorldGenerator getGenerator() {
        return generator;
    }

    public void setChunkIO(ChunkIO chunkIO) {
        this.chunkIO = chunkIO;
    }

    public int getViewDistance() {
        return viewDistance;
    }

    public void setViewDistance(int viewDistance) {
        this.viewDistance = Math.max(2, Math.min(12, viewDistance));
    }

    public Set<Long> getMeshDirty() {
        return meshDirty;
    }

    public Collection<Chunk> getLoadedChunks() {
        return chunks.values();
    }

    public Chunk getChunk(int cx, int cz) {
        return chunks.get(Chunk.key(cx, cz));
    }

    /** Loads (or generates) a chunk, checking the save system first. */
    private Chunk loadChunk(int cx, int cz) {
        Chunk chunk = new Chunk(cx, cz);
        boolean loaded = false;
        if (chunkIO != null) {
            byte[] data = chunkIO.loadChunk(cx, cz);
            if (data != null) {
                decodeRle(data, chunk);
                loaded = true;
            }
        }
        if (!loaded) {
            generator.generate(chunk);
        }
        chunks.put(chunk.key(), chunk);
        markMeshDirty(cx, cz);
        // Newly loaded neighbors change border visibility of adjacent chunks.
        markMeshDirty(cx + 1, cz);
        markMeshDirty(cx - 1, cz);
        markMeshDirty(cx, cz + 1);
        markMeshDirty(cx, cz - 1);
        return chunk;
    }

    /**
     * Streams chunks around the given world position: loads everything within
     * view distance, unloads (and persists, if modified) everything outside.
     */
    public void updateStreaming(float playerX, float playerZ) {
        int pcx = ((int) Math.floor(playerX)) >> 4;
        int pcz = ((int) Math.floor(playerZ)) >> 4;

        for (int dx = -viewDistance; dx <= viewDistance; dx++) {
            for (int dz = -viewDistance; dz <= viewDistance; dz++) {
                int cx = pcx + dx;
                int cz = pcz + dz;
                if (cx < 0 || cz < 0 || cx >= CHUNKS_X || cz >= CHUNKS_Z) {
                    continue;
                }
                long key = Chunk.key(cx, cz);
                if (!chunks.containsKey(key)) {
                    loadChunk(cx, cz);
                }
            }
        }

        Iterator<Map.Entry<Long, Chunk>> it = chunks.entrySet().iterator();
        while (it.hasNext()) {
            Chunk chunk = it.next().getValue();
            if (Math.abs(chunk.cx - pcx) > viewDistance + 1
                    || Math.abs(chunk.cz - pcz) > viewDistance + 1) {
                unloadChunk(chunk);
                it.remove();
            }
        }
    }

    private void unloadChunk(Chunk chunk) {
        if (chunk.isModified() && chunkIO != null) {
            chunkIO.saveChunk(chunk.cx, chunk.cz, encodeRle(chunk));
        }
        meshDirty.remove(chunk.key());
    }

    /** Saves every modified loaded chunk. Called by the save system. */
    public void saveAllModified() {
        if (chunkIO == null) {
            return;
        }
        for (Chunk chunk : chunks.values()) {
            if (chunk.isModified()) {
                chunkIO.saveChunk(chunk.cx, chunk.cz, encodeRle(chunk));
                chunk.setModified(false);
            }
        }
    }

    private void markMeshDirty(int cx, int cz) {
        meshDirty.add(Chunk.key(cx, cz));
    }

    // ---------------------------------------------------------------- blocks

    public int getBlockId(int x, int y, int z) {
        if (y < 0 || y >= HEIGHT) {
            return Blocks.AIR_ID;
        }
        Chunk chunk = chunks.get(Chunk.key(x >> 4, z >> 4));
        if (chunk == null) {
            return Blocks.AIR_ID;
        }
        return chunk.getLocal(x & 15, y, z & 15);
    }

    /** Like getBlockId but treats unloaded chunks as opaque: used by the mesher
     * so border faces are not drawn against chunks that are not loaded yet. */
    public int getBlockIdForMeshing(int x, int y, int z) {
        if (y < 0) {
            return Blocks.STONE_ID;
        }
        if (y >= HEIGHT) {
            return Blocks.AIR_ID;
        }
        Chunk chunk = chunks.get(Chunk.key(x >> 4, z >> 4));
        if (chunk == null) {
            return Blocks.STONE_ID;
        }
        return chunk.getLocal(x & 15, y, z & 15);
    }

    public boolean isSolid(int x, int y, int z) {
        if (y < 0) {
            return true; // world floor
        }
        if (x < 0 || z < 0 || x >= WIDTH || z >= DEPTH || y >= HEIGHT) {
            return false;
        }
        return Blocks.byId(getBlockId(x, y, z)).solid;
    }

    /** Player-visible block modification. Returns false when out of reach of
     * the streamed area. */
    public boolean setBlock(int x, int y, int z, int id) {
        if (x < 0 || z < 0 || x >= WIDTH || z >= DEPTH || y < 0 || y >= HEIGHT) {
            return false;
        }
        int cx = x >> 4;
        int cz = z >> 4;
        Chunk chunk = chunks.get(Chunk.key(cx, cz));
        if (chunk == null) {
            return false;
        }
        chunk.setLocal(x & 15, y, z & 15, id);
        chunk.setModified(true);
        markMeshDirty(cx, cz);
        // Border changes affect the neighbor chunk's mesh too.
        if ((x & 15) == 0) markMeshDirty(cx - 1, cz);
        if ((x & 15) == 15) markMeshDirty(cx + 1, cz);
        if ((z & 15) == 0) markMeshDirty(cx, cz - 1);
        if ((z & 15) == 15) markMeshDirty(cx, cz + 1);
        return true;
    }

    /** First y above ground suitable for standing at (x, z). */
    public int findSpawnY(int x, int z) {
        for (int y = HEIGHT - 2; y > 0; y--) {
            if (isSolid(x, y - 1, z) && !isSolid(x, y, z) && !isSolid(x, y + 1, z)
                    && getBlockId(x, y - 1, z) != Blocks.WATER_ID) {
                return y;
            }
        }
        return HEIGHT - 2;
    }

    // ------------------------------------------------------------ RLE codec

    /**
     * Run-length encoding: pairs of (short count, byte blockId). Chosen over a
     * raw dump because terrain is mostly long vertical runs of identical
     * blocks, giving roughly 10-20x compression for near-zero CPU cost.
     */
    public static byte[] encodeRle(Chunk chunk) {
        byte[] raw = chunk.rawBlocks();
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream(4096);
        int i = 0;
        while (i < raw.length) {
            byte value = raw[i];
            int count = 1;
            while (i + count < raw.length && raw[i + count] == value && count < 0xFFFF) {
                count++;
            }
            out.write((count >> 8) & 0xFF);
            out.write(count & 0xFF);
            out.write(value);
            i += count;
        }
        return out.toByteArray();
    }

    public static void decodeRle(byte[] data, Chunk chunk) {
        byte[] raw = chunk.rawBlocks();
        int out = 0;
        for (int i = 0; i + 2 < data.length; i += 3) {
            int count = ((data[i] & 0xFF) << 8) | (data[i + 1] & 0xFF);
            byte value = data[i + 2];
            for (int c = 0; c < count && out < raw.length; c++) {
                raw[out++] = value;
            }
        }
    }

    /** Snapshot helper for tests: sorted "cx,cz:hash" entries of loaded chunks. */
    public java.util.List<String> snapshotLoadedChunks() {
        java.util.List<String> list = new ArrayList<>();
        chunks.values().stream()
                .sorted((a, b) -> a.cx != b.cx ? a.cx - b.cx : a.cz - b.cz)
                .forEach(c -> list.add(c.cx + "," + c.cz + ":" + java.util.Arrays.hashCode(c.rawBlocks())));
        return list;
    }

}
