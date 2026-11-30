package com.hanhong.client.setting;

import java.util.Arrays;
import java.util.List;

public class ModeSetting extends Setting<String> {

    private final List<String> modes;

    public ModeSetting(String name, String defaultValue, String... modes) {
        super(name, defaultValue);
        this.modes = Arrays.asList(modes);
    }

    public List<String> getModes() {
        return modes;
    }

    public boolean is(String mode) {
        return value.equalsIgnoreCase(mode);
    }

    public void cycle() {
        int next = (modes.indexOf(value) + 1) % modes.size();
        setValue(modes.get(next));
    }

    @Override
    public String displayValue() {
        return value;
    }
}
