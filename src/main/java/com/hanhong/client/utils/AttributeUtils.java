package com.hanhong.client.utils;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

/** Small helper around attribute modifiers, used by Reach / Speed. */
public final class AttributeUtils {

    private AttributeUtils() {
    }

    public static EntityAttributeInstance instance(LivingEntity entity, RegistryEntry<EntityAttribute> attribute) {
        return entity == null ? null : entity.getAttributeInstance(attribute);
    }

    public static void set(LivingEntity entity, RegistryEntry<EntityAttribute> attribute, Identifier id,
                           double value, EntityAttributeModifier.Operation operation) {
        EntityAttributeInstance instance = instance(entity, attribute);
        if (instance == null) {
            return;
        }
        instance.removeModifier(id);
        if (value != 0.0D) {
            instance.addTemporaryModifier(new EntityAttributeModifier(id, value, operation));
        }
    }

    public static void clear(LivingEntity entity, RegistryEntry<EntityAttribute> attribute, Identifier id) {
        EntityAttributeInstance instance = instance(entity, attribute);
        if (instance != null) {
            instance.removeModifier(id);
        }
    }
}
