package com.hanhong.client.modules.render;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.module.WorldRenderable;
import com.hanhong.client.setting.BooleanSetting;
import com.hanhong.client.setting.ColorSetting;
import com.hanhong.client.setting.NumberSetting;
import com.hanhong.client.utils.PlayerUtils;
import com.hanhong.client.utils.WorldDraw;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;

public class ESP extends Module implements WorldRenderable {

    private final BooleanSetting players = add(new BooleanSetting("Players", true));
    private final BooleanSetting mobs = add(new BooleanSetting("Mobs", true));
    private final BooleanSetting corners = add(new BooleanSetting("Corners", true));
    private final BooleanSetting fullBox = add(new BooleanSetting("FullBox", false));
    private final ColorSetting color = add(new ColorSetting("Color", 0xFFFF2E5E));
    private final NumberSetting range = add(new NumberSetting("Range", 64.0, 8.0, 256.0, 8.0, "m"));

    public ESP() {
        super("ESP", "实体透视描边", Category.RENDER);
    }

    @Override
    public void onWorldRender(WorldRenderContext context) {
        if (mc().player == null || mc().world == null) {
            return;
        }
        double max = range.getValue();
        int argb = 0xFF000000 | color.getRgb();
        float tickDelta = mc().getRenderTickCounter().getTickProgress(true);

        for (Entity entity : mc().world.getEntities()) {
            if (!(entity instanceof LivingEntity living) || entity == mc().player || !living.isAlive()) {
                continue;
            }
            if (living instanceof PlayerEntity) {
                if (!players.get()) {
                    continue;
                }
            } else if (!(living instanceof MobEntity) || !mobs.get()) {
                continue;
            }
            if (mc().player.distanceTo(living) > max) {
                continue;
            }
            Box box = PlayerUtils.lerpedBox(living, tickDelta);
            if (fullBox.get()) {
                WorldDraw.box(box, argb);
            }
            if (corners.get()) {
                double length = Math.min(0.25D, Math.min(box.getLengthX(), box.getLengthZ()) * 0.35D);
                WorldDraw.cornerBox(box, length, argb);
            }
        }
    }
}
