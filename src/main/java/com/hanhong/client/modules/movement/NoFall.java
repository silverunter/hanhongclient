package com.hanhong.client.modules.movement;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.utils.PlayerUtils;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

/**
 * Spoofs the on-ground flag while falling. Setting {@code fallDistance} locally does
 * nothing on a server, so the packet has to be sent (same approach as Meteors NoFall).
 */
public class NoFall extends Module {

    public NoFall() {
        super("NoFall", "落地不受伤", Category.MOVEMENT);
    }

    @Override
    public void onTick() {
        if (!PlayerUtils.canAct() || mc().player.networkHandler == null) {
            return;
        }
        if (mc().player.getAbilities().flying || mc().player.isOnGround()) {
            return;
        }
        if (mc().player.fallDistance <= 2.0F) {
            return;
        }
        mc().player.networkHandler.sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true, false));
        mc().player.fallDistance = 0.0F;
    }
}
