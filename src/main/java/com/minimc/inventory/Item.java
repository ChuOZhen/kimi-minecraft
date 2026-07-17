package com.minimc.inventory;

/** Immutable item type definition. */
public class Item {

    public enum ToolType { NONE, PICKAXE }

    public final int id;
    public final String name;
    public final int maxStack;
    /** Block placed when used, or -1 for non-placeable items. */
    public final int blockId;
    public final ToolType toolType;
    /** 0 = not a tool, 1 = wood, 2 = stone. */
    public final int toolTier;
    /** Hunger points restored when eaten; 0 = not food. */
    public final int food;
    /** Texture atlas tile used for the inventory icon and item drops. */
    public final int tile;

    public Item(int id, String name, int maxStack, int blockId, ToolType toolType,
                int toolTier, int food, int tile) {
        this.id = id;
        this.name = name;
        this.maxStack = maxStack;
        this.blockId = blockId;
        this.toolType = toolType;
        this.toolTier = toolTier;
        this.food = food;
        this.tile = tile;
    }

    /** Digging speed multiplier against blocks this tool is effective on. */
    public float toolSpeed() {
        if (toolType != ToolType.PICKAXE) return 1f;
        return toolTier >= 2 ? 4f : 2f;
    }
}
