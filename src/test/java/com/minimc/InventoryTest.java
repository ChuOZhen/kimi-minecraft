package com.minimc;

import com.minimc.inventory.Inventory;
import com.minimc.inventory.ItemStack;
import com.minimc.block.Blocks;
import com.minimc.inventory.Items;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class InventoryTest {

    @Test
    void stackingAndRemoval() {
        Inventory inv = new Inventory();
        assertEquals(0, inv.add(Blocks.DIRT_ID, 10));
        // Adding 70 more: fills slot 0 to 64, then creates a second stack of 16.
        assertEquals(0, inv.add(Blocks.DIRT_ID, 70));
        assertEquals(80, inv.countOf(Blocks.DIRT_ID));

        assertEquals(0, inv.add(Items.STICK_ID, 100));
        assertEquals(100, inv.countOf(Items.STICK_ID));

        int removed = inv.remove(Blocks.DIRT_ID, 70);
        assertEquals(70, removed);
        assertEquals(10, inv.countOf(Blocks.DIRT_ID));
    }

    @Test
    void hotbarSelection() {
        Inventory inv = new Inventory();
        inv.add(Blocks.OAK_LOG_ID, 5);
        inv.setSelected(0);
        ItemStack selected = inv.getSelectedStack();
        assertNotNull(selected);
        assertEquals(Blocks.OAK_LOG_ID, selected.itemId);
        inv.setSelected(12);
        assertEquals(3, inv.getSelected());
    }

    @Test
    void fullInventoryDropsRemainder() {
        Inventory inv = new Inventory();
        for (int i = 0; i < Inventory.SIZE; i++) {
            inv.set(i, new ItemStack(Blocks.STONE_ID, 64));
        }
        int leftover = inv.add(Blocks.DIRT_ID, 10);
        assertEquals(10, leftover);
    }
}
