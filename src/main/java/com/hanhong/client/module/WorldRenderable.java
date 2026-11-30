package com.hanhong.client.module;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;

/** Modules that draw into the 3D world (ESP, tracers...). */
public interface WorldRenderable {

    void onWorldRender(WorldRenderContext context);
}
