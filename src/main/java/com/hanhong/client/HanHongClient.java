package com.hanhong.client;

import com.hanhong.client.config.ConfigManager;
import com.hanhong.client.module.ModuleManager;
import com.hanhong.client.ui.ClickGuiScreen;
import com.hanhong.client.ui.HudRenderer;
import com.hanhong.client.ui.WorldRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HanHongClient implements ClientModInitializer {

    public static final String MOD_ID = "hanhongclient";
    public static final String NAME = "HanHongClient";
    public static final String VERSION = "1.1.1";
    public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

    private static ModuleManager modules;

    public static MinecraftClient mc() {
        return MinecraftClient.getInstance();
    }

    public static ModuleManager modules() {
        return modules;
    }

    /**
     * Opens the click GUI. {@code parent} is the screen to return to on close
     * (the mod menu passes itself; a bare open falls back to the world/title screen).
     */
    public static void openGui(Screen parent) {
        mc().setScreen(new ClickGuiScreen(parent));
    }

    @Override
    public void onInitializeClient() {
        long start = System.currentTimeMillis();

        modules = new ModuleManager();
        ConfigManager.load();

        ClientTickEvents.END_CLIENT_TICK.register(client -> modules.tickAll());

        HudRenderer hudRenderer = new HudRenderer();
        WorldRenderer worldRenderer = new WorldRenderer();
        HudElementRegistry.addLast(Identifier.of(MOD_ID, "hud"), hudRenderer::render);
        WorldRenderEvents.AFTER_ENTITIES.register(worldRenderer::render);
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ConfigManager.save());

        LOGGER.info("[{}] loaded {} modules in {}ms", NAME, modules.all().size(), System.currentTimeMillis() - start);
    }
}
