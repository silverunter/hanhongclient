package com.hanhong.client.utils;

import com.hanhong.client.HanHongClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;

public final class InvUtils {

    public static final int OFFHAND_HANDLER_SLOT = 45;

    private InvUtils() {
    }

    /**
     * Player inventory indices 0-8 are the hotbar and map to handler slots 36-44,
     * everything above maps one to one.
     */
    public static int handlerSlot(int inventoryIndex) {
        return inventoryIndex < 9 ? inventoryIndex + 36 : inventoryIndex;
    }

    /** Moves the item at {@code inventoryIndex} into the offhand slot. */
    public static void moveToOffhand(int inventoryIndex) {
        MinecraftClient mc = HanHongClient.mc();
        if (mc.player == null || mc.interactionManager == null) {
            return;
        }
        int syncId = mc.player.playerScreenHandler.syncId;
        if (inventoryIndex < 9) {
            mc.interactionManager.clickSlot(syncId, OFFHAND_HANDLER_SLOT, inventoryIndex, SlotActionType.SWAP, mc.player);
        } else {
            int slot = handlerSlot(inventoryIndex);
            mc.interactionManager.clickSlot(syncId, slot, 0, SlotActionType.PICKUP, mc.player);
            mc.interactionManager.clickSlot(syncId, OFFHAND_HANDLER_SLOT, 0, SlotActionType.PICKUP, mc.player);
            mc.interactionManager.clickSlot(syncId, slot, 0, SlotActionType.PICKUP, mc.player);
        }
    }

    public static int findInInventory(net.minecraft.item.Item item) {
        MinecraftClient mc = HanHongClient.mc();
        if (mc.player == null) {
            return -1;
        }
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() == item) {
                return i;
            }
        }
        return -1;
    }

    public static int findHotbarSlot(net.minecraft.item.Item item) {
        MinecraftClient mc = HanHongClient.mc();
        if (mc.player == null) {
            return -1;
        }
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() == item) {
                return i;
            }
        }
        return -1;
    }
}
