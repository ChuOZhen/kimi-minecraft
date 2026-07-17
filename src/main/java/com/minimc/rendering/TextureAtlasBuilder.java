package com.minimc.rendering;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.minimc.block.Blocks;

import java.util.Random;

/**
 * Generates the whole texture atlas procedurally at startup (8x4 grid of
 * 16x16 tiles). This keeps the project asset-free: no binary resources to
 * ship, and tiles are easy to tweak in code. Every tile uses a deterministic
 * per-tile RNG so visuals are stable between runs.
 */
public class TextureAtlasBuilder {

    public static final int TILE_SIZE = 16;
    public static final int COLS = 8;
    public static final int ROWS = 4;

    private final Texture texture;
    private final TextureRegion[] regions;

    public TextureAtlasBuilder() {
        Pixmap pixmap = new Pixmap(COLS * TILE_SIZE, ROWS * TILE_SIZE, Pixmap.Format.RGBA8888);
        paintAll(pixmap);
        texture = new Texture(pixmap);
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        pixmap.dispose();

        regions = new TextureRegion[COLS * ROWS];
        for (int i = 0; i < regions.length; i++) {
            int col = i % COLS;
            int row = i / COLS;
            regions[i] = new TextureRegion(texture, col * TILE_SIZE, row * TILE_SIZE,
                    TILE_SIZE, TILE_SIZE);
        }
    }

    public Texture getTexture() {
        return texture;
    }

    public TextureRegion region(int tile) {
        return regions[tile];
    }

    public void dispose() {
        texture.dispose();
    }

    // ------------------------------------------------------------ painting

    private void paintAll(Pixmap p) {
        noisyTile(p, Blocks.TILE_GRASS_TOP, 0x5FAE3C, 24);
        grassSide(p, Blocks.TILE_GRASS_SIDE);
        noisyTile(p, Blocks.TILE_DIRT, 0x8A5F3C, 26);
        noisyTile(p, Blocks.TILE_STONE, 0x7D7D7D, 14);
        logSide(p, Blocks.TILE_LOG_SIDE);
        logTop(p, Blocks.TILE_LOG_TOP);
        leaves(p, Blocks.TILE_LEAVES);
        water(p, Blocks.TILE_WATER);
        noisyTile(p, Blocks.TILE_SAND, 0xDBD3A0, 12);
        torch(p, Blocks.TILE_TORCH);
        ore(p, Blocks.TILE_COAL_ORE, 0x222222);
        ore(p, Blocks.TILE_IRON_ORE, 0xD8AF93);
        planks(p, Blocks.TILE_PLANKS);
        tableTop(p, Blocks.TILE_TABLE_TOP);
        planks(p, Blocks.TILE_TABLE_SIDE);
        for (int i = 0; i < 4; i++) {
            crack(p, Blocks.TILE_CRACK_0 + i, i + 1);
        }
        solidTile(p, Blocks.TILE_WHITE, 0xFFFFFF, 255);
        stick(p, Blocks.TILE_STICK);
        pickaxe(p, Blocks.TILE_WOOD_PICKAXE, 0xA07840);
        pickaxe(p, Blocks.TILE_STONE_PICKAXE, 0x8A8A8A);
        blob(p, Blocks.TILE_COAL_ITEM, 0x1E1E1E);
        blob(p, Blocks.TILE_BEEF, 0x7A3B2E);
        blob(p, Blocks.TILE_PORKCHOP, 0xE5989B);
        feather(p, Blocks.TILE_FEATHER);
        blob(p, Blocks.TILE_WOOL, 0xEDEDE6);
    }

    private void set(Pixmap p, int tile, int x, int y, int rgb, int alpha) {
        int col = tile % COLS;
        int row = tile / COLS;
        p.setColor(((rgb >> 16) & 0xFF) / 255f, ((rgb >> 8) & 0xFF) / 255f,
                (rgb & 0xFF) / 255f, alpha / 255f);
        p.drawPixel(col * TILE_SIZE + x, row * TILE_SIZE + y);
    }

    private Random rng(int tile) {
        return new Random(tile * 2654435761L + 42);
    }

    private void noisyTile(Pixmap p, int tile, int baseRgb, int amp) {
        Random r = rng(tile);
        int br = (baseRgb >> 16) & 0xFF, bg = (baseRgb >> 8) & 0xFF, bb = baseRgb & 0xFF;
        for (int y = 0; y < TILE_SIZE; y++) {
            for (int x = 0; x < TILE_SIZE; x++) {
                int n = r.nextInt(amp * 2 + 1) - amp;
                set(p, tile, x, y, rgb(clamp(br + n), clamp(bg + n), clamp(bb + n)), 255);
            }
        }
    }

    private void solidTile(Pixmap p, int tile, int rgb, int alpha) {
        for (int y = 0; y < TILE_SIZE; y++) {
            for (int x = 0; x < TILE_SIZE; x++) {
                set(p, tile, x, y, rgb, alpha);
            }
        }
    }

    private void grassSide(Pixmap p, int tile) {
        noisyTile(p, tile, 0x8A5F3C, 26);
        Random r = rng(tile + 999);
        for (int y = 0; y < 4; y++) {
            for (int x = 0; x < TILE_SIZE; x++) {
                int n = r.nextInt(49) - 24;
                set(p, tile, x, y, rgb(clamp(0x5F + n), clamp(0xAE + n), clamp(0x3C + n)), 255);
            }
        }
        // Ragged dirt/grass edge.
        for (int x = 0; x < TILE_SIZE; x += 2) {
            if (r.nextBoolean()) {
                int n = r.nextInt(49) - 24;
                set(p, tile, x, 4, rgb(clamp(0x5F + n), clamp(0xAE + n), clamp(0x3C + n)), 255);
            }
        }
    }

    private void logSide(Pixmap p, int tile) {
        Random r = rng(tile);
        for (int x = 0; x < TILE_SIZE; x++) {
            int base = (x % 4 == 0) ? 0x5E4226 : 0x6E4F2E;
            for (int y = 0; y < TILE_SIZE; y++) {
                int n = r.nextInt(17) - 8;
                set(p, tile, x, y, rgb(clamp(((base >> 16) & 0xFF) + n),
                        clamp(((base >> 8) & 0xFF) + n), clamp((base & 0xFF) + n)), 255);
            }
        }
    }

    private void logTop(Pixmap p, int tile) {
        for (int y = 0; y < TILE_SIZE; y++) {
            for (int x = 0; x < TILE_SIZE; x++) {
                int dx = x - 8, dy = y - 8;
                int dist = (int) Math.sqrt(dx * dx + dy * dy);
                int rgb = (dist % 3 == 0) ? 0x5E4226 : 0x9C7B4A;
                set(p, tile, x, y, rgb, 255);
            }
        }
    }

    private void leaves(Pixmap p, int tile) {
        Random r = rng(tile);
        for (int y = 0; y < TILE_SIZE; y++) {
            for (int x = 0; x < TILE_SIZE; x++) {
                int base = r.nextInt(5) == 0 ? 0x2F6B1F : 0x3E8229;
                int n = r.nextInt(21) - 10;
                set(p, tile, x, y, rgb(clamp(((base >> 16) & 0xFF) + n),
                        clamp(((base >> 8) & 0xFF) + n), clamp((base & 0xFF) + n)), 255);
            }
        }
    }

    private void water(Pixmap p, int tile) {
        Random r = rng(tile);
        for (int y = 0; y < TILE_SIZE; y++) {
            for (int x = 0; x < TILE_SIZE; x++) {
                int wave = ((x + y) % 6 == 0) ? 30 : 0;
                int n = r.nextInt(13) - 6;
                set(p, tile, x, y, rgb(clamp(0x2E + n), clamp(0x6B + n + wave / 2),
                        clamp(0xD8 + n + wave)), 190);
            }
        }
    }

    private void torch(Pixmap p, int tile) {
        solidTile(p, tile, 0x6E4F2E, 255);
        for (int y = 0; y < 5; y++) {
            for (int x = 5; x < 11; x++) {
                set(p, tile, x, y, y < 2 ? 0xFFE27A : 0xF7B733, 255);
            }
        }
    }

    private void ore(Pixmap p, int tile, int oreRgb) {
        noisyTile(p, tile, 0x7D7D7D, 14);
        Random r = rng(tile + 31);
        for (int i = 0; i < 5; i++) {
            int cx = 2 + r.nextInt(12);
            int cy = 2 + r.nextInt(12);
            for (int dx = 0; dx < 2; dx++) {
                for (int dy = 0; dy < 2; dy++) {
                    set(p, tile, Math.min(15, cx + dx), Math.min(15, cy + dy), oreRgb, 255);
                }
            }
        }
    }

    private void planks(Pixmap p, int tile) {
        Random r = rng(tile);
        for (int y = 0; y < TILE_SIZE; y++) {
            for (int x = 0; x < TILE_SIZE; x++) {
                boolean seam = (y % 4 == 3) || (x % 8 == 7 && y % 8 < 4) || (x % 8 == 3 && y % 8 >= 4);
                int base = seam ? 0x6E5330 : 0xA98850;
                int n = r.nextInt(13) - 6;
                set(p, tile, x, y, rgb(clamp(((base >> 16) & 0xFF) + n),
                        clamp(((base >> 8) & 0xFF) + n), clamp((base & 0xFF) + n)), 255);
            }
        }
    }

    private void tableTop(Pixmap p, int tile) {
        planks(p, tile);
        for (int i = 2; i < 14; i++) {
            set(p, tile, i, 2, 0x5E4226, 255);
            set(p, tile, i, 13, 0x5E4226, 255);
            set(p, tile, 2, i, 0x5E4226, 255);
            set(p, tile, 13, i, 0x5E4226, 255);
        }
    }

    /** Crack overlay stages: increasingly dense dark jagged lines. */
    private void crack(Pixmap p, int tile, int stage) {
        Random r = rng(tile + 77);
        int lines = stage * 5;
        for (int i = 0; i < lines; i++) {
            int x = r.nextInt(TILE_SIZE);
            int y = r.nextInt(TILE_SIZE);
            int len = 2 + r.nextInt(4 + stage * 2);
            int dxs = r.nextInt(3) - 1;
            int dys = r.nextInt(3) - 1;
            if (dxs == 0 && dys == 0) {
                dxs = 1;
            }
            for (int s = 0; s < len; s++) {
                int px = x + dxs * s;
                int py = y + dys * s;
                if (px >= 0 && px < TILE_SIZE && py >= 0 && py < TILE_SIZE) {
                    set(p, tile, px, py, 0x101010, 200);
                }
            }
        }
    }

    private void stick(Pixmap p, int tile) {
        for (int i = 3; i < 13; i++) {
            set(p, tile, i, 15 - i, 0x8A6A3C, 255);
            set(p, tile, i + 1, 15 - i, 0x6E5330, 255);
        }
    }

    private void pickaxe(Pixmap p, int tile, int headRgb) {
        stick(p, tile);
        for (int x = 2; x < 14; x++) {
            set(p, tile, x, 2, headRgb, 255);
            set(p, tile, x, 3, headRgb, 255);
        }
        set(p, tile, 2, 4, headRgb, 255);
        set(p, tile, 13, 4, headRgb, 255);
        set(p, tile, 3, 4, headRgb, 255);
        set(p, tile, 12, 4, headRgb, 255);
    }

    private void blob(Pixmap p, int tile, int rgb) {
        Random r = rng(tile);
        for (int y = 4; y < 12; y++) {
            for (int x = 4; x < 12; x++) {
                int dx = x - 8, dy = y - 8;
                if (dx * dx + dy * dy <= 14) {
                    int n = r.nextInt(21) - 10;
                    set(p, tile, x, y, rgb(clamp(((rgb >> 16) & 0xFF) + n),
                            clamp(((rgb >> 8) & 0xFF) + n), clamp((rgb & 0xFF) + n)), 255);
                }
            }
        }
    }

    private void feather(Pixmap p, int tile) {
        for (int i = 2; i < 14; i++) {
            set(p, tile, i, i, 0xF2F2F2, 255);
            if (i > 3 && i < 12) {
                set(p, tile, i - 1, i, 0xDDDDDD, 255);
                set(p, tile, i, i - 1, 0xDDDDDD, 255);
            }
        }
    }

    private static int rgb(int r, int g, int b) {
        return (r << 16) | (g << 8) | b;
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }
}
