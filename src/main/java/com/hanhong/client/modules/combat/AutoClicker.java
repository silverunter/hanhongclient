package com.hanhong.client.modules.combat;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.setting.BooleanSetting;
import com.hanhong.client.setting.NumberSetting;
import com.hanhong.client.utils.PlayerUtils;
import com.hanhong.client.utils.Timer;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.EntityHitResult;

public class AutoClicker extends Module {

    private final NumberSetting cps = add(new NumberSetting("CPS", 14.0, 1.0, 20.0, 1.0));
    private final BooleanSetting onlyEntities = add(new BooleanSetting("OnlyEntities", true));
    private final BooleanSetting onlyWeapon = add(new BooleanSetting("OnlyWeapon", false));

    private final Timer timer = new Timer();

    public AutoClicker() {
        super("AutoClicker", "按住左键自动连点 / 自动攻击准星目标", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (!PlayerUtils.canAct() || mc().currentScreen != null) {
            return;
        }
        if (!mc().options.attackKey.isPressed()) {
            return;
        }
        if (onlyWeapon.get() && !mc().player.getMainHandStack().isIn(net.minecraft.registry.tag.ItemTags.SWORDS)
                && !mc().player.getMainHandStack().isIn(net.minecraft.registry.tag.ItemTags.AXES)) {
            return;
        }
        Entity target = null;
        if (mc().crosshairTarget instanceof EntityHitResult hitResult) {
            target = hitResult.getEntity();
        }
        if (onlyEntities.get() && target == null) {
            return;
        }
        double delay = 1000.0D / Math.max(1.0D, cps.getValue());
        if (!timer.hasPassed(delay)) {
            return;
        }
        timer.reset();
        if (target != null) {
            PlayerUtils.attack(target);
        } else if (mc().crosshairTarget != null) {
            mc().interactionManager.attackBlock(mc().player.getBlockPos(), net.minecraft.util.math.Direction.UP);
        }
    }
}
