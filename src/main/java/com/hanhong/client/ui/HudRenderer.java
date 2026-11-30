package com.hanhong.client.ui;

import com.hanhong.client.HanHongClient;
import com.hanhong.client.module.HudRenderable;
import com.hanhong.client.module.Module;
import com.hanhong.client.modules.render.Hud;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HudRenderer {

    public void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient mc = HanHongClient.mc();
        if (mc.player == null || mc.options.hudHidden) {
            return;
        }
        Hud hud = HanHongClient.modules().get(Hud.class);
        if (hud == null || !hud.isEnabled()) {
            return;
        }

        List<Module> active = new ArrayList<>();
        for (Module module : HanHongClient.modules().all()) {
            if (module.isEnabled() && module.isVisible() && !(module instanceof HudRenderable)) {
                active.add(module);
            }
        }
        for (Module module : HanHongClient.modules().all()) {
            if (module instanceof HudRenderable && module.isEnabled() && module != hud) {
                active.add(module);
            }
        }
        active.sort(Comparator.comparingInt((Module m) -> Render2D.textWidth(m.getName())).reversed());

        if (hud.watermark()) {
            renderWatermark(context);
        }
        if (hud.arrayList()) {
            renderArrayList(context, active);
        }
        if (hud.info()) {
            renderInfo(context);
        }
    }

    private void renderWatermark(DrawContext context) {
        Render2D.roundRect(context, 6, 6, 3, 16, 1.5F, Theme.ACCENT);
        Render2D.glow(context, 6, 6, 3, 16, 1.5F, Theme.ACCENT, 4, 0.6F);
        Render2D.scaledText(context, "HANHONG", 14, 8, 1.25F, Theme.TEXT, true);
        int width = (int) (Render2D.textWidth("HANHONG") * 1.25F);
        Render2D.text(context, "CLIENT", 17 + width, 12, Theme.ACCENT, false);
    }

    private void renderArrayList(DrawContext context, List<Module> modules) {
        float y = 8.0F;
        for (Module module : modules) {
            String name = module.getName();
            int textWidth = Render2D.textWidth(name);
            float boxWidth = textWidth + 14;
            float x = context.getScaledWindowWidth() - boxWidth - 4;

            Render2D.roundRect(context, x, y, boxWidth, 15, 4.0F, Theme.withAlpha(0xFF101014, 150));
            Render2D.roundRect(context, x + boxWidth - 2, y + 2, 2, 11, 1.0F, Theme.ACCENT);
            Render2D.text(context, name, x + 6, y + 4, Theme.TEXT, true);
            y += 16.5F;
        }
    }

    private void renderInfo(DrawContext context) {
        MinecraftClient mc = HanHongClient.mc();
        if (mc.player == null) {
            return;
        }
        StringBuilder builder = new StringBuilder();
        builder.append(mc.getCurrentFps()).append(" fps");
        if (mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) {
                builder.append("  ").append(entry.getLatency()).append(" ms");
            }
        }
        builder.append("  ")
                .append(Math.round(mc.player.getX())).append(", ")
                .append(Math.round(mc.player.getY())).append(", ")
                .append(Math.round(mc.player.getZ()));

        String text = builder.toString();
        int width = Render2D.textWidth(text);
        Render2D.roundRect(context, 4, context.getScaledWindowHeight() - 18, width + 12, 14, 4.0F,
                Theme.withAlpha(0xFF101014, 150));
        Render2D.text(context, text, 10, context.getScaledWindowHeight() - 14, Theme.TEXT_DIM, true);
    }
}
