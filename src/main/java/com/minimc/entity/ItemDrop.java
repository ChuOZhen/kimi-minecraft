package com.minimc.entity;

import com.minimc.world.World;

/**
 * A dropped item lying in the world. Floats, is attracted to the player and
 * picked up on contact (spec section 18: break -> drop item).
 */
public class ItemDrop extends Entity {

    private static final float PICKUP_RANGE = 1.1f;
    private static final float MAGNET_RANGE = 3.0f;
    private static final float MAX_AGE = 300f;

    public final int itemId;
    public int count;
    public float age;

    public ItemDrop(int itemId, int count) {
        super(0.15f, 0.3f, 1);
        this.itemId = itemId;
        this.count = count;
    }

    public void update(World world, float dt, float px, float py, float pz,
                       com.minimc.inventory.Inventory inventory) {
        age += dt;
        if (age > MAX_AGE) {
            removed = true;
            return;
        }
        float dist = pos.distanceTo(px, py, pz);
        if (dist < PICKUP_RANGE) {
            int leftover = inventory.add(itemId, count);
            if (leftover == 0) {
                removed = true;
            } else {
                count = leftover;
            }
            return;
        }
        if (dist < MAGNET_RANGE) {
            float pull = 4f * dt / Math.max(dist, 0.001f);
            pos.x += (px - pos.x) * pull;
            pos.z += (pz - pos.z) * pull;
            pos.y += (py + 0.5f - pos.y) * pull * 0.5f;
        }
        super.update(world, dt);
    }
}
