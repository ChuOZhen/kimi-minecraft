package com.minimc.entity;

import com.minimc.block.Blocks;
import com.minimc.world.World;

import java.util.Random;

/**
 * A passive plains animal with deliberately simple AI (spec section 20):
 * wander in random directions, hop over obstacles, swim when in water.
 * No pathfinding.
 */
public class Animal extends Entity {

    private static final float WALK_SPEED = 1.4f;
    private static final float PANIC_SPEED = 3.0f;

    public final AnimalType type;

    private final Random random = new Random();
    private float thinkTimer;
    private float panicTimer;
    private boolean moving;

    public Animal(AnimalType type) {
        super(type.halfWidth, type.height, type.maxHealth);
        this.type = type;
    }

    @Override
    public void update(World world, float dt) {
        thinkTimer -= dt;
        panicTimer -= dt;
        if (thinkTimer <= 0) {
            thinkTimer = 2f + random.nextFloat() * 4f;
            moving = random.nextFloat() < 0.6f;
            if (moving) {
                yaw = random.nextFloat() * 360f;
            }
        }

        float speed = panicTimer > 0 ? PANIC_SPEED : WALK_SPEED;
        if (moving || panicTimer > 0) {
            double rad = Math.toRadians(yaw);
            vel.x = (float) (-Math.sin(rad) * speed);
            vel.z = (float) (Math.cos(rad) * speed);
        } else {
            vel.x = 0;
            vel.z = 0;
        }

        // Swim: buoyancy when the feet are in water.
        int feetBlock = world.getBlockId((int) Math.floor(pos.x), (int) Math.floor(pos.y),
                (int) Math.floor(pos.z));
        if (feetBlock == Blocks.WATER_ID) {
            vel.y = Math.max(vel.y, 2.5f);
        }

        super.update(world, dt);

        // Hop over one-block obstacles while wandering.
        if ((physics.collidedX || physics.collidedZ) && physics.onGround) {
            vel.y = 7f;
        }
        if (physics.onGround) {
            physics.fallDistance = 0;
        }
    }

    /** Applies damage and knockback away from the attacker. */
    public void damage(int amount, float attackerX, float attackerZ) {
        health -= amount;
        panicTimer = 3f;
        moving = true;
        yaw = (float) Math.toDegrees(Math.atan2(-(pos.x - attackerX), (pos.z - attackerZ)));
        vel.y = 5f;
        if (health <= 0) {
            removed = true;
        }
    }

    public int rollDropCount() {
        return type.minDrops + random.nextInt(type.maxDrops - type.minDrops + 1);
    }
}
