package com.minimc.block;

/**
 * Immutable block type definition. Every block carries the full attribute set
 * required by the spec: id, name, texture, hardness, drop item, transparency
 * and light level.
 */
public class Block {

    /** Render shape. TORCH is a small centered box instead of a full cube. */
    public enum Shape { CUBE, TORCH }

    public final int id;
    public final String name;
    /** Seconds to break with bare hands; negative means unbreakable. */
    public final float hardness;
    /** Item id dropped when broken, or -1 for nothing. */
    public final int dropItemId;
    public final boolean transparent;
    /** Emitted light level 0-15 (reserved for the lighting extension point). */
    public final int lightLevel;
    /** Whether the block participates in collision. */
    public final boolean solid;
    public final Shape shape;

    /** Texture atlas tile indices. */
    public final int tileTop;
    public final int tileSide;
    public final int tileBottom;

    public Block(int id, String name, float hardness, int dropItemId, boolean transparent,
                 int lightLevel, boolean solid, Shape shape, int tileTop, int tileSide, int tileBottom) {
        this.id = id;
        this.name = name;
        this.hardness = hardness;
        this.dropItemId = dropItemId;
        this.transparent = transparent;
        this.lightLevel = lightLevel;
        this.solid = solid;
        this.shape = shape;
        this.tileTop = tileTop;
        this.tileSide = tileSide;
        this.tileBottom = tileBottom;
    }
}
