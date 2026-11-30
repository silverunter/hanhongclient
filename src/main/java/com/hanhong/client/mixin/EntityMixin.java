package com.hanhong.client.mixin;

import com.hanhong.client.HanHongClient;
import com.hanhong.client.modules.combat.HitBox;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "getBoundingBox", at = @At("RETURN"), cancellable = true)
    private void hanhong$expandHitbox(CallbackInfoReturnable<Box> cir) {
        Entity self = (Entity) (Object) this;
        if (!(self instanceof LivingEntity)) {
            return;
        }
        double expand = HitBox.expansion();
        if (expand <= 0.0D) {
            return;
        }
        if (self == HanHongClient.mc().player || self == HanHongClient.mc().getCameraEntity()) {
            return;
        }
        Box box = cir.getReturnValue();
        if (box == null) {
            return;
        }
        cir.setReturnValue(box.expand(expand, 0.0D, expand));
    }
}
