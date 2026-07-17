package com.minimc.utils;

import com.minimc.world.World;

/**
 * AABB-vs-voxel physics shared by the player and animals. Movement is
 * resolved axis by axis (Y, then X, then Z), the classic approach for voxel
 * games: simple, robust and free of tunneling at sane speeds.
 */
public final class BlockPhysics {

    private BlockPhysics() {
    }

    public static final float GRAVITY = 25f;
    private static final float EPS = 0.001f;

    /** Mutable result bag to avoid per-frame allocation. */
    public static class Result {
        public boolean onGround;
        public boolean collidedX;
        public boolean collidedZ;
        /** Distance fallen since leaving the ground; reset on landing. */
        public float fallDistance;
    }

    /**
     * Integrates one physics step for an AABB body.
     *
     * @param pos        feet-center position (modified in place)
     * @param vel        velocity (modified in place)
     * @param halfWidth  half of the body's X/Z extent
     * @param height     body height
     */
    public static void step(World world, Vec3f pos, Vec3f vel, float halfWidth,
                            float height, float dt, Result result) {
        vel.y -= GRAVITY * dt;
        if (vel.y < -50f) {
            vel.y = -50f; // terminal velocity
        }

        // Y axis
        result.onGround = false;
        float dy = vel.y * dt;
        if (dy != 0) {
            pos.y += dy;
            if (collides(world, pos, halfWidth, height)) {
                if (dy < 0) {
                    pos.y = (float) Math.floor(pos.y) + 1f;
                    result.onGround = true;
                    if (result.fallDistance > 0) {
                        // fallDistance is read by the caller before reset
                    }
                } else {
                    pos.y = (float) Math.floor(pos.y + height) - height - EPS;
                }
                vel.y = 0;
            }
        }
        if (result.onGround) {
            // caller inspects fallDistance after step(); reset happens there
        } else if (vel.y < 0) {
            result.fallDistance -= dy;
        }

        // X axis
        float dx = vel.x * dt;
        result.collidedX = false;
        if (dx != 0) {
            pos.x += dx;
            if (collides(world, pos, halfWidth, height)) {
                if (dx > 0) {
                    pos.x = (float) Math.floor(pos.x + halfWidth) - halfWidth - EPS;
                } else {
                    pos.x = (float) Math.floor(pos.x - halfWidth) + 1f + halfWidth + EPS;
                }
                vel.x = 0;
                result.collidedX = true;
            }
        }

        // Z axis
        float dz = vel.z * dt;
        result.collidedZ = false;
        if (dz != 0) {
            pos.z += dz;
            if (collides(world, pos, halfWidth, height)) {
                if (dz > 0) {
                    pos.z = (float) Math.floor(pos.z + halfWidth) - halfWidth - EPS;
                } else {
                    pos.z = (float) Math.floor(pos.z - halfWidth) + 1f + halfWidth + EPS;
                }
                vel.z = 0;
                result.collidedZ = true;
            }
        }

        // Ground check for walk-off edges.
        if (!result.onGround && vel.y <= 0) {
            float savedY = pos.y;
            pos.y -= 0.05f;
            if (collides(world, pos, halfWidth, height)) {
                result.onGround = true;
                vel.y = 0;
            }
            pos.y = savedY;
        }
    }

    /** @return true if the body's AABB intersects any solid block. */
    public static boolean collides(World world, Vec3f pos, float halfWidth, float height) {
        int minX = (int) Math.floor(pos.x - halfWidth);
        int maxX = (int) Math.floor(pos.x + halfWidth - EPS);
        int minY = (int) Math.floor(pos.y);
        int maxY = (int) Math.floor(pos.y + height - EPS);
        int minZ = (int) Math.floor(pos.z - halfWidth);
        int maxZ = (int) Math.floor(pos.z + halfWidth - EPS);
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (world.isSolid(x, y, z)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
