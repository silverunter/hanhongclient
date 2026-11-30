package com.hanhong.client.module;

import com.hanhong.client.HanHongClient;
import com.hanhong.client.modules.combat.AutoClicker;
import com.hanhong.client.modules.combat.AutoTotem;
import com.hanhong.client.modules.combat.Criticals;
import com.hanhong.client.modules.combat.HitBox;
import com.hanhong.client.modules.combat.KeepSprint;
import com.hanhong.client.modules.combat.KillAura;
import com.hanhong.client.modules.combat.Reach;
import com.hanhong.client.modules.combat.Velocity;
import com.hanhong.client.modules.misc.AntiAfk;
import com.hanhong.client.modules.misc.FastBreak;
import com.hanhong.client.modules.movement.Flight;
import com.hanhong.client.modules.movement.NoFall;
import com.hanhong.client.modules.movement.Speed;
import com.hanhong.client.modules.movement.Sprint;
import com.hanhong.client.modules.movement.Step;
import com.hanhong.client.modules.player.AutoTool;
import com.hanhong.client.modules.player.ChestStealer;
import com.hanhong.client.modules.player.FastPlace;
import com.hanhong.client.modules.render.ESP;
import com.hanhong.client.modules.render.Fullbright;
import com.hanhong.client.modules.render.Hud;
import com.hanhong.client.modules.render.Tracers;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ModuleManager {

    private final List<Module> modules = new ArrayList<>();
    private final Map<Category, List<Module>> byCategory = new EnumMap<>(Category.class);

    public ModuleManager() {
        for (Category category : Category.values()) {
            byCategory.put(category, new ArrayList<>());
        }

        // Combat
        register(new KillAura());
        register(new Reach());
        register(new Velocity());
        register(new AutoClicker());
        register(new Criticals());
        register(new AutoTotem());
        register(new KeepSprint());
        register(new HitBox());

        // Movement
        register(new Sprint());
        register(new Speed());
        register(new Flight());
        register(new NoFall());
        register(new Step());

        // Render
        register(new ESP());
        register(new Tracers());
        register(new Fullbright());
        register(new Hud());

        // Player
        register(new ChestStealer());
        register(new AutoTool());
        register(new FastPlace());

        // Misc
        register(new AntiAfk());
        register(new FastBreak());
    }

    public void register(Module module) {
        modules.add(module);
        byCategory.get(module.getCategory()).add(module);
    }

    public List<Module> all() {
        return modules;
    }

    public List<Module> byCategory(Category category) {
        return byCategory.computeIfAbsent(category, c -> new ArrayList<>());
    }

    public Module byName(String name) {
        for (Module module : modules) {
            if (module.getName().equalsIgnoreCase(name)) {
                return module;
            }
        }
        return null;
    }

    public <T extends Module> T get(Class<T> type) {
        for (Module module : modules) {
            if (type.isInstance(module)) {
                return type.cast(module);
            }
        }
        return null;
    }

    public boolean isEnabled(Class<? extends Module> type) {
        Module module = get(type);
        return module != null && module.isEnabled();
    }

    /** Effective state of a module, tolerating a missing registration. */
    public boolean active(String name) {
        Module module = byName(name);
        return module != null && module.isEnabled();
    }

    public void tickAll() {
        for (Module module : modules) {
            if (!module.isEnabled()) {
                continue;
            }
            try {
                module.onTick();
            } catch (Exception e) {
                HanHongClient.LOGGER.error("[HanHong] {} tick failed, disabling", module.getName(), e);
                module.setEnabled(false);
            }
        }
    }
}
