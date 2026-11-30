package com.hanhong.client.utils;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class RotationUtils {

    private RotationUtils() {
    }

    public static float[] calculate(PlayerEntity player, Vec3d target) {
        Vec3d eye = player.getEyePos();
        double dx = target.x - eye.x;
        double dy = target.y - eye.y;
        double dz = target.z - eye.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0f);
        float pitch = (float) (-Math.toDegrees(Math.atan2(dy, horizontal)));
        return new float[]{yaw, pitch};
    }

    public static void face(PlayerEntity player, Vec3d target) {
        float[] rot = calculate(player, target);
        player.setYaw(rot[0]);
        player.setPitch(MathHelper.clamp(rot[1], -90.0f, 90.0f));
    }

    public static void face(PlayerEntity player, Entity entity) {
        face(player, entity.getBoundingBox().getCenter());
    }

    /** Difference between the current yaw and a target yaw, wrapped to [-180, 180]. */
    public static float yawDifference(float current, float target) {
        return MathHelper.wrapDegrees(target - current);
    }
}
