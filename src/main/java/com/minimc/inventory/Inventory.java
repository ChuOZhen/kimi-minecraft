package com.minimc.inventory;

/**
 * Player inventory: 9 hotbar slots (indices 0-8) plus a 27 slot backpack
 * (indices 9-35), with Minecraft-style stacking.
 */
public class Inventory {

    public static final int HOTBAR_SIZE = 9;
    public static final int SIZE = 36;

    private final ItemStack[] slots = new ItemStack[SIZE];
    private int selected; // hotbar index 0-8

    public ItemStack get(int index) {
        return slots[index];
    }

    public void set(int index, ItemStack stack) {
        slots[index] = stack;
    }

    public int getSelected() {
        return selected;
    }

    public void setSelected(int selected) {
        this.selected = Math.floorMod(selected, HOTBAR_SIZE);
    }

    public ItemStack getSelectedStack() {
        return slots[selected];
    }

    /**
     * Adds items, filling existing stacks first (hotbar then backpack), then
     * empty slots.
     *
     * @return the number of items that did not fit
     */
    public int add(int itemId, int count) {
        Item item = Items.byId(itemId);
        if (item == null) {
            return count;
        }
        // Pass 1: top up existing stacks.
        for (int i = 0; i < SIZE && count > 0; i++) {
            ItemStack s = slots[i];
            if (s != null && s.itemId == itemId && s.count < item.maxStack) {
                int moved = Math.min(item.maxStack - s.count, count);
                s.count += moved;
                count -= moved;
            }
        }
        // Pass 2: occupy empty slots.
        for (int i = 0; i < SIZE && count > 0; i++) {
            if (slots[i] == null || slots[i].isEmpty()) {
                int moved = Math.min(item.maxStack, count);
                slots[i] = new ItemStack(itemId, moved);
                count -= moved;
            }
        }
        return count;
    }

    /** Removes up to count items of the given id. @return actually removed. */
    public int remove(int itemId, int count) {
        int removed = 0;
        for (int i = 0; i < SIZE && removed < count; i++) {
            ItemStack s = slots[i];
            if (s != null && s.itemId == itemId) {
                int taken = Math.min(s.count, count - removed);
                s.count -= taken;
                removed += taken;
                if (s.count <= 0) {
                    slots[i] = null;
                }
            }
        }
        return removed;
    }

    public int countOf(int itemId) {
        int total = 0;
        for (ItemStack s : slots) {
            if (s != null && s.itemId == itemId) {
                total += s.count;
            }
        }
        return total;
    }

    /** Consumes one item from the selected hotbar slot. */
    public void consumeSelected() {
        ItemStack s = slots[selected];
        if (s != null && --s.count <= 0) {
            slots[selected] = null;
        }
    }

    public void clear() {
        for (int i = 0; i < SIZE; i++) {
            slots[i] = null;
        }
    }
}
