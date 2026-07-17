package com.minimc.world;

import com.minimc.block.Blocks;
import com.minimc.utils.Direction;

/**
 * Voxel ray traversal (Amanatides & Woo DDA). Used for block breaking,
 * placing and torch/crafting-table interaction.
 */
public final class Raycaster {

    private Raycaster() {
    }

    public static class Hit {
        public int x, y, z;
        /** Face of the block that was entered through; where placement goes. */
        public Direction face;
        public float distance;
    }

    /**
     * @return the first non-air, non-water block hit within maxDistance, or null.
     */
    public static Hit raycast(World world, float ox, float oy, float oz,
                              float dx, float dy, float dz, float maxDistance) {
        int x = (int) Math.floor(ox);
        int y = (int) Math.floor(oy);
        int z = (int) Math.floor(oz);

        int stepX = dx > 0 ? 1 : -1;
        int stepY = dy > 0 ? 1 : -1;
        int stepZ = dz > 0 ? 1 : -1;

        float tDeltaX = dx != 0 ? Math.abs(1f / dx) : Float.MAX_VALUE;
        float tDeltaY = dy != 0 ? Math.abs(1f / dy) : Float.MAX_VALUE;
        float tDeltaZ = dz != 0 ? Math.abs(1f / dz) : Float.MAX_VALUE;

        float tMaxX = dx != 0 ? (dx > 0 ? (x + 1 - ox) : (ox - x)) * tDeltaX : Float.MAX_VALUE;
        float tMaxY = dy != 0 ? (dy > 0 ? (y + 1 - oy) : (oy - y)) * tDeltaY : Float.MAX_VALUE;
        float tMaxZ = dz != 0 ? (dz > 0 ? (z + 1 - oz) : (oz - z)) * tDeltaZ : Float.MAX_VALUE;

        float t = 0;
        Direction face = Direction.UP;

        while (t <= maxDistance) {
            int id = world.getBlockId(x, y, z);
            if (id != Blocks.AIR_ID && id != Blocks.WATER_ID) {
                Hit hit = new Hit();
                hit.x = x;
                hit.y = y;
                hit.z = z;
                hit.face = face;
                hit.distance = t;
                return hit;
            }
            if (tMaxX < tMaxY && tMaxX < tMaxZ) {
                x += stepX;
                t = tMaxX;
                tMaxX += tDeltaX;
                face = stepX > 0 ? Direction.WEST : Direction.EAST;
            } else if (tMaxY < tMaxZ) {
                y += stepY;
                t = tMaxY;
                tMaxY += tDeltaY;
                face = stepY > 0 ? Direction.DOWN : Direction.UP;
            } else {
                z += stepZ;
                t = tMaxZ;
                tMaxZ += tDeltaZ;
                face = stepZ > 0 ? Direction.NORTH : Direction.SOUTH;
            }
        }
        return null;
    }
}
