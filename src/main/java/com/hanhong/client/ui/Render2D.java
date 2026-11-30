package com.hanhong.client.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix3x2fStack;

/**
 * 2D helper built exclusively on top of vanilla {@link DrawContext#fill} / {@link DrawContext#fillGradient}.
 *
 * <p>1.21.9+ renders GUIs from a deferred state queue. Hand-rolled
 * {@code SimpleGuiElementRenderState} implementations silently vanish there, so every
 * shape here is emitted as vanilla coloured quads instead: solid rects map to one quad,
 * rounded corners are approximated with 1px horizontal bands. That keeps text, shapes and
 * vanilla widgets on the exact same (working) path, and {@code enableScissor} clips our
 * geometry for free because the scissor stack lives inside {@code DrawContext}.
 */
public final class Render2D {

    private Render2D() {
    }

    private static MinecraftClient mc() {
        return MinecraftClient.getInstance();
    }

    // ------------------------------------------------------------- scissor

    public static void enableScissor(DrawContext context, int x1, int y1, int x2, int y2) {
        context.enableScissor(x1, y1, x2, y2);
    }

    public static void disableScissor(DrawContext context) {
        context.disableScissor();
    }

    // --------------------------------------------------------- primitives

    private static void quad(DrawContext context, float x1, float y1, float x2, float y2, int color) {
        int a = Math.round(x1);
        int b = Math.round(y1);
        int c = Math.round(x2);
        int d = Math.round(y2);
        if (c <= a || d <= b || (color >>> 24) == 0) {
            return;
        }
        context.fill(a, b, c, d, color);
    }

    private static void quadGradient(DrawContext context, float x1, float y1, float x2, float y2, int top, int bottom) {
        int a = Math.round(x1);
        int b = Math.round(y1);
        int c = Math.round(x2);
        int d = Math.round(y2);
        if (c <= a || d <= b) {
            return;
        }
        context.fillGradient(a, b, c, d, top, bottom);
    }

    /** Colour of a vertical gradient at a given y. */
    private static int gradientAt(int top, int bottom, float y0, float height, float at) {
        if (height <= 0.0F) {
            return top;
        }
        float t = (at - y0) / height;
        return Theme.lerp(top, bottom, Math.max(0.0F, Math.min(1.0F, t)));
    }

    /** Horizontal inset of a rounded corner at vertical distance {@code d} from the arc centre. */
    private static float cornerInset(float radius, float d) {
        if (d >= radius) {
            return radius;
        }
        return radius - (float) Math.sqrt(Math.max(0.0F, radius * radius - d * d));
    }

    // ------------------------------------------------------------ shapes

    public static void rect(DrawContext context, float x, float y, float w, float h, int color) {
        if (w <= 0.0F || h <= 0.0F) {
            return;
        }
        quad(context, x, y, x + w, y + h, color);
    }

    public static void gradientRect(DrawContext context, float x, float y, float w, float h, int top, int bottom) {
        if (w <= 0.0F || h <= 0.0F) {
            return;
        }
        quadGradient(context, x, y, x + w, y + h, top, bottom);
    }

    public static void roundRect(DrawContext context, float x, float y, float w, float h, float radius, int color) {
        roundRectGradient(context, x, y, w, h, radius, color, color);
    }

    /**
     * Rounded rectangle filled with 1px horizontal bands: the middle is a single quad, the corner
     * regions are sliced so the silhouette follows the arc.
     */
    public static void roundRectGradient(DrawContext context, float x, float y, float w, float h, float radius,
                                         int top, int bottom) {
        if (w <= 0.0F || h <= 0.0F) {
            return;
        }
        float r = Math.max(0.0F, Math.min(radius, Math.min(w, h) / 2.0F));
        if (r < 1.0F) {
            gradientRect(context, x, y, w, h, top, bottom);
            return;
        }

        int bands = Math.max(2, (int) Math.ceil(r));
        // top caps
        for (int i = 0; i < bands; i++) {
            float yy0 = y + r * i / bands;
            float yy1 = y + r * (i + 1) / bands;
            float inset = cornerInset(r, Math.abs((yy0 + yy1) * 0.5F - (y + r)));
            int color = gradientAt(top, bottom, y, h, (yy0 + yy1) * 0.5F);
            quad(context, x + inset, yy0, x + w - inset, yy1, color);
        }
        // body
        if (h - r * 2.0F > 0.5F) {
            quadGradient(context, x, y + r, x + w, y + h - r, top, bottom);
        }
        // bottom caps
        for (int i = 0; i < bands; i++) {
            float yy0 = y + h - r + r * i / bands;
            float yy1 = y + h - r + r * (i + 1) / bands;
            float inset = cornerInset(r, Math.abs((yy0 + yy1) * 0.5F - (y + h - r)));
            int color = gradientAt(top, bottom, y, h, (yy0 + yy1) * 0.5F);
            quad(context, x + inset, yy0, x + w - inset, yy1, color);
        }
    }

    public static void strokeRoundRect(DrawContext context, float x, float y, float w, float h, float radius,
                                       float thickness, int color) {
        if (w <= 0.0F || h <= 0.0F || thickness <= 0.0F) {
            return;
        }
        float r = Math.max(0.0F, Math.min(radius, Math.min(w, h) / 2.0F));
        float t = Math.min(thickness, Math.min(w, h) / 2.0F);
        if (r < 1.0F) {
            strokeRect(context, x, y, w, h, t, color);
            return;
        }
        float inner = r - t;
        // straight edges
        quad(context, x + r, y, x + w - r, y + t, color);
        quad(context, x + r, y + h - t, x + w - r, y + h, color);
        quad(context, x, y + r, x + t, y + h - r, color);
        quad(context, x + w - t, y + r, x + w, y + h - r, color);

        float[][] corners = {
                {x + r, y + r, 180.0F},
                {x + w - r, y + r, 270.0F},
                {x + w - r, y + h - r, 0.0F},
                {x + r, y + h - r, 90.0F}
        };
        int segments = Math.max(3, (int) Math.ceil(r));
        for (float[] corner : corners) {
            float prevX = 0.0F;
            float prevY = 0.0F;
            for (int i = 0; i <= segments; i++) {
                double angle = Math.toRadians(corner[2] + 90.0D * i / segments);
                float px = (float) (corner[0] + Math.cos(angle) * (inner + t * 0.5F));
                float py = (float) (corner[1] + Math.sin(angle) * (inner + t * 0.5F));
                if (i > 0) {
                    line(context, prevX, prevY, px, py, t, color);
                }
                prevX = px;
                prevY = py;
            }
        }
    }

    private static void strokeRect(DrawContext context, float x, float y, float w, float h, float t, int color) {
        quad(context, x, y, x + w, y + t, color);
        quad(context, x, y + h - t, x + w, y + h, color);
        quad(context, x, y + t, x + t, y + h - t, color);
        quad(context, x + w - t, y + t, x + w, y + h - t, color);
    }

    public static void line(DrawContext context, float x1, float y1, float x2, float y2, float thickness, int color) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        if (length < 0.0001F) {
            return;
        }
        float nx = -dy / length * thickness / 2.0F;
        float ny = dx / length * thickness / 2.0F;
        polygonQuad(context,
                x1 + nx, y1 + ny,
                x1 - nx, y1 - ny,
                x2 - nx, y2 - ny,
                x2 + nx, y2 + ny, color);
    }

    /** A rotated quad cannot be expressed with {@code fill}, so it is sliced into 1px vertical strips. */
    private static void polygonQuad(DrawContext context, float ax, float ay, float bx, float by,
                                    float cx, float cy, float dx, float dy, int color) {
        float minX = Math.min(Math.min(ax, bx), Math.min(cx, dx));
        float maxX = Math.max(Math.max(ax, bx), Math.max(cx, dx));
        int steps = Math.max(1, (int) Math.ceil(maxX - minX));
        float step = (maxX - minX) / steps;
        for (int i = 0; i < steps; i++) {
            float x0 = minX + step * i;
            float x1 = x0 + step;
            float mid = (x0 + x1) * 0.5F;
            float top = Float.MAX_VALUE;
            float bottom = -Float.MAX_VALUE;
            int edges = 4;
            float[] xs = {ax, bx, cx, dx};
            float[] ys = {ay, by, cy, dy};
            for (int e = 0; e < edges; e++) {
                float ex1 = xs[e];
                float ey1 = ys[e];
                float ex2 = xs[(e + 1) % edges];
                float ey2 = ys[(e + 1) % edges];
                if ((ex1 <= mid && ex2 >= mid) || (ex2 <= mid && ex1 >= mid)) {
                    if (Math.abs(ex2 - ex1) < 0.0001F) {
                        top = Math.min(top, Math.min(ey1, ey2));
                        bottom = Math.max(bottom, Math.max(ey1, ey2));
                    } else {
                        float k = (mid - ex1) / (ex2 - ex1);
                        float y = ey1 + (ey2 - ey1) * k;
                        top = Math.min(top, y);
                        bottom = Math.max(bottom, y);
                    }
                }
            }
            if (bottom > top) {
                quad(context, x0, top, x1, bottom, color);
            }
        }
    }

    public static void circle(DrawContext context, float centerX, float centerY, float radius, int color) {
        if (radius <= 0.0F) {
            return;
        }
        int bands = Math.max(2, (int) Math.ceil(radius * 2.0F));
        for (int i = 0; i < bands; i++) {
            float yy0 = centerY - radius + 2.0F * radius * i / bands;
            float yy1 = centerY - radius + 2.0F * radius * (i + 1) / bands;
            float d = Math.abs((yy0 + yy1) * 0.5F - centerY);
            float half = (float) Math.sqrt(Math.max(0.0F, radius * radius - d * d));
            if (half > 0.0F) {
                quad(context, centerX - half, yy0, centerX + half, yy1, color);
            }
        }
    }

    /**
     * Soft neon halo: a few progressively larger, fainter rounded rectangles sitting behind the body.
     */
    public static void glow(DrawContext context, float x, float y, float w, float h, float radius, int color,
                            int spread, float strength) {
        if (spread <= 0 || strength <= 0.0F) {
            return;
        }
        int layers = Math.min(3, spread);
        for (int i = layers; i >= 1; i--) {
            float grow = spread * (float) i / layers;
            int alpha = (int) (52.0F * strength * (1.0F - (float) (i - 1) / (layers + 1)));
            if (alpha <= 2) {
                continue;
            }
            roundRect(context, x - grow, y - grow, w + grow * 2.0F, h + grow * 2.0F, radius + grow,
                    Theme.withAlpha(color, alpha));
        }
    }

    // -------------------------------------------------------------- text

    public static int textWidth(String text) {
        return mc().textRenderer.getWidth(text);
    }

    public static int textHeight() {
        return mc().textRenderer.fontHeight;
    }

    public static void text(DrawContext context, String text, float x, float y, int color, boolean shadow) {
        context.drawText(mc().textRenderer, text, (int) x, (int) y, color, shadow);
    }

    public static void text(DrawContext context, net.minecraft.text.Text text, float x, float y, int color,
                            boolean shadow) {
        context.drawText(mc().textRenderer, text, (int) x, (int) y, color, shadow);
    }

    public static void scaledText(DrawContext context, String text, float x, float y, float scale, int color,
                                  boolean shadow) {
        Matrix3x2fStack matrices = context.getMatrices();
        matrices.pushMatrix();
        matrices.translate(x, y);
        matrices.scale(scale, scale);
        context.drawText(mc().textRenderer, text, 0, 0, color, shadow);
        matrices.popMatrix();
    }

    public static void textRight(DrawContext context, String text, float right, float y, int color, boolean shadow) {
        text(context, text, right - textWidth(text), y, color, shadow);
    }

    public static void textCentered(DrawContext context, String text, float centerX, float y, int color,
                                    boolean shadow) {
        text(context, text, centerX - textWidth(text) / 2.0F, y, color, shadow);
    }
}
