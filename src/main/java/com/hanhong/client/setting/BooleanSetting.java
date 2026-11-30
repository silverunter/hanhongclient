package com.hanhong.client.setting;

public class BooleanSetting extends Setting<Boolean> {

    public BooleanSetting(String name, boolean defaultValue) {
        super(name, defaultValue);
    }

    public boolean get() {
        return value;
    }

    public void toggle() {
        setValue(!value);
    }

    @Override
    public String displayValue() {
        return value ? "ON" : "OFF";
    }
}
