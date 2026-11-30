package com.hanhong.client.modules.player;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.utils.PlayerUtils;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

public class AutoTool extends Module {

    private int originalSlot = -1;

    public AutoTool() {
        super("AutoTool", "挖掘方块时自动切到最快工具", Category.PLAYER);
    }

    @Override
    public void onTick() {
        if (!PlayerUtils.canAct() || mc().currentScreen != null) {
            return;
        }
        boolean mining = mc().options.attackKey.isPressed()
                && mc().crosshairTarget instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK;
        if (!mining) {
            restore();
            return;
        }
        BlockHitResult hit = (BlockHitResult) mc().crosshairTarget;
        var state = mc().world.getBlockState(hit.getBlockPos());
        if (state.isAir()) {
            return;
        }
        int bestSlot = -1;
        float bestSpeed = 1.0F;
        for (int i = 0; i < 9; i++) {
            ItemStack stack = mc().player.getInventory().getStack(i);
            if (stack.isEmpty()) {
                continue;
            }
            float speed = stack.getMiningSpeedMultiplier(state);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = i;
            }
        }
        if (bestSlot < 0) {
            return;
        }
        if (originalSlot < 0) {
            originalSlot = mc().player.getInventory().getSelectedSlot();
        }
        if (mc().player.getInventory().getSelectedSlot() != bestSlot) {
            mc().player.getInventory().setSelectedSlot(bestSlot);
            mc().player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket(bestSlot));
        }
    }

    private void restore() {
        if (originalSlot < 0) {
            return;
        }
        if (mc().player != null && mc().player.getInventory().getSelectedSlot() != originalSlot) {
            mc().player.getInventory().setSelectedSlot(originalSlot);
            mc().player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket(originalSlot));
        }
        originalSlot = -1;
    }

    @Override
    public void onDisable() {
        restore();
    }
}
