package com.minimc.rendering;

import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.utils.FloatArray;
import com.badlogic.gdx.utils.ShortArray;

/**
 * Small helper that builds colored/textured box meshes (crack overlay cubes,
 * animal bodies, item drop cubes) with the same vertex layout as chunk
 * meshes, so everything renders through one shader.
 */
public final class MeshFactory {

    private MeshFactory() {
    }

    private static final float[][][] FACES = {
            {{0, 1, 1}, {0, 1, 0}, {1, 1, 0}, {1, 1, 1}},  // UP
            {{0, 0, 0}, {0, 0, 1}, {1, 0, 1}, {1, 0, 0}},  // DOWN
            {{1, 0, 0}, {1, 1, 0}, {0, 1, 0}, {0, 0, 0}},  // NORTH
            {{0, 0, 1}, {0, 1, 1}, {1, 1, 1}, {1, 0, 1}},  // SOUTH
            {{1, 0, 1}, {1, 1, 1}, {1, 1, 0}, {1, 0, 0}},  // EAST
            {{0, 0, 0}, {0, 1, 0}, {0, 1, 1}, {0, 0, 1}},  // WEST
    };

    /**
     * Appends a box spanning [cx-w/2, cx+w/2] x [cy, cy+h] x [cz-d/2, cz+d/2].
     * All faces use the given tile's full UV range and vertex color.
     */
    public static void addBox(FloatArray verts, ShortArray indices,
                              float cx, float cy, float cz, float w, float h, float d,
                              int tile, float r, float g, float b) {
        float u0 = (tile % TextureAtlasBuilder.COLS) / (float) TextureAtlasBuilder.COLS;
        float v0 = (tile / TextureAtlasBuilder.COLS) / (float) TextureAtlasBuilder.ROWS;
        float u1 = u0 + 1f / TextureAtlasBuilder.COLS;
        float v1 = v0 + 1f / TextureAtlasBuilder.ROWS;
        float[] uvs = {u0, v1, u0, v0, u1, v0, u1, v1};

        float x0 = cx - w / 2, y0 = cy, z0 = cz - d / 2;
        for (float[][] face : FACES) {
            int base = verts.size / 9;
            for (int i = 0; i < 4; i++) {
                verts.add(x0 + face[i][0] * w);
                verts.add(y0 + face[i][1] * h);
                verts.add(z0 + face[i][2] * d);
                verts.add(r);
                verts.add(g);
                verts.add(b);
                verts.add(1f);
                verts.add(uvs[i * 2]);
                verts.add(uvs[i * 2 + 1]);
            }
            indices.add((short) base);
            indices.add((short) (base + 1));
            indices.add((short) (base + 2));
            indices.add((short) (base + 2));
            indices.add((short) (base + 3));
            indices.add((short) base);
        }
    }

    public static Mesh build(FloatArray verts, ShortArray indices) {
        Mesh mesh = new Mesh(false, verts.size / 9, indices.size, ChunkMesh.ATTRIBUTES);
        mesh.setVertices(verts.items, 0, verts.size);
        mesh.setIndices(indices.items, 0, indices.size);
        return mesh;
    }

    /** Unit crack-overlay cube centered at the origin (slightly oversized). */
    public static Mesh buildCrackMesh(int tile) {
        FloatArray verts = new FloatArray();
        ShortArray indices = new ShortArray();
        addBox(verts, indices, 0f, -0.51f, 0f, 1.02f, 1.02f, 1.02f, tile, 1f, 1f, 1f);
        return build(verts, indices);
    }
}
