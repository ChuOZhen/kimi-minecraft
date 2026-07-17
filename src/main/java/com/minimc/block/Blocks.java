package com.minimc.block;

/**
 * Block registry. Block ids are stable: they are stored in chunk data and save
 * files, so they must never be renumbered.
 *
 * Tile indices refer to the procedurally generated texture atlas
 * (see rendering.TextureAtlasBuilder).
 */
public final class Blocks {

    private Blocks() {
    }

    // Block ids
    public static final int AIR_ID = 0;
    public static final int GRASS_ID = 1;
    public static final int DIRT_ID = 2;
    public static final int STONE_ID = 3;
    public static final int OAK_LOG_ID = 4;
    public static final int OAK_LEAVES_ID = 5;
    public static final int WATER_ID = 6;
    public static final int SAND_ID = 7;
    public static final int TORCH_ID = 8;
    public static final int COAL_ORE_ID = 9;
    public static final int IRON_ORE_ID = 10;
    public static final int OAK_PLANKS_ID = 11;
    public static final int CRAFTING_TABLE_ID = 12;

    // Texture atlas tile indices
    public static final int TILE_GRASS_TOP = 0;
    public static final int TILE_GRASS_SIDE = 1;
    public static final int TILE_DIRT = 2;
    public static final int TILE_STONE = 3;
    public static final int TILE_LOG_SIDE = 4;
    public static final int TILE_LOG_TOP = 5;
    public static final int TILE_LEAVES = 6;
    public static final int TILE_WATER = 7;
    public static final int TILE_SAND = 8;
    public static final int TILE_TORCH = 9;
    public static final int TILE_COAL_ORE = 10;
    public static final int TILE_IRON_ORE = 11;
    public static final int TILE_PLANKS = 12;
    public static final int TILE_TABLE_TOP = 13;
    public static final int TILE_TABLE_SIDE = 14;
    public static final int TILE_CRACK_0 = 16;
    public static final int TILE_CRACK_1 = 17;
    public static final int TILE_CRACK_2 = 18;
    public static final int TILE_CRACK_3 = 19;
    public static final int TILE_WHITE = 20;
    public static final int TILE_STICK = 24;
    public static final int TILE_WOOD_PICKAXE = 25;
    public static final int TILE_STONE_PICKAXE = 26;
    public static final int TILE_COAL_ITEM = 27;
    public static final int TILE_BEEF = 28;
    public static final int TILE_PORKCHOP = 29;
    public static final int TILE_FEATHER = 30;
    public static final int TILE_WOOL = 31;

    private static final int MAX_ID = 256;
    private static final Block[] BY_ID = new Block[MAX_ID];

    // Item ids for drops live in inventory.Items, but ids below 100 are the
    // placeable block items which share the block id, so drops can reference
    // them directly here without a circular dependency.
    public static final Block AIR = register(new Block(AIR_ID, "Air", 0f, -1, true, 0, false,
            Block.Shape.CUBE, 0, 0, 0));
    public static final Block GRASS = register(new Block(GRASS_ID, "Grass Block", 0.9f, DIRT_ID, false, 0, true,
            Block.Shape.CUBE, TILE_GRASS_TOP, TILE_GRASS_SIDE, TILE_DIRT));
    public static final Block DIRT = register(new Block(DIRT_ID, "Dirt", 0.75f, DIRT_ID, false, 0, true,
            Block.Shape.CUBE, TILE_DIRT, TILE_DIRT, TILE_DIRT));
    public static final Block STONE = register(new Block(STONE_ID, "Stone", 7.5f, STONE_ID, false, 0, true,
            Block.Shape.CUBE, TILE_STONE, TILE_STONE, TILE_STONE));
    public static final Block OAK_LOG = register(new Block(OAK_LOG_ID, "Oak Log", 3.0f, OAK_LOG_ID, false, 0, true,
            Block.Shape.CUBE, TILE_LOG_TOP, TILE_LOG_SIDE, TILE_LOG_TOP));
    public static final Block OAK_LEAVES = register(new Block(OAK_LEAVES_ID, "Oak Leaves", 0.35f, -1, true, 0, true,
            Block.Shape.CUBE, TILE_LEAVES, TILE_LEAVES, TILE_LEAVES));
    public static final Block WATER = register(new Block(WATER_ID, "Water", -1f, -1, true, 0, false,
            Block.Shape.CUBE, TILE_WATER, TILE_WATER, TILE_WATER));
    public static final Block SAND = register(new Block(SAND_ID, "Sand", 0.75f, SAND_ID, false, 0, true,
            Block.Shape.CUBE, TILE_SAND, TILE_SAND, TILE_SAND));
    public static final Block TORCH = register(new Block(TORCH_ID, "Torch", 0.05f, TORCH_ID, true, 14, false,
            Block.Shape.TORCH, TILE_TORCH, TILE_TORCH, TILE_TORCH));
    public static final Block COAL_ORE = register(new Block(COAL_ORE_ID, "Coal Ore", 15f, 103, false, 0, true,
            Block.Shape.CUBE, TILE_COAL_ORE, TILE_COAL_ORE, TILE_COAL_ORE));
    public static final Block IRON_ORE = register(new Block(IRON_ORE_ID, "Iron Ore", 15f, IRON_ORE_ID, false, 0, true,
            Block.Shape.CUBE, TILE_IRON_ORE, TILE_IRON_ORE, TILE_IRON_ORE));
    public static final Block OAK_PLANKS = register(new Block(OAK_PLANKS_ID, "Oak Planks", 3.0f, OAK_PLANKS_ID, false, 0, true,
            Block.Shape.CUBE, TILE_PLANKS, TILE_PLANKS, TILE_PLANKS));
    public static final Block CRAFTING_TABLE = register(new Block(CRAFTING_TABLE_ID, "Crafting Table", 2.5f, CRAFTING_TABLE_ID, false, 0, true,
            Block.Shape.CUBE, TILE_TABLE_TOP, TILE_TABLE_SIDE, TILE_PLANKS));

    private static Block register(Block block) {
        BY_ID[block.id] = block;
        return block;
    }

    public static Block byId(int id) {
        if (id < 0 || id >= MAX_ID) return AIR;
        Block b = BY_ID[id];
        return b == null ? AIR : b;
    }

    public static boolean isOpaque(int id) {
        return id != AIR_ID && !byId(id).transparent;
    }
}
