package com.hanhong.client.modules.render;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.module.WorldRenderable;
import com.hanhong.client.setting.BooleanSetting;
import com.hanhong.client.setting.ColorSetting;
import com.hanhong.client.setting.NumberSetting;
import com.hanhong.client.utils.WorldDraw;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class Tracers extends Module implements WorldRenderable {

    private final BooleanSetting players = add(new BooleanSetting("Players", true));
    private final BooleanSetting mobs = add(new BooleanSetting("Mobs", false));
    private final ColorSetting color = add(new ColorSetting("Color", 0xFFFF2E5E));
    private final NumberSetting range = add(new NumberSetting("Range", 64.0, 8.0, 256.0, 8.0, "m"));

    public Tracers() {
        super("Tracers", "从视线起点拉线指向实体", Category.RENDER);
    }

    @Override
    public void onWorldRender(WorldRenderContext context) {
        if (mc().player == null || mc().world == null) {
            return;
        }
        var camera = mc().gameRenderer.getCamera();
        if (camera == null) {
            return;
        }
        Vec3d start = camera.getCameraPos();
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
            } else if (!mobs.get()) {
                continue;
            }
            if (mc().player.distanceTo(living) > range.getValue()) {
                continue;
            }
            Vec3d end = living.getLerpedPos(tickDelta).add(0, living.getHeight() / 2.0D, 0);
            WorldDraw.line(start, end, argb);
        }
    }
}
