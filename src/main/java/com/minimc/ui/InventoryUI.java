package com.minimc.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.minimc.crafting.Recipe;
import com.minimc.crafting.Recipes;
import com.minimc.inventory.Inventory;
import com.minimc.inventory.Item;
import com.minimc.inventory.ItemStack;
import com.minimc.player.Player;
import com.minimc.rendering.TextureAtlasBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * Inventory and crafting-table overlay (spec sections 21-23). Custom-drawn
 * (ShapeRenderer + SpriteBatch) with classic Minecraft mouse semantics:
 * left click picks up / places / swaps stacks, right click places one item or
 * picks up half a stack. The player inventory has a 2x2 crafting grid; the
 * crafting table opens the same UI with a 3x3 grid.
 */
public class InventoryUI {

    public enum Mode {
        PLAYER(2, "Inventory"),
        TABLE(3, "Crafting Table");

        final int gridSize;
        final String title;

        Mode(int gridSize, String title) {
            this.gridSize = gridSize;
            this.title = title;
        }
    }

    /** Sink for items that no longer fit into the inventory (dropped items). */
    public interface DropSink {
        void drop(int itemId, int count);
    }

    private static final int KIND_INVENTORY = 0;
    private static final int KIND_GRID = 1;
    private static final int KIND_RESULT = 2;

    private static final float SLOT = 44;
    private static final float GAP = 4;

    private static class Slot {
        float x, y;
        int kind, index;
    }

    private final Player player;
    private final List<Slot> slots = new ArrayList<>();

    private boolean open;
    private Mode mode = Mode.PLAYER;
    private ItemStack held;
    private ItemStack[] craftGrid = new ItemStack[4];

    public InventoryUI(Player player) {
        this.player = player;
    }

    public boolean isOpen() {
        return open;
    }

    public Mode getMode() {
        return mode;
    }

    public void open(Mode mode) {
        this.mode = mode;
        this.open = true;
        if (craftGrid == null || craftGrid.length != mode.gridSize * mode.gridSize) {
            craftGrid = new ItemStack[mode.gridSize * mode.gridSize];
        }
    }

    /** Closes the UI, returning grid/cursor items to the inventory. */
    public void close(DropSink dropSink) {
        open = false;
        for (int i = 0; i < craftGrid.length; i++) {
            ItemStack s = craftGrid[i];
            if (s != null && !s.isEmpty()) {
                returnToInventory(s, dropSink);
            }
            craftGrid[i] = null;
        }
        if (held != null && !held.isEmpty()) {
            returnToInventory(held, dropSink);
        }
        held = null;
    }

    private void returnToInventory(ItemStack stack, DropSink dropSink) {
        int leftover = player.inventory.add(stack.itemId, stack.count);
        if (leftover > 0 && dropSink != null) {
            dropSink.drop(stack.itemId, leftover);
        }
    }

    // ------------------------------------------------------------- layout

    private void layout(float screenW, float screenH) {
        slots.clear();
        int grid = mode.gridSize;
        float panelW = 9 * (SLOT + GAP) + GAP * 3;
        float gridH = grid * (SLOT + GAP) + GAP;
        float panelH = 30 + gridH + 12 + 3 * (SLOT + GAP) + 8 + (SLOT + GAP) + GAP;
        float x0 = screenW / 2f - panelW / 2f + GAP * 2;
        float top = screenH / 2f + panelH / 2f - 30;

        // Crafting grid (top-left of the panel).
        for (int gy = 0; gy < grid; gy++) {
            for (int gx = 0; gx < grid; gx++) {
                Slot s = new Slot();
                s.x = x0 + gx * (SLOT + GAP);
                s.y = top - gy * (SLOT + GAP) - SLOT;
                s.kind = KIND_GRID;
                s.index = gx + gy * grid;
                slots.add(s);
            }
        }
        // Result slot to the right of the grid.
        Slot result = new Slot();
        result.x = x0 + grid * (SLOT + GAP) + 60;
        result.y = top - (gridH - SLOT) / 2f - SLOT;
        result.kind = KIND_RESULT;
        slots.add(result);

        // Backpack (27 slots).
        float invTop = top - gridH - 12;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                Slot s = new Slot();
                s.x = x0 + col * (SLOT + GAP);
                s.y = invTop - row * (SLOT + GAP) - SLOT;
                s.kind = KIND_INVENTORY;
                s.index = Inventory.HOTBAR_SIZE + col + row * 9;
                slots.add(s);
            }
        }
        // Hotbar.
        float hotTop = invTop - 3 * (SLOT + GAP) - 8;
        for (int col = 0; col < 9; col++) {
            Slot s = new Slot();
            s.x = x0 + col * (SLOT + GAP);
            s.y = hotTop - SLOT;
            s.kind = KIND_INVENTORY;
            s.index = col;
            slots.add(s);
        }
    }

    // ------------------------------------------------------------ drawing

    public void render(SpriteBatch batch, ShapeRenderer shapes, BitmapFont font,
                       TextureAtlasBuilder atlas) {
        if (!open) {
            return;
        }
        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();
        layout(w, h);

        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE;
        float maxX = Float.MIN_VALUE, maxY = Float.MIN_VALUE;
        for (Slot s : slots) {
            minX = Math.min(minX, s.x);
            minY = Math.min(minY, s.y);
            maxX = Math.max(maxX, s.x + SLOT);
            maxY = Math.max(maxY, s.y + SLOT);
        }

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0f, 0f, 0f, 0.55f);
        shapes.rect(0, 0, w, h); // dim the game
        shapes.setColor(0.16f, 0.16f, 0.18f, 0.97f);
        shapes.rect(minX - 12, minY - 12, maxX - minX + 24, maxY - minY + 44);
        for (Slot s : slots) {
            shapes.setColor(0.35f, 0.35f, 0.38f, 1f);
            shapes.rect(s.x, s.y, SLOT, SLOT);
            shapes.setColor(0.22f, 0.22f, 0.24f, 1f);
            shapes.rect(s.x + 2, s.y + 2, SLOT - 4, SLOT - 4);
        }
        shapes.end();

        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(batch, mode.title, minX - 8, maxY + 26);
        for (Slot s : slots) {
            ItemStack stack = stackFor(s);
            if (s.kind == KIND_RESULT) {
                Recipe recipe = currentRecipe();
                stack = recipe != null ? new ItemStack(recipe.resultItemId, recipe.resultCount) : null;
            }
            Hud.drawItemIcon(batch, atlas, font, stack, s.x, s.y, SLOT);
        }
        // Arrow between grid and result.
        Slot grid0 = slots.get(0);
        font.draw(batch, "->", grid0.x + mode.gridSize * (SLOT + GAP) + 24, maxY - gridHeight() / 2f);
        // Cursor stack.
        if (held != null && !held.isEmpty()) {
            Hud.drawItemIcon(batch, atlas, font, held,
                    Gdx.input.getX() - SLOT / 2f,
                    h - Gdx.input.getY() - SLOT / 2f, SLOT);
        }
        batch.end();
    }

    private float gridHeight() {
        return mode.gridSize * (SLOT + GAP) + GAP;
    }

    private ItemStack stackFor(Slot s) {
        if (s.kind == KIND_INVENTORY) {
            return player.inventory.get(s.index);
        }
        if (s.kind == KIND_GRID) {
            return craftGrid[s.index];
        }
        return null;
    }

    private void setStack(Slot s, ItemStack stack) {
        if (s.kind == KIND_INVENTORY) {
            player.inventory.set(s.index, stack);
        } else if (s.kind == KIND_GRID) {
            craftGrid[s.index] = stack;
        }
    }

    private Recipe currentRecipe() {
        int[] ids = new int[craftGrid.length];
        for (int i = 0; i < craftGrid.length; i++) {
            ids[i] = craftGrid[i] != null && !craftGrid[i].isEmpty() ? craftGrid[i].itemId : 0;
        }
        return Recipes.findMatch(mode.gridSize, mode.gridSize, ids);
    }

    // ------------------------------------------------------------ clicking

    /** Call on mouse press; uses Gdx.input coordinates directly. */
    public void handleClick(int button) {
        if (!open) {
            return;
        }
        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();
        layout(w, h);
        float mx = Gdx.input.getX();
        float my = h - Gdx.input.getY();

        for (Slot s : slots) {
            if (mx < s.x || mx > s.x + SLOT || my < s.y || my > s.y + SLOT) {
                continue;
            }
            if (s.kind == KIND_RESULT) {
                if (button == com.badlogic.gdx.Input.Buttons.LEFT) {
                    craft();
                }
                return;
            }
            if (button == com.badlogic.gdx.Input.Buttons.LEFT) {
                leftClick(s);
            } else if (button == com.badlogic.gdx.Input.Buttons.RIGHT) {
                rightClick(s);
            }
            return;
        }
    }

    private void leftClick(Slot slot) {
        ItemStack s = stackFor(slot);
        if (held == null || held.isEmpty()) {
            if (s != null && !s.isEmpty()) {
                held = s;
                setStack(slot, null);
            }
        } else if (s == null || s.isEmpty()) {
            setStack(slot, held);
            held = null;
        } else if (s.itemId == held.itemId) {
            s.mergeFrom(held);
            if (held.count <= 0) {
                held = null;
            }
        } else {
            setStack(slot, held);
            held = s;
        }
    }

    private void rightClick(Slot slot) {
        ItemStack s = stackFor(slot);
        if (held != null && !held.isEmpty()) {
            Item item = held.item();
            if (s == null || s.isEmpty()) {
                setStack(slot, new ItemStack(held.itemId, 1));
                decrementHeld();
            } else if (s.itemId == held.itemId && s.count < item.maxStack) {
                s.count++;
                decrementHeld();
            }
        } else if (s != null && !s.isEmpty()) {
            int take = (s.count + 1) / 2;
            held = new ItemStack(s.itemId, take);
            s.count -= take;
            if (s.count <= 0) {
                setStack(slot, null);
            }
        }
    }

    private void decrementHeld() {
        if (held != null && --held.count <= 0) {
            held = null;
        }
    }

    /** Crafts once: consumes one item per grid slot, puts result on cursor. */
    private void craft() {
        Recipe recipe = currentRecipe();
        if (recipe == null) {
            return;
        }
        Item resultItem = com.minimc.inventory.Items.byId(recipe.resultItemId);
        if (resultItem == null) {
            return;
        }
        if (held != null && (!held.isEmpty())) {
            if (held.itemId != recipe.resultItemId
                    || held.count + recipe.resultCount > resultItem.maxStack) {
                return; // cursor busy with a different stack
            }
        }
        for (int i = 0; i < craftGrid.length; i++) {
            ItemStack s = craftGrid[i];
            if (s != null && --s.count <= 0) {
                craftGrid[i] = null;
            }
        }
        if (held == null || held.isEmpty()) {
            held = new ItemStack(recipe.resultItemId, recipe.resultCount);
        } else {
            held.count += recipe.resultCount;
        }
    }
}
