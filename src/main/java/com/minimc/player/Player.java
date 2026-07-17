package com.minimc.player;

import com.minimc.inventory.Inventory;
import com.minimc.utils.BlockPhysics;
import com.minimc.utils.Vec3f;
import com.minimc.world.World;

/**
 * The survival player: first-person physics body plus health and hunger
 * (spec sections 16-17). Health 20 HP, hunger 20 food, natural hunger
 * decrease, food recovery, starvation damage, fall damage, death/respawn.
 */
public class Player {

    public static final int MAX_HEALTH = 20;
    public static final int MAX_HUNGER = 20;
    public static final float HALF_WIDTH = 0.3f;
    public static final float HEIGHT = 1.8f;
    public static final float EYE_HEIGHT = 1.62f;

    private static final float HUNGER_INTERVAL = 40f;
    private static final float REGEN_INTERVAL = 4f;
    private static final float STARVE_INTERVAL = 4f;

    public final Vec3f pos = new Vec3f();
    public final Vec3f vel = new Vec3f();
    public float yaw;
    public float pitch;
    public boolean onGround;

    public int health = MAX_HEALTH;
    public int hunger = MAX_HUNGER;
    public boolean dead;

    public final Inventory inventory = new Inventory();

    private final BlockPhysics.Result physics = new BlockPhysics.Result();
    private float hungerTimer;
    private float regenTimer;
    private float starveTimer;

    private final Vec3f spawnPoint = new Vec3f();

    public void setSpawnPoint(float x, float y, float z) {
        spawnPoint.set(x, y, z);
    }

    public void respawn() {
        pos.set(spawnPoint);
        vel.set(0, 0, 0);
        health = MAX_HEALTH;
        hunger = MAX_HUNGER;
        dead = false;
    }

    public float eyeX() {
        return pos.x;
    }

    public float eyeY() {
        return pos.y + EYE_HEIGHT;
    }

    public float eyeZ() {
        return pos.z;
    }

    /** Forward look vector derived from yaw/pitch. */
    public Vec3f lookVector(Vec3f out) {
        double yawRad = Math.toRadians(yaw);
        double pitchRad = Math.toRadians(pitch);
        double cosPitch = Math.cos(pitchRad);
        return out.set(
                (float) (-Math.sin(yawRad) * cosPitch),
                (float) (-Math.sin(pitchRad)),
                (float) (Math.cos(yawRad) * cosPitch));
    }

    /**
     * One tick of physics + survival. Horizontal velocity is set by the
     * controller before calling this.
     */
    public void update(World world, float dt) {
        if (dead) {
            return;
        }

        BlockPhysics.step(world, pos, vel, HALF_WIDTH, HEIGHT, dt, physics);
        onGround = physics.onGround;

        // Fall damage.
        if (onGround) {
            if (physics.fallDistance > 3.5f) {
                damage((int) (physics.fallDistance - 3.5f));
            }
            physics.fallDistance = 0;
        }

        // Hunger naturally decreases over time.
        hungerTimer += dt;
        if (hungerTimer >= HUNGER_INTERVAL) {
            hungerTimer = 0;
            hunger = Math.max(0, hunger - 1);
        }

        // Well-fed regeneration.
        if (hunger >= 18 && health < MAX_HEALTH) {
            regenTimer += dt;
            if (regenTimer >= REGEN_INTERVAL) {
                regenTimer = 0;
                health = Math.min(MAX_HEALTH, health + 1);
            }
        } else {
            regenTimer = 0;
        }

        // Starvation.
        if (hunger <= 0) {
            starveTimer += dt;
            if (starveTimer >= STARVE_INTERVAL) {
                starveTimer = 0;
                damage(1);
            }
        } else {
            starveTimer = 0;
        }
    }

    public void damage(int amount) {
        if (dead || amount <= 0) {
            return;
        }
        health -= amount;
        if (health <= 0) {
            health = 0;
            dead = true;
        }
    }

    /** Eats a food item: restores hunger. */
    public void eat(int foodValue) {
        hunger = Math.min(MAX_HUNGER, hunger + foodValue);
    }

    public boolean isSolidAt(World world, float x, float y, float z) {
        Vec3f test = new Vec3f(x, y, z);
        return BlockPhysics.collides(world, test, HALF_WIDTH, HEIGHT);
    }
}
