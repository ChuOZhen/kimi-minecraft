package com.minimc.entity;

import com.minimc.inventory.Items;

/** The four passive plains animals required by the spec (section 20). */
public enum AnimalType {
    COW(0.45f, 1.3f, 10, Items.BEEF_ID, 1, 3, 0.45f, 0.32f, 0.24f),
    PIG(0.4f, 0.9f, 10, Items.PORKCHOP_ID, 1, 3, 0.95f, 0.62f, 0.66f),
    SHEEP(0.45f, 1.2f, 8, Items.WOOL_ID, 1, 1, 0.9f, 0.9f, 0.86f),
    CHICKEN(0.25f, 0.6f, 4, Items.FEATHER_ID, 0, 2, 0.95f, 0.95f, 0.92f);

    public final float halfWidth;
    public final float height;
    public final int maxHealth;
    public final int dropItemId;
    public final int minDrops;
    public final int maxDrops;
    public final float r, g, b;

    AnimalType(float halfWidth, float height, int maxHealth, int dropItemId,
               int minDrops, int maxDrops, float r, float g, float b) {
        this.halfWidth = halfWidth;
        this.height = height;
        this.maxHealth = maxHealth;
        this.dropItemId = dropItemId;
        this.minDrops = minDrops;
        this.maxDrops = maxDrops;
        this.r = r;
        this.g = g;
        this.b = b;
    }
}
