package com.hanhong.client.module;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

/** Modules that draw the 2D overlay (watermark, array list...). */
public interface HudRenderable {

    void onHudRender(DrawContext context, RenderTickCounter tickCounter);
}
