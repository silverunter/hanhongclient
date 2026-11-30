package com.hanhong.client.modules.player;

import com.hanhong.client.HanHongClient;
import com.hanhong.client.mixin.MinecraftClientAccessor;
import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.utils.PlayerUtils;

public class FastPlace extends Module {

    public FastPlace() {
        super("FastPlace", "取消方块放置冷却", Category.PLAYER);
    }

    @Override
    public void onTick() {
        if (!PlayerUtils.canAct() || mc().currentScreen != null) {
            return;
        }
        if (!mc().options.useKey.isPressed()) {
            return;
        }
        ((MinecraftClientAccessor) HanHongClient.mc()).hanhong$setItemUseCooldown(0);
    }
}
