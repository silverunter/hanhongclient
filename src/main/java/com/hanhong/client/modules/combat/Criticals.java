package com.hanhong.client.modules.combat;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.setting.ModeSetting;
import com.hanhong.client.utils.PlayerUtils;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;

public class Criticals extends Module {

    private final ModeSetting mode = add(new ModeSetting("Mode", "Jump", "Jump", "MiniJump"));

    public Criticals() {
        super("Criticals", "攻击前起跳，让每一刀都变成暴击", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (!PlayerUtils.canAct() || mc().currentScreen != null) {
            return;
        }
        if (!mc().options.attackKey.isPressed()) {
            return;
        }
        if (!(mc().crosshairTarget instanceof EntityHitResult hit) || !(hit.getEntity() instanceof LivingEntity)) {
            return;
        }
        if (!mc().player.isOnGround() || mc().player.isTouchingWater() || mc().player.isClimbing()) {
            return;
        }
        if (mode.is("MiniJump")) {
            // A tiny hop keeps the player close to the target while leaving the ground.
            mc().player.setVelocity(mc().player.getVelocity().x, 0.11D, mc().player.getVelocity().z);
            mc().player.setOnGround(false);
        } else {
            mc().player.jump();
        }
    }
}
