package com.minimc.rendering;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

/**
 * GPU buffers for one chunk: an opaque mesh and (optionally) a transparent
 * water mesh. Vertex layout: position(3), color(4), texCoord(2).
 */
public class ChunkMesh {

    public static final VertexAttributes ATTRIBUTES = new VertexAttributes(
            new VertexAttribute(VertexAttributes.Usage.Position, 3, "a_position"),
            new VertexAttribute(VertexAttributes.Usage.ColorUnpacked, 4, "a_color"),
            new VertexAttribute(VertexAttributes.Usage.TextureCoordinates, 2, "a_texCoord0"));

    private Mesh opaque;
    private Mesh transparent;

    public void upload(ChunkMesher.MeshData data) {
        dispose();
        if (data.opaqueIndices.size > 0) {
            opaque = new Mesh(false, data.opaqueVertices.size / 9, data.opaqueIndices.size,
                    ATTRIBUTES);
            opaque.setVertices(data.opaqueVertices.items, 0, data.opaqueVertices.size);
            opaque.setIndices(data.opaqueIndices.items, 0, data.opaqueIndices.size);
        }
        if (data.transparentIndices.size > 0) {
            transparent = new Mesh(false, data.transparentVertices.size / 9,
                    data.transparentIndices.size, ATTRIBUTES);
            transparent.setVertices(data.transparentVertices.items, 0,
                    data.transparentVertices.size);
            transparent.setIndices(data.transparentIndices.items, 0, data.transparentIndices.size);
        }
    }

    public void renderOpaque(ShaderProgram shader) {
        if (opaque != null) {
            opaque.render(shader, GL20.GL_TRIANGLES);
        }
    }

    public void renderTransparent(ShaderProgram shader) {
        if (transparent != null) {
            transparent.render(shader, GL20.GL_TRIANGLES);
        }
    }

    public boolean isEmpty() {
        return opaque == null && transparent == null;
    }

    public void dispose() {
        if (opaque != null) {
            opaque.dispose();
            opaque = null;
        }
        if (transparent != null) {
            transparent.dispose();
            transparent = null;
        }
    }
}
