package com.hanhong.client.modules.misc;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.setting.NumberSetting;
import com.hanhong.client.utils.PlayerUtils;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;

public class FastBreak extends Module {

    private final NumberSetting extra = add(new NumberSetting("Extra", 2.0, 1.0, 5.0, 1.0, "x"));

    public FastBreak() {
        super("FastBreak", "每 tick 追加挖掘进度，加快破方块", Category.MISC);
    }

    @Override
    public void onTick() {
        if (!PlayerUtils.canAct() || mc().currentScreen != null) {
            return;
        }
        if (!mc().options.attackKey.isPressed()) {
            return;
        }
        if (!(mc().crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            return;
        }
        for (int i = 0; i < extra.getInt(); i++) {
            mc().interactionManager.updateBlockBreakingProgress(hit.getBlockPos(), hit.getSide());
        }
    }
}
