package com.hanhong.client.ui;

import net.minecraft.client.gui.DrawContext;

/** Vector icons drawn with the 2D primitives so the client ships without extra textures. */
public enum Icons {

    CROSSHAIR,
    RUN,
    CUBE,
    USER,
    GEAR,
    SEARCH,
    CLOSE,
    CHECK,
    CHEVRON;

    public void draw(DrawContext context, float centerX, float centerY, float size, int color) {
        float half = size / 2.0F;
        switch (this) {
            case CROSSHAIR -> {
                circleOutline(context, centerX, centerY, half * 0.62F, 1.4F, color, 16);
                Render2D.line(context, centerX, centerY - half, centerX, centerY - half * 0.72F, 1.4F, color);
                Render2D.line(context, centerX, centerY + half * 0.72F, centerX, centerY + half, 1.4F, color);
                Render2D.line(context, centerX - half, centerY, centerX - half * 0.72F, centerY, 1.4F, color);
                Render2D.line(context, centerX + half * 0.72F, centerY, centerX + half, centerY, 1.4F, color);
            }
            case RUN -> {
                float w = half * 0.62F;
                Render2D.line(context, centerX - w, centerY - half * 0.55F, centerX, centerY, 1.6F, color);
                Render2D.line(context, centerX, centerY, centerX - w, centerY + half * 0.55F, 1.6F, color);
                Render2D.line(context, centerX - w * 0.05F, centerY - half * 0.55F, centerX + w * 0.95F, centerY, 1.6F, color);
                Render2D.line(context, centerX + w * 0.95F, centerY, centerX - w * 0.05F, centerY + half * 0.55F, 1.6F, color);
            }
            case CUBE -> {
                float w = half * 0.72F;
                float h = half * 0.44F;
                float[] xs = {centerX, centerX + w, centerX + w, centerX, centerX - w, centerX - w};
                float[] ys = {centerY - h * 2.0F, centerY - h, centerY + h, centerY + h * 2.0F, centerY + h, centerY - h};
                for (int i = 0; i < 6; i++) {
                    int next = (i + 1) % 6;
                    Render2D.line(context, xs[i], ys[i], xs[next], ys[next], 1.3F, color);
                }
                Render2D.line(context, centerX, centerY, centerX, centerY + h * 2.0F, 1.2F, Theme.alpha(color, 0.65F));
                Render2D.line(context, centerX, centerY, centerX + w, centerY - h, 1.2F, Theme.alpha(color, 0.65F));
                Render2D.line(context, centerX, centerY, centerX - w, centerY - h, 1.2F, Theme.alpha(color, 0.65F));
            }
            case USER -> {
                circleOutline(context, centerX, centerY - half * 0.42F, half * 0.32F, 1.5F, color, 12);
                float y = centerY + half * 0.62F;
                Render2D.line(context, centerX - half * 0.62F, y, centerX - half * 0.5F, centerY + half * 0.18F, 1.5F, color);
                Render2D.line(context, centerX - half * 0.5F, centerY + half * 0.18F, centerX + half * 0.5F, centerY + half * 0.18F, 1.5F, color);
                Render2D.line(context, centerX + half * 0.5F, centerY + half * 0.18F, centerX + half * 0.62F, y, 1.5F, color);
            }
            case GEAR -> {
                circleOutline(context, centerX, centerY, half * 0.34F, 1.4F, color, 14);
                for (int i = 0; i < 6; i++) {
                    double angle = Math.PI * 2.0D * i / 6.0D;
                    float x1 = (float) (centerX + Math.cos(angle) * half * 0.52F);
                    float y1 = (float) (centerY + Math.sin(angle) * half * 0.52F);
                    float x2 = (float) (centerX + Math.cos(angle) * half * 0.82F);
                    float y2 = (float) (centerY + Math.sin(angle) * half * 0.82F);
                    Render2D.line(context, x1, y1, x2, y2, 1.8F, color);
                }
            }
            case SEARCH -> {
                circleOutline(context, centerX - half * 0.15F, centerY - half * 0.15F, half * 0.5F, 1.4F, color, 14);
                Render2D.line(context, centerX + half * 0.24F, centerY + half * 0.24F, centerX + half * 0.72F,
                        centerY + half * 0.72F, 1.6F, color);
            }
            case CLOSE -> {
                float d = half * 0.5F;
                Render2D.line(context, centerX - d, centerY - d, centerX + d, centerY + d, 1.6F, color);
                Render2D.line(context, centerX + d, centerY - d, centerX - d, centerY + d, 1.6F, color);
            }
            case CHECK -> {
                Render2D.line(context, centerX - half * 0.55F, centerY, centerX - half * 0.1F, centerY + half * 0.45F, 1.8F, color);
                Render2D.line(context, centerX - half * 0.1F, centerY + half * 0.45F, centerX + half * 0.6F, centerY - half * 0.45F, 1.8F, color);
            }
            case CHEVRON -> {
                Render2D.line(context, centerX - half * 0.2F, centerY - half * 0.42F, centerX + half * 0.28F, centerY, 1.6F, color);
                Render2D.line(context, centerX + half * 0.28F, centerY, centerX - half * 0.2F, centerY + half * 0.42F, 1.6F, color);
            }
        }
    }

    private static void circleOutline(DrawContext context, float centerX, float centerY, float radius, float thickness,
                                      int color, int segments) {
        float prevX = centerX + radius;
        float prevY = centerY;
        for (int i = 1; i <= segments; i++) {
            double angle = Math.PI * 2.0D * i / segments;
            float x = (float) (centerX + Math.cos(angle) * radius);
            float y = (float) (centerY + Math.sin(angle) * radius);
            Render2D.line(context, prevX, prevY, x, y, thickness, color);
            prevX = x;
            prevY = y;
        }
    }
}
