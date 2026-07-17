package com.minimc.inventory;

/** A mutable stack of identical items living in an inventory slot. */
public class ItemStack {

    public int itemId;
    public int count;

    public ItemStack(int itemId, int count) {
        this.itemId = itemId;
        this.count = count;
    }

    public Item item() {
        return Items.byId(itemId);
    }

    public boolean isEmpty() {
        return count <= 0 || !Items.exists(itemId);
    }

    public ItemStack copy() {
        return new ItemStack(itemId, count);
    }

    /** Moves as many items as possible from other into this stack. */
    public void mergeFrom(ItemStack other) {
        if (other == null || other.isEmpty() || other.itemId != itemId) {
            return;
        }
        int space = item().maxStack - count;
        int moved = Math.min(space, other.count);
        count += moved;
        other.count -= moved;
    }
}
