package com.hanhong.client.setting;

public class NumberSetting extends Setting<Double> {

    private final double min;
    private final double max;
    private final double step;
    private final String suffix;

    public NumberSetting(String name, double defaultValue, double min, double max, double step) {
        this(name, defaultValue, min, max, step, "");
    }

    public NumberSetting(String name, double defaultValue, double min, double max, double step, String suffix) {
        super(name, defaultValue);
        this.min = min;
        this.max = max;
        this.step = step;
        this.suffix = suffix;
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getStep() {
        return step;
    }

    public float getFloat() {
        return value.floatValue();
    }

    public int getInt() {
        return (int) Math.round(value);
    }

    /** 0..1 position of the current value, used by the slider widget. */
    public float getProgress() {
        return (float) ((value - min) / (max - min));
    }

    public void setFromProgress(float progress) {
        double raw = min + (max - min) * Math.max(0f, Math.min(1f, progress));
        double snapped = Math.round(raw / step) * step;
        snapped = Math.max(min, Math.min(max, snapped));
        setValue(snapped);
    }

    @Override
    public String displayValue() {
        double v = value;
        String text = step >= 1.0 ? String.valueOf((int) Math.round(v)) : String.format("%.1f", v);
        return text + suffix;
    }
}
