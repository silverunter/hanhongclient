package com.hanhong.client.mixin;

import com.hanhong.client.HanHongClient;
import com.hanhong.client.modules.combat.Velocity;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {

    /**
     * Vanilla applies the knockback velocity through the packet handler; scaling it afterwards
     * keeps us independent of the packet's internal unit encoding.
     */
    @Inject(method = "onEntityVelocityUpdate", at = @At("TAIL"))
    private void hanhong$scaleKnockback(EntityVelocityUpdateS2CPacket packet, CallbackInfo ci) {
        var client = HanHongClient.mc();
        if (client.player == null || packet.getEntityId() != client.player.getId()) {
            return;
        }
        Velocity velocity = HanHongClient.modules().get(Velocity.class);
        if (velocity != null && velocity.isEnabled()) {
            velocity.applyToPlayer();
        }
    }
}
