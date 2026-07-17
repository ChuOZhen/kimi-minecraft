package com.minimc.entity;

import com.minimc.utils.BlockPhysics;
import com.minimc.utils.Vec3f;
import com.minimc.world.World;

/** Base class for physical entities (animals, item drops). */
public abstract class Entity {

    public final Vec3f pos = new Vec3f();
    public final Vec3f vel = new Vec3f();
    public float yaw;
    public int health;

    protected final float halfWidth;
    protected final float height;
    protected final BlockPhysics.Result physics = new BlockPhysics.Result();

    /** Set to true to remove the entity from the world. */
    public boolean removed;

    protected Entity(float halfWidth, float height, int health) {
        this.halfWidth = halfWidth;
        this.height = height;
        this.health = health;
    }

    public void setPosition(float x, float y, float z) {
        pos.set(x, y, z);
    }

    public void update(World world, float dt) {
        BlockPhysics.step(world, pos, vel, halfWidth, height, dt, physics);
        if (physics.onGround) {
            physics.fallDistance = 0;
        }
    }

    /** Axis-aligned bounding box test used by attack raycasts. */
    public boolean containsPoint(float x, float y, float z) {
        return x >= pos.x - halfWidth && x <= pos.x + halfWidth
                && y >= pos.y && y <= pos.y + height
                && z >= pos.z - halfWidth && z <= pos.z + halfWidth;
    }

    /** Slab-method ray vs AABB; @return distance along ray or Float.MAX_VALUE. */
    public float rayDistance(float ox, float oy, float oz, float dx, float dy, float dz) {
        float tmin = 0f, tmax = Float.MAX_VALUE;
        float[] o = {ox, oy, oz};
        float[] d = {dx, dy, dz};
        float[] min = {pos.x - halfWidth, pos.y, pos.z - halfWidth};
        float[] max = {pos.x + halfWidth, pos.y + height, pos.z + halfWidth};
        for (int i = 0; i < 3; i++) {
            if (Math.abs(d[i]) < 1e-8f) {
                if (o[i] < min[i] || o[i] > max[i]) {
                    return Float.MAX_VALUE;
                }
            } else {
                float inv = 1f / d[i];
                float t1 = (min[i] - o[i]) * inv;
                float t2 = (max[i] - o[i]) * inv;
                if (t1 > t2) {
                    float tmp = t1;
                    t1 = t2;
                    t2 = tmp;
                }
                tmin = Math.max(tmin, t1);
                tmax = Math.min(tmax, t2);
                if (tmin > tmax) {
                    return Float.MAX_VALUE;
                }
            }
        }
        return tmin;
    }
}
