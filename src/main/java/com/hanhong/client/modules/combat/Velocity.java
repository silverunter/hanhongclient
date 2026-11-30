package com.hanhong.client.modules.combat;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.setting.ModeSetting;
import com.hanhong.client.setting.NumberSetting;
import net.minecraft.util.math.Vec3d;

/**
 * Vanilla mode scales the knockback the client just received, which is what most
 * open-source clients ship. Jump mode performs the classic jump reset instead, which
 * usually survives servers that compare velocity against their own simulation.
 */
public class Velocity extends Module {

    private final ModeSetting mode = add(new ModeSetting("Mode", "Vanilla", "Vanilla", "Jump"));
    private final NumberSetting horizontal = add(new NumberSetting("Horizontal", 0.0, 0.0, 100.0, 5.0, "%"));
    private final NumberSetting vertical = add(new NumberSetting("Vertical", 0.0, 0.0, 100.0, 5.0, "%"));

    public Velocity() {
        super("Velocity", "修改击退力度（0% = 完全无击退）", Category.COMBAT);
    }

    /** Called by the packet mixin right after vanilla applies knockback. */
    public void applyToPlayer() {
        if (mc().player == null) {
            return;
        }

        Vec3d velocity = mc().player.getVelocity();

        if (mode.is("Jump")) {
            if (mc().player.isOnGround() && !mc().player.isSneaking()
                    && !mc().player.getAbilities().flying && !mc().player.isTouchingWater()) {
                mc().player.setVelocity(velocity.x, 0.42D, velocity.z);
            }
            return;
        }

        double h = horizontal.getValue() / 100.0D;
        double v = vertical.getValue() / 100.0D;
        mc().player.setVelocity(velocity.x * h, velocity.y * v, velocity.z * h);
    }
}
