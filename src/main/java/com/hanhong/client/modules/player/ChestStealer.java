package com.hanhong.client.modules.player;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.setting.BooleanSetting;
import com.hanhong.client.setting.NumberSetting;
import com.hanhong.client.utils.PlayerUtils;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

public class ChestStealer extends Module {

    private final NumberSetting delay = add(new NumberSetting("Delay", 1.0, 0.0, 10.0, 1.0, "t"));
    private final BooleanSetting ignoreHotbar = add(new BooleanSetting("SkipHotbar", true));

    private long lastClick;

    public ChestStealer() {
        super("ChestStealer", "打开箱子时自动把物品搬进背包", Category.PLAYER);
    }

    @Override
    public void onTick() {
        if (!PlayerUtils.canAct()) {
            return;
        }
        if (!(mc().currentScreen instanceof GenericContainerScreen screen)) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastClick < delay.getValue() * 50.0D) {
            return;
        }
        int containerSize = screen.getScreenHandler().getInventory().size();
        for (Slot slot : screen.getScreenHandler().slots) {
            if (slot.inventory == mc().player.getInventory()) {
                continue;
            }
            if (slot.getIndex() >= containerSize) {
                continue;
            }
            ItemStack stack = slot.getStack();
            if (stack.isEmpty()) {
                continue;
            }
            if (ignoreHotbar.get() && slot.getIndex() < 9) {
                continue;
            }
            lastClick = now;
            mc().interactionManager.clickSlot(screen.getScreenHandler().syncId, slot.id, 0,
                    SlotActionType.QUICK_MOVE, mc().player);
            return;
        }
    }
}
