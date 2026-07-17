package com.minimc.entity;

import com.minimc.block.Blocks;
import com.minimc.inventory.Inventory;
import com.minimc.world.World;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Owns all entities: passive animals and item drops. Handles updating,
 * spawning (with a population cap), despawning, death drops and save-file
 * serialization.
 */
public class EntityManager {

    private static final int ANIMAL_CAP = 12;
    private static final float SPAWN_INTERVAL = 8f;
    private static final float DESPAWN_RANGE = 64f;

    private final List<Animal> animals = new ArrayList<>();
    private final List<ItemDrop> drops = new ArrayList<>();
    private final Random random = new Random();
    private float spawnTimer = 4f;

    public List<Animal> getAnimals() {
        return animals;
    }

    public List<ItemDrop> getDrops() {
        return drops;
    }

    public void spawnDrop(int itemId, int count, float x, float y, float z) {
        ItemDrop drop = new ItemDrop(itemId, count);
        drop.setPosition(x + 0.5f, y + 0.3f, z + 0.5f);
        drop.vel.set((random.nextFloat() - 0.5f) * 2f, 3f, (random.nextFloat() - 0.5f) * 2f);
        drops.add(drop);
    }

    public void update(World world, float px, float py, float pz,
                       Inventory inventory, float dt) {
        for (Animal animal : animals) {
            animal.update(world, dt);
        }
        // Deaths -> item drops.
        Iterator<Animal> animalIt = animals.iterator();
        while (animalIt.hasNext()) {
            Animal animal = animalIt.next();
            if (animal.removed) {
                int count = animal.rollDropCount();
                if (count > 0 && animal.type.dropItemId > 0) {
                    spawnDrop(animal.type.dropItemId, count,
                            animal.pos.x - 0.5f, animal.pos.y, animal.pos.z - 0.5f);
                }
                animalIt.remove();
            } else if (animal.pos.distanceTo(px, py, pz) > DESPAWN_RANGE) {
                animalIt.remove();
            }
        }

        for (ItemDrop drop : drops) {
            drop.update(world, dt, px, py, pz, inventory);
        }
        drops.removeIf(d -> d.removed);

        // Periodic spawn of small animal groups on grass near the player.
        spawnTimer -= dt;
        if (spawnTimer <= 0) {
            spawnTimer = SPAWN_INTERVAL;
            trySpawnGroup(world, px, pz);
        }
    }

    private void trySpawnGroup(World world, float px, float pz) {
        if (animals.size() >= ANIMAL_CAP) {
            return;
        }
        double angle = random.nextDouble() * Math.PI * 2;
        double dist = 24 + random.nextDouble() * 24;
        int x = (int) Math.floor(px + Math.cos(angle) * dist);
        int z = (int) Math.floor(pz + Math.sin(angle) * dist);
        if (x < 2 || z < 2 || x >= World.WIDTH - 2 || z >= World.DEPTH - 2) {
            return;
        }
        int y = world.findSpawnY(x, z);
        if (y >= World.HEIGHT - 2 || world.getBlockId(x, y - 1, z) != Blocks.GRASS_ID) {
            return;
        }
        AnimalType type = AnimalType.values()[random.nextInt(AnimalType.values().length)];
        int groupSize = 1 + random.nextInt(3);
        for (int i = 0; i < groupSize && animals.size() < ANIMAL_CAP; i++) {
            Animal animal = new Animal(type);
            animal.setPosition(x + 0.5f + (random.nextFloat() - 0.5f) * 3f, y,
                    z + 0.5f + (random.nextFloat() - 0.5f) * 3f);
            animals.add(animal);
        }
    }

    /** Nearest animal hit by the ray within maxDistance, or null. */
    public Animal raycastAnimal(float ox, float oy, float oz,
                                float dx, float dy, float dz, float maxDistance) {
        Animal best = null;
        float bestDist = maxDistance;
        for (Animal animal : animals) {
            float t = animal.rayDistance(ox, oy, oz, dx, dy, dz);
            if (t < bestDist) {
                bestDist = t;
                best = animal;
            }
        }
        return best;
    }

    // ------------------------------------------------------------ save data

    public void writeTo(DataOutput out) throws IOException {
        out.writeInt(animals.size());
        for (Animal animal : animals) {
            out.writeInt(animal.type.ordinal());
            out.writeFloat(animal.pos.x);
            out.writeFloat(animal.pos.y);
            out.writeFloat(animal.pos.z);
            out.writeInt(animal.health);
        }
        out.writeInt(drops.size());
        for (ItemDrop drop : drops) {
            out.writeInt(drop.itemId);
            out.writeInt(drop.count);
            out.writeFloat(drop.pos.x);
            out.writeFloat(drop.pos.y);
            out.writeFloat(drop.pos.z);
        }
    }

    public void readFrom(DataInput in) throws IOException {
        animals.clear();
        drops.clear();
        int animalCount = in.readInt();
        for (int i = 0; i < animalCount; i++) {
            AnimalType type = AnimalType.values()[in.readInt()];
            Animal animal = new Animal(type);
            animal.setPosition(in.readFloat(), in.readFloat(), in.readFloat());
            animal.health = in.readInt();
            animals.add(animal);
        }
        int dropCount = in.readInt();
        for (int i = 0; i < dropCount; i++) {
            ItemDrop drop = new ItemDrop(in.readInt(), in.readInt());
            drop.setPosition(in.readFloat(), in.readFloat(), in.readFloat());
            drops.add(drop);
        }
    }
}
