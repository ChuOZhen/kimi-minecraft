package com.minimc.chunk;

/**
 * A 16 x 16 x 128 column of blocks. Blocks are stored as raw bytes in y-major
 * order so that vertical runs (the common case: air above ground) compress
 * well with the RLE save format.
 */
public class Chunk {

    public static final int SIZE = 16;
    public static final int HEIGHT = 128;
    public static final int VOLUME = SIZE * SIZE * HEIGHT;

    /** Chunk coordinate (world block coordinate >> 4). */
    public final int cx, cz;

    private final byte[] blocks = new byte[VOLUME];

    /** Set when a player modifies a block; chunk must be persisted on unload. */
    private boolean modified;

    public Chunk(int cx, int cz) {
        this.cx = cx;
        this.cz = cz;
    }

    public static int index(int x, int y, int z) {
        return x + z * SIZE + y * SIZE * SIZE;
    }

    public int getLocal(int x, int y, int z) {
        return blocks[index(x, y, z)] & 0xFF;
    }

    public void setLocal(int x, int y, int z, int id) {
        blocks[index(x, y, z)] = (byte) id;
    }

    /** Raw storage, used by the save system (RLE) and tests. */
    public byte[] rawBlocks() {
        return blocks;
    }

    public boolean isModified() {
        return modified;
    }

    public void setModified(boolean modified) {
        this.modified = modified;
    }

    public static long key(int cx, int cz) {
        return ((long) cx << 32) | (cz & 0xFFFFFFFFL);
    }

    public long key() {
        return key(cx, cz);
    }
}
