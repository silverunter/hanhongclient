package com.hanhong.client.modules.combat;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.setting.NumberSetting;
import com.hanhong.client.utils.InvUtils;
import com.hanhong.client.utils.PlayerUtils;
import com.hanhong.client.utils.Timer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class AutoTotem extends Module {

    private final NumberSetting delay = add(new NumberSetting("Delay", 2.0, 0.0, 20.0, 1.0, "t"));

    private final Timer timer = new Timer();

    public AutoTotem() {
        super("AutoTotem", "副手没有图腾时自动补上", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (!PlayerUtils.canAct() || mc().currentScreen != null) {
            return;
        }
        ItemStack offhand = mc().player.getOffHandStack();
        if (offhand.getItem() == Items.TOTEM_OF_UNDYING) {
            timer.reset();
            return;
        }
        if (!timer.hasPassed(delay.getValue() * 50.0D)) {
            return;
        }
        int slot = InvUtils.findInInventory(Items.TOTEM_OF_UNDYING);
        if (slot < 0) {
            return;
        }
        timer.reset();
        InvUtils.moveToOffhand(slot);
    }
}
