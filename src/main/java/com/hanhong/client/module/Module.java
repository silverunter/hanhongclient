package com.hanhong.client.module;

import com.hanhong.client.HanHongClient;
import com.hanhong.client.setting.Setting;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {

    private final String name;
    private final String description;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();

    private boolean enabled;
    private int key = -1;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    protected MinecraftClient mc() {
        return HanHongClient.mc();
    }

    protected <T extends Setting<?>> T add(T setting) {
        settings.add(setting);
        return setting;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public List<Setting<?>> getSettings() {
        return settings;
    }

    public int getKey() {
        return key;
    }

    public void setKey(int key) {
        this.key = key;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean state) {
        if (this.enabled == state) {
            return;
        }
        this.enabled = state;
        try {
            if (state) {
                onEnable();
            } else {
                onDisable();
            }
        } catch (Exception e) {
            HanHongClient.LOGGER.error("[HanHong] module {} crashed while toggling", name, e);
        }
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    /** Called every client tick while the module is on. */
    public void onTick() {
    }

    public void onEnable() {
    }

    public void onDisable() {
    }

    /** Shown in the GUI list; allows modules to hide themselves contextually. */
    public boolean isVisible() {
        return true;
    }
}
