package com.hanhong.client.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MinecraftClient.class)
public interface MinecraftClientAccessor {

    @Accessor("itemUseCooldown")
    void hanhong$setItemUseCooldown(int value);

    @Accessor("itemUseCooldown")
    int hanhong$getItemUseCooldown();
}
