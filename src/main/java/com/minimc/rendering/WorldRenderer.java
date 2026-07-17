package com.minimc.rendering;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.collision.BoundingBox;
import com.badlogic.gdx.utils.Disposable;
import com.minimc.block.Blocks;
import com.minimc.chunk.Chunk;
import com.minimc.world.World;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Renders the voxel world. Responsibilities:
 * - own the terrain shader and texture atlas
 * - create/rebuild chunk meshes (visible-face culled, spec section 10)
 * - frustum-cull chunks per frame
 * - render opaque geometry first, then blended transparent (water) geometry
 * - render the Minecraft-style block breaking (crack) overlay
 *
 * Mesh rebuilds are budgeted per frame so block edits never stall gameplay.
 */
public class WorldRenderer implements Disposable {

    private static final String VERTEX_SHADER =
            "attribute vec3 a_position;\n"
                    + "attribute vec4 a_color;\n"
                    + "attribute vec2 a_texCoord0;\n"
                    + "uniform mat4 u_projView;\n"
                    + "uniform mat4 u_model;\n"
                    + "uniform vec3 u_offset;\n"
                    + "varying vec4 v_color;\n"
                    + "varying vec2 v_texCoord;\n"
                    + "void main() {\n"
                    + "    v_color = a_color;\n"
                    + "    v_texCoord = a_texCoord0;\n"
                    + "    gl_Position = u_projView * u_model * vec4(a_position + u_offset, 1.0);\n"
                    + "}\n";

    private static final String FRAGMENT_SHADER =
            "#ifdef GL_ES\n"
                    + "precision mediump float;\n"
                    + "#endif\n"
                    + "varying vec4 v_color;\n"
                    + "varying vec2 v_texCoord;\n"
                    + "uniform sampler2D u_texture;\n"
                    + "void main() {\n"
                    + "    vec4 tex = texture2D(u_texture, v_texCoord);\n"
                    + "    if (tex.a * v_color.a < 0.1) discard;\n"
                    + "    gl_FragColor = vec4(tex.rgb * v_color.rgb, tex.a * v_color.a);\n"
                    + "}\n";

    private static final int MESH_BUILDS_PER_FRAME = 6;
    private static final float SKY_R = 0.55f, SKY_G = 0.75f, SKY_B = 0.95f;

    private final TextureAtlasBuilder atlas;
    private final ShaderProgram shader;
    private final Map<Long, ChunkMesh> meshes = new HashMap<>();
    private final Deque<Long> buildQueue = new ArrayDeque<>();
    private final Set<Long> queued = new HashSet<>();
    private final Mesh[] crackMeshes = new Mesh[4];

    private final Matrix4 modelMatrix = new Matrix4();
    private final Matrix4 identity = new Matrix4();
    private final BoundingBox chunkBounds = new BoundingBox();
    private final Vector3 min = new Vector3();
    private final Vector3 max = new Vector3();

    private final EntityRenderer entityRenderer;

    public WorldRenderer() {
        atlas = new TextureAtlasBuilder();
        ShaderProgram.pedantic = false;
        shader = new ShaderProgram(VERTEX_SHADER, FRAGMENT_SHADER);
        if (!shader.isCompiled()) {
            throw new IllegalStateException("Terrain shader failed: " + shader.getLog());
        }
        for (int i = 0; i < 4; i++) {
            crackMeshes[i] = MeshFactory.buildCrackMesh(Blocks.TILE_CRACK_0 + i);
        }
        entityRenderer = new EntityRenderer();
    }

    public TextureAtlasBuilder getAtlas() {
        return atlas;
    }

    public ShaderProgram getShader() {
        return shader;
    }

    public EntityRenderer getEntityRenderer() {
        return entityRenderer;
    }

    /** True while initial chunk meshes are still being built. */
    public boolean isBuilding() {
        return !buildQueue.isEmpty();
    }

    /** Queues missing/dirty chunk meshes and builds a per-frame budget. */
    public void update(World world) {
        // Move world-side dirty flags into our queue.
        for (long key : world.getMeshDirty()) {
            if (world.getChunk((int) (key >> 32), (int) key) != null && queued.add(key)) {
                buildQueue.addLast(key);
            }
        }
        world.getMeshDirty().clear();

        // Queue newly loaded chunks that have no mesh yet.
        for (Chunk chunk : world.getLoadedChunks()) {
            long key = chunk.key();
            if (!meshes.containsKey(key) && queued.add(key)) {
                buildQueue.addLast(key);
            }
        }

        // Drop meshes for chunks that were unloaded.
        meshes.entrySet().removeIf(entry -> {
            long key = entry.getKey();
            if (world.getChunk((int) (key >> 32), (int) key) == null) {
                entry.getValue().dispose();
                return true;
            }
            return false;
        });

        int budget = MESH_BUILDS_PER_FRAME;
        while (budget-- > 0 && !buildQueue.isEmpty()) {
            long key = buildQueue.pollFirst();
            queued.remove(key);
            Chunk chunk = world.getChunk((int) (key >> 32), (int) key);
            if (chunk == null) {
                continue;
            }
            ChunkMesh mesh = meshes.computeIfAbsent(key, k -> new ChunkMesh());
            mesh.upload(ChunkMesher.build(world, chunk));
        }
    }

    public void render(World world, Camera camera) {
        Gdx.gl.glClearColor(SKY_R, SKY_G, SKY_B, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glDisable(GL20.GL_CULL_FACE);
        Gdx.gl.glDisable(GL20.GL_BLEND);

        shader.bind();
        shader.setUniformMatrix("u_projView", camera.combined);
        shader.setUniformMatrix("u_model", identity);
        shader.setUniformf("u_offset", 0f, 0f, 0f);
        shader.setUniformi("u_texture", 0);
        atlas.getTexture().bind(0);

        // Opaque pass with per-chunk frustum culling.
        for (Map.Entry<Long, ChunkMesh> entry : meshes.entrySet()) {
            long key = entry.getKey();
            int cx = (int) (key >> 32);
            int cz = (int) key;
            if (!inFrustum(camera, cx, cz)) {
                continue;
            }
            entry.getValue().renderOpaque(shader);
        }

        // Transparent pass (water): blended, no depth writes.
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        Gdx.gl.glDepthMask(false);
        for (Map.Entry<Long, ChunkMesh> entry : meshes.entrySet()) {
            long key = entry.getKey();
            if (!inFrustum(camera, (int) (key >> 32), (int) key)) {
                continue;
            }
            entry.getValue().renderTransparent(shader);
        }
        Gdx.gl.glDepthMask(true);
    }

    private boolean inFrustum(Camera camera, int cx, int cz) {
        min.set(cx * Chunk.SIZE, 0, cz * Chunk.SIZE);
        max.set(cx * Chunk.SIZE + Chunk.SIZE, Chunk.HEIGHT, cz * Chunk.SIZE + Chunk.SIZE);
        chunkBounds.set(min, max);
        return camera.frustum.boundsInFrustum(chunkBounds);
    }

    /** Renders the staged crack overlay on the block being broken. */
    public void renderCrack(int x, int y, int z, int stage) {
        if (stage < 0 || stage > 3) {
            return;
        }
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        Gdx.gl.glDepthMask(false);
        shader.setUniformf("u_offset", x + 0.5f, y + 0.5f, z + 0.5f);
        crackMeshes[stage].render(shader, GL20.GL_TRIANGLES);
        shader.setUniformf("u_offset", 0f, 0f, 0f);
        Gdx.gl.glDepthMask(true);
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    /** Renders animals and item drops with per-entity model transforms. */
    public void renderEntities(com.minimc.entity.EntityManager entities, Camera camera) {
        entityRenderer.render(shader, entities, camera, modelMatrix);
        // The entity pass changes u_model/u_offset; restore terrain defaults.
        shader.setUniformMatrix("u_model", identity);
        shader.setUniformf("u_offset", 0f, 0f, 0f);
    }

    @Override
    public void dispose() {
        meshes.values().forEach(ChunkMesh::dispose);
        meshes.clear();
        for (Mesh mesh : crackMeshes) {
            mesh.dispose();
        }
        entityRenderer.dispose();
        shader.dispose();
        atlas.dispose();
    }
}
