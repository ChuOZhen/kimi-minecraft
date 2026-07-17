package com.minimc.crafting;

import com.minimc.block.Blocks;
import com.minimc.inventory.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * Crafting recipe registry (spec section 22). All recipes work both in the
 * 2x2 player grid and the 3x3 crafting table grid except the pickaxes, which
 * need the 3x3 table.
 */
public final class Recipes {

    private Recipes() {
    }

    private static final int P = Blocks.OAK_PLANKS_ID;
    private static final int L = Blocks.OAK_LOG_ID;
    private static final int S = Items.STICK_ID;
    private static final int C = Items.COAL_ID;
    private static final int ST = Blocks.STONE_ID;

    private static final List<Recipe> ALL = new ArrayList<>();

    static {
        // Wood -> 4 planks
        ALL.add(new Recipe(1, 1, new int[]{L}, P, 4));
        // 2 planks -> 4 sticks
        ALL.add(new Recipe(1, 2, new int[]{P, P}, S, 4));
        // 4 planks -> crafting table
        ALL.add(new Recipe(2, 2, new int[]{P, P, P, P}, Blocks.CRAFTING_TABLE_ID, 1));
        // coal + stick -> 4 torches
        ALL.add(new Recipe(1, 2, new int[]{C, S}, Blocks.TORCH_ID, 4));
        // wooden pickaxe
        ALL.add(new Recipe(3, 3, new int[]{
                P, P, P,
                0, S, 0,
                0, S, 0}, Items.WOODEN_PICKAXE_ID, 1));
        // stone pickaxe
        ALL.add(new Recipe(3, 3, new int[]{
                ST, ST, ST,
                0, S, 0,
                0, S, 0}, Items.STONE_PICKAXE_ID, 1));
    }

    public static List<Recipe> all() {
        return ALL;
    }

    /**
     * Finds the recipe matching the current grid contents.
     *
     * @return the matching recipe, or null
     */
    public static Recipe findMatch(int gridWidth, int gridHeight, int[] grid) {
        for (Recipe recipe : ALL) {
            if (recipe.matches(gridWidth, gridHeight, grid)) {
                return recipe;
            }
        }
        return null;
    }
}
