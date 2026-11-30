package com.hanhong.client.ui;

import com.hanhong.client.HanHongClient;
import com.hanhong.client.module.Module;
import com.hanhong.client.module.WorldRenderable;
import com.hanhong.client.utils.WorldDraw;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.MinecraftClient;

public class WorldRenderer {

    public void render(WorldRenderContext context) {
        MinecraftClient mc = HanHongClient.mc();
        if (mc.player == null || mc.world == null) {
            return;
        }
        WorldDraw.begin(context.consumers());
        try {
            for (Module module : HanHongClient.modules().all()) {
                if (!(module instanceof WorldRenderable renderable) || !module.isEnabled()) {
                    continue;
                }
                try {
                    renderable.onWorldRender(context);
                } catch (Exception e) {
                    HanHongClient.LOGGER.error("[HanHong] world render of {} failed", module.getName(), e);
                }
            }
        } finally {
            WorldDraw.end();
        }
    }
}
