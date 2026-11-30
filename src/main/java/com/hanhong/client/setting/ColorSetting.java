package com.hanhong.client.setting;

public class ColorSetting extends Setting<Integer> {

    public ColorSetting(String name, int argb) {
        super(name, argb);
    }

    public int getArgb() {
        return value;
    }

    public int getRgb() {
        return value & 0xFFFFFF;
    }

    public int withAlpha(int alpha) {
        return (alpha << 24) | (value & 0xFFFFFF);
    }

    @Override
    public String displayValue() {
        return String.format("#%06X", value & 0xFFFFFF);
    }
}
