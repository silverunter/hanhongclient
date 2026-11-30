package com.hanhong.client.modules.combat;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.setting.NumberSetting;
import com.hanhong.client.utils.AttributeUtils;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.util.Identifier;

public class Reach extends Module {

    private static final Identifier ID = Identifier.of("hanhongclient", "reach");

    private final NumberSetting entityReach = add(new NumberSetting("EntityReach", 4.5, 3.0, 6.0, 0.1, "m"));
    private final NumberSetting blockReach = add(new NumberSetting("BlockReach", 5.0, 4.5, 7.0, 0.1, "m"));

    public Reach() {
        super("Reach", "扩展攻击与交互距离", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc().player == null) {
            return;
        }
        double entityBonus = entityReach.getValue() - 3.0D;
        double blockBonus = blockReach.getValue() - 4.5D;
        AttributeUtils.set(mc().player, EntityAttributes.ENTITY_INTERACTION_RANGE, ID, entityBonus,
                EntityAttributeModifier.Operation.ADD_VALUE);
        AttributeUtils.set(mc().player, EntityAttributes.BLOCK_INTERACTION_RANGE, ID, blockBonus,
                EntityAttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    public void onDisable() {
        if (mc().player != null) {
            AttributeUtils.clear(mc().player, EntityAttributes.ENTITY_INTERACTION_RANGE, ID);
            AttributeUtils.clear(mc().player, EntityAttributes.BLOCK_INTERACTION_RANGE, ID);
        }
    }
}
