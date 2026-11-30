package com.hanhong.client.ui;

public final class Theme {

    /** Neon accent used across the whole interface. */
    public static final int ACCENT = 0xFFFF2E5E;
    public static final int ACCENT_SOFT = 0xFFFF6B8A;
    public static final int ACCENT_DARK = 0xFF8C1230;

    public static final int BACKDROP = 0xC7040406;
    public static final int PANEL_TOP = 0xF20D0D13;
    public static final int PANEL_BOTTOM = 0xF208080C;
    public static final int SIDEBAR = 0xFF0A0A0F;
    public static final int CARD = 0xFF14141B;
    public static final int CARD_HOVER = 0xFF1C1C26;
    public static final int CARD_ACTIVE = 0xFF201018;
    public static final int BORDER = 0xFF23232E;
    public static final int BORDER_SOFT = 0x14FFFFFF;

    public static final int TEXT = 0xFFF4F4F7;
    public static final int TEXT_DIM = 0xFFB0B0BC;
    public static final int TEXT_MUTED = 0xFF65656F;
    public static final int TEXT_DISABLED = 0xFF3E3E48;

    public static final int SWITCH_OFF = 0xFF2A2A35;
    public static final int SWITCH_KNOB = 0xFFF2F2F6;

    private Theme() {
    }

    public static int alpha(int color, float factor) {
        int a = (int) (((color >> 24) & 0xFF) * factor);
        return (Math.max(0, Math.min(255, a)) << 24) | (color & 0xFFFFFF);
    }

    public static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0xFFFFFF);
    }

    public static int lerp(int from, int to, float t) {
        t = Math.max(0.0F, Math.min(1.0F, t));
        int a1 = (from >> 24) & 0xFF, r1 = (from >> 16) & 0xFF, g1 = (from >> 8) & 0xFF, b1 = from & 0xFF;
        int a2 = (to >> 24) & 0xFF, r2 = (to >> 16) & 0xFF, g2 = (to >> 8) & 0xFF, b2 = to & 0xFF;
        int a = (int) (a1 + (a2 - a1) * t);
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
