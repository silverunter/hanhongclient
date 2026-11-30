package com.hanhong.client.modules.movement;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.setting.ModeSetting;
import com.hanhong.client.setting.NumberSetting;
import com.hanhong.client.utils.AttributeUtils;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.util.Identifier;

/**
 * Two flavours:
 * <ul>
 *     <li><b>Vanilla</b> - movement speed attribute, for servers that trust attributes.</li>
 *     <li><b>Strafe</b> - blatant per-tick horizontal velocity rewrite in the input direction
 *     (the classic open-source speed hack); only usable where movement is not predicted.</li>
 * </ul>
 */
public class Speed extends Module {

    private static final Identifier ID = Identifier.of("hanhongclient", "speed");

    private final ModeSetting mode = add(new ModeSetting("Mode", "Strafe", "Strafe", "Vanilla"));
    private final NumberSetting speed = add(new NumberSetting("Speed", 0.42, 0.10, 1.20, 0.01));
    private final NumberSetting multiplier = add(new NumberSetting("Multiplier", 1.4, 1.0, 3.0, 0.05, "x"));

    public Speed() {
        super("Speed", "移动加速（Strafe / 属性倍率）", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (mc().player == null || mc().world == null) {
            return;
        }
        if (mode.is("Vanilla")) {
            AttributeUtils.set(mc().player, EntityAttributes.MOVEMENT_SPEED, ID,
                    multiplier.getValue() - 1.0D, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            return;
        }

        if (!mc().player.isOnGround() || mc().player.isSneaking() || mc().player.isUsingItem()) {
            return;
        }
        var input = mc().player.input;
        if (input == null) {
            return;
        }
        float forward = input.getMovementInput().y;
        float sideways = input.getMovementInput().x;
        if (forward == 0.0F && sideways == 0.0F) {
            return;
        }

        double len = Math.sqrt(forward * forward + sideways * sideways);
        double normForward = forward / len;
        double normSide = sideways / len;
        float yaw = mc().player.getYaw();
        double sin = Math.sin(Math.toRadians(yaw));
        double cos = Math.cos(Math.toRadians(yaw));

        double velocityX = normForward * -sin + normSide * cos;
        double velocityZ = normForward * cos + normSide * sin;
        double value = speed.getValue();

        mc().player.setVelocity(velocityX * value, mc().player.getVelocity().y, velocityZ * value);
        mc().player.fallDistance = 0.0F;
    }

    @Override
    public void onDisable() {
        if (mc().player != null) {
            AttributeUtils.clear(mc().player, EntityAttributes.MOVEMENT_SPEED, ID);
        }
    }
}
