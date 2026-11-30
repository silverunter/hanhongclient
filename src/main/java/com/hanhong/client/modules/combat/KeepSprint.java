package com.hanhong.client.modules.combat;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.utils.PlayerUtils;

public class KeepSprint extends Module {

    public KeepSprint() {
        super("KeepSprint", "击打目标后保持疾跑速度", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (!PlayerUtils.canAct()) {
            return;
        }
        if (mc().options.attackKey.isPressed() && !mc().player.isSneaking() && !mc().player.isUsingItem()) {
            mc().player.setSprinting(true);
        }
    }
}
