package com.hanhong.client.modules.movement;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.utils.PlayerUtils;

public class Sprint extends Module {

    public Sprint() {
        super("Sprint", "自动疾跑", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (!PlayerUtils.canAct()) {
            return;
        }
        if (mc().options.forwardKey.isPressed() && !mc().player.isSneaking() && !mc().player.isUsingItem()
                && mc().player.getHungerManager().getFoodLevel() > 6) {
            mc().player.setSprinting(true);
        }
    }
}
