package com.minimc.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;
import com.minimc.inventory.Inventory;
import com.minimc.inventory.Item;
import com.minimc.inventory.ItemStack;
import com.minimc.player.Player;
import com.minimc.rendering.TextureAtlasBuilder;

/**
 * In-game HUD (spec section 23): crosshair, health hearts, hunger icons and
 * the 9-slot hotbar with item icons and stack counts.
 */
public class Hud implements Disposable {

    private static final int SLOT = 40;
    private static final int SLOT_PAD = 2;

    private final SpriteBatch batch = new SpriteBatch();
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final BitmapFont font = new BitmapFont();

    public Hud() {
        font.getData().setScale(0.9f);
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    public ShapeRenderer getShapes() {
        return shapes;
    }

    public BitmapFont getFont() {
        return font;
    }

    /** Draws an item icon centered in a rect. Shared with the inventory UI. */
    public static void drawItemIcon(SpriteBatch batch, TextureAtlasBuilder atlas,
                                    BitmapFont font, ItemStack stack,
                                    float x, float y, float size) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        Item item = stack.item();
        if (item != null) {
            batch.draw(atlas.region(item.tile), x + 4, y + 4, size - 8, size - 8);
        }
        if (stack.count > 1) {
            font.setColor(Color.WHITE);
            font.draw(batch, String.valueOf(stack.count), x + size - 18, y + 12);
        }
    }

    public void draw(Player player, TextureAtlasBuilder atlas) {
        float w = Gdx.graphics.getWidth();
        float h = Gdx.graphics.getHeight();

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        drawCrosshair(shapes, w, h);
        drawHearts(shapes, player, w);
        drawHunger(shapes, player, w);
        drawHotbarBackground(shapes, player, w);
        shapes.end();

        batch.begin();
        drawHotbarItems(player, atlas, w);
        batch.end();
    }

    private void drawCrosshair(ShapeRenderer s, float w, float h) {
        s.setColor(1, 1, 1, 0.8f);
        float cx = w / 2f;
        float cy = h / 2f;
        s.rect(cx - 8, cy - 1, 16, 2);
        s.rect(cx - 1, cy - 8, 2, 16);
    }

    private void drawHearts(ShapeRenderer s, Player player, float w) {
        int hotbarWidth = 9 * (SLOT + SLOT_PAD * 2);
        float x0 = w / 2f - hotbarWidth / 2f;
        float y = 62;
        for (int i = 0; i < 10; i++) {
            int hp = player.health - i * 2;
            s.setColor(0.2f, 0.2f, 0.2f, 0.9f);
            s.rect(x0 + i * 18, y, 14, 12);
            if (hp >= 2) {
                s.setColor(0.85f, 0.1f, 0.15f, 1f);
                s.rect(x0 + i * 18 + 1, y + 1, 12, 10);
            } else if (hp == 1) {
                s.setColor(0.85f, 0.1f, 0.15f, 1f);
                s.rect(x0 + i * 18 + 1, y + 1, 6, 10);
            }
        }
    }

    private void drawHunger(ShapeRenderer s, Player player, float w) {
        int hotbarWidth = 9 * (SLOT + SLOT_PAD * 2);
        float x1 = w / 2f + hotbarWidth / 2f;
        float y = 62;
        for (int i = 0; i < 10; i++) {
            int food = player.hunger - i * 2;
            float x = x1 - (i + 1) * 18;
            s.setColor(0.2f, 0.2f, 0.2f, 0.9f);
            s.rect(x, y, 14, 12);
            if (food >= 2) {
                s.setColor(0.6f, 0.35f, 0.15f, 1f);
                s.rect(x + 1, y + 1, 12, 10);
            } else if (food == 1) {
                s.setColor(0.6f, 0.35f, 0.15f, 1f);
                s.rect(x + 1, y + 1, 6, 10);
            }
        }
    }

    private void drawHotbarBackground(ShapeRenderer s, Player player, float w) {
        int hotbarWidth = 9 * (SLOT + SLOT_PAD * 2);
        float x0 = w / 2f - hotbarWidth / 2f;
        for (int i = 0; i < 9; i++) {
            float x = x0 + i * (SLOT + SLOT_PAD * 2);
            boolean selected = i == player.inventory.getSelected();
            s.setColor(0f, 0f, 0f, 0.5f);
            s.rect(x, 10, SLOT, SLOT);
            if (selected) {
                s.setColor(1f, 1f, 1f, 0.9f);
                s.rect(x, 10, SLOT, 3);
                s.rect(x, 10 + SLOT - 3, SLOT, 3);
                s.rect(x, 10, 3, SLOT);
                s.rect(x + SLOT - 3, 10, 3, SLOT);
            }
        }
    }

    private void drawHotbarItems(Player player, TextureAtlasBuilder atlas, float w) {
        int hotbarWidth = 9 * (SLOT + SLOT_PAD * 2);
        float x0 = w / 2f - hotbarWidth / 2f;
        Inventory inv = player.inventory;
        for (int i = 0; i < 9; i++) {
            float x = x0 + i * (SLOT + SLOT_PAD * 2);
            drawItemIcon(batch, atlas, font, inv.get(i), x, 10, SLOT);
        }
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapes.dispose();
        font.dispose();
    }
}
