package com.hanhong.client.modules.movement;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.setting.NumberSetting;
import com.hanhong.client.utils.AttributeUtils;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.util.Identifier;

public class Step extends Module {

    private static final Identifier ID = Identifier.of("hanhongclient", "step");
    private static final double VANILLA_STEP = 0.6D;

    private final NumberSetting height = add(new NumberSetting("Height", 1.0, 0.6, 2.5, 0.1, "b"));

    public Step() {
        super("Step", "直接跨上更高的方块", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (mc().player == null) {
            return;
        }
        AttributeUtils.set(mc().player, EntityAttributes.STEP_HEIGHT, ID,
                height.getValue() - VANILLA_STEP, EntityAttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    public void onDisable() {
        if (mc().player != null) {
            AttributeUtils.clear(mc().player, EntityAttributes.STEP_HEIGHT, ID);
        }
    }
}
