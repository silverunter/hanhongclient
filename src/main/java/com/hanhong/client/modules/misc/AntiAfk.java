package com.hanhong.client.modules.misc;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.setting.BooleanSetting;
import com.hanhong.client.setting.NumberSetting;
import com.hanhong.client.utils.PlayerUtils;
import com.hanhong.client.utils.Timer;
import net.minecraft.util.math.MathHelper;

import java.util.Random;

/**
 * Random small movements so the server does not flag the player as idle.
 * Movement keys are pressed with a real {@link #holdTicks} counter and released
 * again, unlike the older implementation which left "forward" stuck down forever.
 */
public class AntiAfk extends Module {

    private final NumberSetting interval = add(new NumberSetting("Interval", 40, 10, 200, 5, "t"));
    private final BooleanSetting jump = add(new BooleanSetting("Jump", true));
    private final BooleanSetting walk = add(new BooleanSetting("Walk", true));

    private final Timer timer = new Timer();
    private final Random random = new Random();

    private int holdTicks;

    public AntiAfk() {
        super("AntiAfk", "随机小幅动作，防止被判定挂机", Category.MISC);
    }

    @Override
    public void onEnable() {
        holdTicks = 0;
        timer.reset();
    }

    @Override
    public void onDisable() {
        releaseKeys();
        holdTicks = 0;
    }

    @Override
    public void onTick() {
        if (!PlayerUtils.canAct() || mc().currentScreen != null) {
            return;
        }

        if (holdTicks > 0) {
            holdTicks--;
            if (holdTicks == 0) {
                releaseKeys();
            }
            return;
        }

        if (!timer.hasPassed(interval.getValue() * 50.0D)) {
            return;
        }
        timer.reset();

        // Small look change keeps the rotation check happy.
        float delta = (random.nextFloat() - 0.5F) * 60.0F;
        mc().player.setYaw(mc().player.getYaw() + delta);
        mc().player.setPitch(MathHelper.clamp(mc().player.getPitch() + (random.nextFloat() - 0.5F) * 20.0F, -80.0F, 80.0F));

        if (jump.get() && mc().player.isOnGround()) {
            mc().player.jump();
            return;
        }

        if (walk.get()) {
            boolean forward = random.nextBoolean();
            mc().options.forwardKey.setPressed(forward);
            mc().options.backKey.setPressed(!forward);
            holdTicks = 4 + random.nextInt(8);
        }
    }

    private void releaseKeys() {
        if (mc().options == null) {
            return;
        }
        mc().options.forwardKey.setPressed(false);
        mc().options.backKey.setPressed(false);
        mc().options.leftKey.setPressed(false);
        mc().options.rightKey.setPressed(false);
    }
}
