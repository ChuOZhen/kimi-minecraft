package com.minimc.rendering;

import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.FloatArray;
import com.badlogic.gdx.utils.ShortArray;
import com.minimc.block.Blocks;
import com.minimc.entity.Animal;
import com.minimc.entity.AnimalType;
import com.minimc.entity.EntityManager;
import com.minimc.entity.ItemDrop;
import com.minimc.inventory.Item;
import com.minimc.inventory.Items;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * Renders animals as simple colored box models (body + head + legs) and item
 * drops as small spinning cubes textured with the item icon.
 */
public class EntityRenderer implements Disposable {

    private final EnumMap<AnimalType, Mesh> animalMeshes = new EnumMap<>(AnimalType.class);
    private final Map<Integer, Mesh> dropMeshes = new HashMap<>();

    public EntityRenderer() {
        for (AnimalType type : AnimalType.values()) {
            animalMeshes.put(type, buildAnimalMesh(type));
        }
    }

    private static Mesh buildAnimalMesh(AnimalType type) {
        FloatArray verts = new FloatArray();
        ShortArray indices = new ShortArray();
        int white = Blocks.TILE_WHITE;
        float r = type.r, g = type.g, b = type.b;
        float headR = r * 0.85f, headG = g * 0.85f, headB = b * 0.85f;
        float legR = r * 0.7f, legG = g * 0.7f, legB = b * 0.7f;

        if (type == AnimalType.CHICKEN) {
            MeshFactory.addBox(verts, indices, 0, 0.15f, 0, 0.35f, 0.35f, 0.4f, white, r, g, b);
            MeshFactory.addBox(verts, indices, 0, 0.5f, 0.22f, 0.25f, 0.25f, 0.25f, white, headR, headG, headB);
            MeshFactory.addBox(verts, indices, 0, 0.55f, 0.38f, 0.1f, 0.08f, 0.12f, white, 0.95f, 0.6f, 0.1f);
        } else {
            float hw = type.halfWidth;
            float h = type.height;
            // Body, head at +z (forward), four legs.
            MeshFactory.addBox(verts, indices, 0, h * 0.35f, 0, hw * 1.6f, h * 0.5f, hw * 2.4f, white, r, g, b);
            MeshFactory.addBox(verts, indices, 0, h * 0.62f, hw * 1.5f, hw * 1.1f, h * 0.45f, hw * 1.1f, white, headR, headG, headB);
            float legW = hw * 0.35f;
            float legH = h * 0.35f;
            float lx = hw * 0.55f;
            float lz = hw * 0.85f;
            MeshFactory.addBox(verts, indices, -lx, 0, -lz, legW, legH, legW, white, legR, legG, legB);
            MeshFactory.addBox(verts, indices, lx, 0, -lz, legW, legH, legW, white, legR, legG, legB);
            MeshFactory.addBox(verts, indices, -lx, 0, lz, legW, legH, legW, white, legR, legG, legB);
            MeshFactory.addBox(verts, indices, lx, 0, lz, legW, legH, legW, white, legR, legG, legB);
        }
        return MeshFactory.build(verts, indices);
    }

    private Mesh dropMesh(int itemId) {
        return dropMeshes.computeIfAbsent(itemId, id -> {
            Item item = Items.byId(id);
            int tile = item != null ? item.tile : Blocks.TILE_WHITE;
            FloatArray verts = new FloatArray();
            ShortArray indices = new ShortArray();
            MeshFactory.addBox(verts, indices, 0, -0.15f, 0, 0.3f, 0.3f, 0.3f, tile, 1f, 1f, 1f);
            return MeshFactory.build(verts, indices);
        });
    }

    public void render(ShaderProgram shader, EntityManager entities, Camera camera,
                       Matrix4 model) {
        // Entities are rendered inside the terrain pass: depth on, blending on
        // (item icons contain transparent pixels), no face culling.
        com.badlogic.gdx.Gdx.gl.glEnable(GL20.GL_BLEND);
        com.badlogic.gdx.Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        for (Animal animal : entities.getAnimals()) {
            if (animal.pos.distanceTo(camera.position.x, camera.position.y, camera.position.z) > 80f) {
                continue;
            }
            // Mesh forward is +z; movement yaw uses (-sin, cos), so rotate -yaw.
            model.idt()
                    .translate(animal.pos.x, animal.pos.y, animal.pos.z)
                    .rotate(0f, 1f, 0f, -animal.yaw);
            shader.setUniformMatrix("u_model", model);
            animalMeshes.get(animal.type).render(shader, GL20.GL_TRIANGLES);
        }

        for (ItemDrop drop : entities.getDrops()) {
            float bob = (float) Math.sin(drop.age * 2.5) * 0.08f;
            model.idt()
                    .translate(drop.pos.x, drop.pos.y + 0.35f + bob, drop.pos.z)
                    .rotate(0f, 1f, 0f, (drop.age * 120f) % 360f);
            shader.setUniformMatrix("u_model", model);
            dropMesh(drop.itemId).render(shader, GL20.GL_TRIANGLES);
        }

        com.badlogic.gdx.Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    @Override
    public void dispose() {
        animalMeshes.values().forEach(Mesh::dispose);
        dropMeshes.values().forEach(Mesh::dispose);
    }
}
