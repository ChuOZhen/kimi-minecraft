package com.minimc.utils;

/**
 * Deterministic position hashing utilities. World features that must be
 * reproducible per-seed without storing state (trees, ores) derive their
 * randomness from these hashes instead of a shared Random instance, so chunk
 * generation order never affects the result.
 */
public final class Hash {

    private Hash() {
    }

    /** Mixes seed + 3D position into a well-distributed long. */
    public static long hash(long seed, int x, int y, int z) {
        long h = seed;
        h = h * 31 + x;
        h = h * 31 + y;
        h = h * 31 + z;
        h ^= h >>> 33;
        h *= 0xff51afd7ed558ccdL;
        h ^= h >>> 33;
        h *= 0xc4ceb9fe1a85ec53L;
        h ^= h >>> 33;
        return h;
    }

    /** Deterministic pseudo-random double in [0, 1) for seed + position + salt. */
    public static double random(long seed, int x, int y, int z, int salt) {
        long h = hash(seed ^ (salt * 0x9E3779B97F4A7C15L), x, y, z);
        return (h >>> 11) * 0x1.0p-53;
    }

    /** Deterministic pseudo-random int in [0, bound). */
    public static int randomInt(long seed, int x, int y, int z, int salt, int bound) {
        return (int) (random(seed, x, y, z, salt) * bound);
    }
}
