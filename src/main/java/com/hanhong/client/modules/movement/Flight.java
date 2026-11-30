package com.hanhong.client.modules.movement;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.setting.ModeSetting;
import com.hanhong.client.setting.NumberSetting;
import net.minecraft.entity.player.PlayerAbilities;

/**
 * Abilities mode uses the vanilla flight flag (creative-style).
 * Velocity mode overrides the player's velocity every tick, which is what most
 * open-source clients fall back to on servers that reject the flight flag.
 */
public class Flight extends Module {

    private final ModeSetting mode = add(new ModeSetting("Mode", "Velocity", "Velocity", "Abilities"));
    private final NumberSetting speed = add(new NumberSetting("Speed", 1.2, 0.1, 5.0, 0.1, "x"));
    private final NumberSetting vertical = add(new NumberSetting("Vertical", 0.42, 0.0, 1.5, 0.02));

    public Flight() {
        super("Flight", "飞行", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (mc().player == null || mc().world == null) {
            return;
        }

        if (mode.is("Abilities")) {
            PlayerAbilities abilities = mc().player.getAbilities();
            abilities.allowFlying = true;
            abilities.flying = true;
            abilities.setFlySpeed(0.05F * speed.getFloat());
            mc().player.fallDistance = 0.0F;
            return;
        }

        var input = mc().player.input;
        float forward = input == null ? 0.0F : input.getMovementInput().y;
        float sideways = input == null ? 0.0F : input.getMovementInput().x;

        double velocityX = 0.0D;
        double velocityZ = 0.0D;
        if (forward != 0.0F || sideways != 0.0F) {
            double len = Math.sqrt(forward * forward + sideways * sideways);
            double normForward = forward / len;
            double normSide = sideways / len;
            float yaw = mc().player.getYaw();
            double sin = Math.sin(Math.toRadians(yaw));
            double cos = Math.cos(Math.toRadians(yaw));
            double horizontal = 0.42D * speed.getValue();
            velocityX = (normForward * -sin + normSide * cos) * horizontal;
            velocityZ = (normForward * cos + normSide * sin) * horizontal;
        }

        double velocityY = 0.0D;
        boolean jump = input != null && input.playerInput.jump();
        boolean sneak = input != null && input.playerInput.sneak();
        if (jump) {
            velocityY = vertical.getValue();
        } else if (sneak) {
            velocityY = -vertical.getValue();
        }

        mc().player.setVelocity(velocityX, velocityY, velocityZ);
        mc().player.fallDistance = 0.0F;
        mc().player.setOnGround(false);
    }

    @Override
    public void onDisable() {
        if (mc().player == null) {
            return;
        }
        PlayerAbilities abilities = mc().player.getAbilities();
        abilities.flying = false;
        abilities.allowFlying = mc().player.isCreative();
        abilities.setFlySpeed(0.05F);
    }
}
