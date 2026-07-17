package com.minimc.inventory;

import com.minimc.block.Block;
import com.minimc.block.Blocks;

import java.util.HashMap;
import java.util.Map;

/**
 * Item registry. Ids below 100 are placeable block items sharing the block id;
 * ids 100+ are pure items (tools, materials, food). Ids are persisted in save
 * files and must never be renumbered.
 */
public final class Items {

    private Items() {
    }

    public static final int STICK_ID = 100;
    public static final int WOODEN_PICKAXE_ID = 101;
    public static final int STONE_PICKAXE_ID = 102;
    public static final int COAL_ID = 103;
    public static final int BEEF_ID = 104;
    public static final int PORKCHOP_ID = 105;
    public static final int FEATHER_ID = 106;
    public static final int WOOL_ID = 107;

    private static final Map<Integer, Item> BY_ID = new HashMap<>();

    public static final Item STICK = register(new Item(STICK_ID, "Stick", 64, -1,
            Item.ToolType.NONE, 0, 0, Blocks.TILE_STICK));
    public static final Item WOODEN_PICKAXE = register(new Item(WOODEN_PICKAXE_ID, "Wooden Pickaxe", 1, -1,
            Item.ToolType.PICKAXE, 1, 0, Blocks.TILE_WOOD_PICKAXE));
    public static final Item STONE_PICKAXE = register(new Item(STONE_PICKAXE_ID, "Stone Pickaxe", 1, -1,
            Item.ToolType.PICKAXE, 2, 0, Blocks.TILE_STONE_PICKAXE));
    public static final Item COAL = register(new Item(COAL_ID, "Coal", 64, -1,
            Item.ToolType.NONE, 0, 0, Blocks.TILE_COAL_ITEM));
    public static final Item BEEF = register(new Item(BEEF_ID, "Beef", 64, -1,
            Item.ToolType.NONE, 0, 3, Blocks.TILE_BEEF));
    public static final Item PORKCHOP = register(new Item(PORKCHOP_ID, "Porkchop", 64, -1,
            Item.ToolType.NONE, 0, 3, Blocks.TILE_PORKCHOP));
    public static final Item FEATHER = register(new Item(FEATHER_ID, "Feather", 64, -1,
            Item.ToolType.NONE, 0, 0, Blocks.TILE_FEATHER));
    public static final Item WOOL = register(new Item(WOOL_ID, "Wool", 64, -1,
            Item.ToolType.NONE, 0, 0, Blocks.TILE_WOOL));

    static {
        // Register placeable items for every obtainable block.
        registerBlockItem(Blocks.GRASS);
        registerBlockItem(Blocks.DIRT);
        registerBlockItem(Blocks.STONE);
        registerBlockItem(Blocks.OAK_LOG);
        registerBlockItem(Blocks.OAK_LEAVES);
        registerBlockItem(Blocks.SAND);
        registerBlockItem(Blocks.TORCH);
        registerBlockItem(Blocks.COAL_ORE);
        registerBlockItem(Blocks.IRON_ORE);
        registerBlockItem(Blocks.OAK_PLANKS);
        registerBlockItem(Blocks.CRAFTING_TABLE);
    }

    private static void registerBlockItem(Block block) {
        register(new Item(block.id, block.name, 64, block.id,
                Item.ToolType.NONE, 0, 0, block.tileSide));
    }

    private static Item register(Item item) {
        BY_ID.put(item.id, item);
        return item;
    }

    public static Item byId(int id) {
        return BY_ID.get(id);
    }

    public static boolean exists(int id) {
        return BY_ID.containsKey(id);
    }
}
