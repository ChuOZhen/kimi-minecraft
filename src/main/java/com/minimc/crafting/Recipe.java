package com.minimc.crafting;

/**
 * A shaped crafting recipe. Patterns are position-independent: both the recipe
 * and the crafting grid contents are normalized (empty border rows/columns
 * trimmed) before comparison, so a 1x2 pattern matches anywhere in a 3x3 grid.
 * A zero in the pattern means "empty slot".
 */
public class Recipe {

    public final int width;
    public final int height;
    /** Row-major pattern, 0 = empty. */
    public final int[] pattern;
    public final int resultItemId;
    public final int resultCount;

    public Recipe(int width, int height, int[] pattern, int resultItemId, int resultCount) {
        this.width = width;
        this.height = height;
        this.pattern = pattern;
        this.resultItemId = resultItemId;
        this.resultCount = resultCount;
    }

    /**
     * @param gridWidth  width of the crafting grid
     * @param gridHeight height of the crafting grid
     * @param grid       row-major item ids, 0 = empty
     * @return true if the trimmed grid equals this recipe's trimmed pattern
     */
    public boolean matches(int gridWidth, int gridHeight, int[] grid) {
        int[] trimmedGrid = trim(gridWidth, gridHeight, grid);
        int[] trimmedPattern = trim(width, height, pattern);
        if (trimmedGrid == null || trimmedPattern == null) {
            return trimmedGrid == trimmedPattern; // both empty
        }
        int gw = trimmedGrid[0];
        int gh = trimmedGrid[1];
        int pw = trimmedPattern[0];
        int ph = trimmedPattern[1];
        if (gw != pw || gh != ph) {
            return false;
        }
        for (int i = 0; i < gw * gh; i++) {
            if (trimmedGrid[2 + i] != trimmedPattern[2 + i]) {
                return false;
            }
        }
        return true;
    }

    /**
     * Trims empty border rows and columns.
     *
     * @return int[] {trimmedWidth, trimmedHeight, cells...} or null when empty
     */
    private static int[] trim(int w, int h, int[] cells) {
        int minX = w, minY = h, maxX = -1, maxY = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (cells[x + y * w] != 0) {
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                }
            }
        }
        if (maxX < 0) {
            return null;
        }
        int tw = maxX - minX + 1;
        int th = maxY - minY + 1;
        int[] out = new int[2 + tw * th];
        out[0] = tw;
        out[1] = th;
        for (int y = 0; y < th; y++) {
            for (int x = 0; x < tw; x++) {
                out[2 + x + y * tw] = cells[(minX + x) + (minY + y) * w];
            }
        }
        return out;
    }
}
