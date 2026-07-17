package com.minimc;

import com.minimc.block.Blocks;
import com.minimc.crafting.Recipe;
import com.minimc.crafting.Recipes;
import com.minimc.inventory.Items;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class RecipeTest {

    @Test
    void planksRecipe() {
        int[] grid = {Blocks.OAK_LOG_ID, 0, 0, 0};
        Recipe recipe = Recipes.findMatch(2, 2, grid);
        assertNotNull(recipe);
        assertEquals(Blocks.OAK_PLANKS_ID, recipe.resultItemId);
        assertEquals(4, recipe.resultCount);
    }

    @Test
    void sticksRecipe() {
        int[] grid = {
                0, 0, 0,
                Blocks.OAK_PLANKS_ID, 0, 0,
                Blocks.OAK_PLANKS_ID, 0, 0};
        Recipe recipe = Recipes.findMatch(3, 3, grid);
        assertNotNull(recipe);
        assertEquals(Items.STICK_ID, recipe.resultItemId);
        assertEquals(4, recipe.resultCount);
    }

    @Test
    void woodPickaxeRequiresThreeByThree() {
        int[] grid = {
                Blocks.OAK_PLANKS_ID, Blocks.OAK_PLANKS_ID, Blocks.OAK_PLANKS_ID,
                0, Items.STICK_ID, 0,
                0, Items.STICK_ID, 0};
        assertNull(Recipes.findMatch(2, 2, grid)); // not enough room
        Recipe recipe = Recipes.findMatch(3, 3, grid);
        assertNotNull(recipe);
        assertEquals(Items.WOODEN_PICKAXE_ID, recipe.resultItemId);
    }

    @Test
    void stonePickaxeRecipe() {
        int[] grid = {
                Blocks.STONE_ID, Blocks.STONE_ID, Blocks.STONE_ID,
                0, Items.STICK_ID, 0,
                0, Items.STICK_ID, 0};
        Recipe recipe = Recipes.findMatch(3, 3, grid);
        assertNotNull(recipe);
        assertEquals(Items.STONE_PICKAXE_ID, recipe.resultItemId);
    }

    @Test
    void torchRecipe() {
        int[] grid = {
                0, Items.COAL_ID, 0,
                0, Items.STICK_ID, 0,
                0, 0, 0};
        Recipe recipe = Recipes.findMatch(3, 3, grid);
        assertNotNull(recipe);
        assertEquals(Blocks.TORCH_ID, recipe.resultItemId);
        assertEquals(4, recipe.resultCount);
    }
}
