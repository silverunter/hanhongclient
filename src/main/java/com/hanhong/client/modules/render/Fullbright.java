package com.hanhong.client.modules.render;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

public class Fullbright extends Module {

    public Fullbright() {
        super("Fullbright", "夜视式全亮，地下也看得清", Category.RENDER);
    }

    @Override
    public void onEnable() {
        apply();
    }

    @Override
    public void onTick() {
        apply();
    }

    private void apply() {
        if (mc().player == null) {
            return;
        }
        StatusEffectInstance current = mc().player.getStatusEffect(StatusEffects.NIGHT_VISION);
        if (current == null || current.getDuration() < 300) {
            mc().player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0,
                    false, false, false));
        }
    }

    @Override
    public void onDisable() {
        if (mc().player != null) {
            StatusEffectInstance current = mc().player.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (current != null && current.getDuration() <= 420) {
                mc().player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            }
        }
    }
}
