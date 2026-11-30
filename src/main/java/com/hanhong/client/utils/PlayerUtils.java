package com.hanhong.client.utils;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.hanhong.client.HanHongClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

public final class PlayerUtils {

    private PlayerUtils() {
    }

    private static MinecraftClient mc() {
        return HanHongClient.mc();
    }

    public static boolean canAct() {
        MinecraftClient mc = mc();
        return mc.player != null && mc.world != null && mc.interactionManager != null && !mc.player.isDead();
    }

    /** Closest living entity inside {@code range}, sorted by distance. */
    public static LivingEntity findTarget(double range, boolean players, boolean mobs) {
        if (!canAct()) {
            return null;
        }
        MinecraftClient mc = mc();
        List<LivingEntity> candidates = new ArrayList<>();
        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity living) || entity == mc.player || !living.isAlive()) {
                continue;
            }
            if (living instanceof PlayerEntity) {
                if (!players) {
                    continue;
                }
            } else if (!mobs) {
                continue;
            }
            double distance = mc.player.getEyePos().distanceTo(living.getBoundingBox().getCenter());
            if (distance <= range) {
                candidates.add(living);
            }
        }
        candidates.sort(Comparator.comparingDouble(e -> mc.player.getEyePos().distanceTo(e.getBoundingBox().getCenter())));
        return candidates.isEmpty() ? null : candidates.get(0);
    }

    public static void attack(Entity target) {
        MinecraftClient mc = mc();
        if (mc.player == null || mc.interactionManager == null) {
            return;
        }
        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
    }

    /** Distance from the player's eyes to the closest point of the entity's hitbox (Meteor-style range check). */
    public static double distanceToBox(Entity entity) {
        MinecraftClient mc = mc();
        if (mc.player == null) {
            return Double.MAX_VALUE;
        }
        Box box = entity.getBoundingBox();
        Vec3d eye = mc.player.getEyePos();
        double x = MathHelper.clamp(eye.x, box.minX, box.maxX);
        double y = MathHelper.clamp(eye.y, box.minY, box.maxY);
        double z = MathHelper.clamp(eye.z, box.minZ, box.maxZ);
        double dx = eye.x - x;
        double dy = eye.y - y;
        double dz = eye.z - z;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** True when nothing solid blocks the line between the eyes and the entity. */
    public static boolean canSee(Entity entity) {
        MinecraftClient mc = mc();
        if (mc.player == null || mc.world == null) {
            return false;
        }
        Vec3d eye = mc.player.getEyePos();
        Vec3d target = new Vec3d(entity.getX(), entity.getEyeY(), entity.getZ());
        BlockHitResult hit = mc.world.raycast(new RaycastContext(eye, target,
                RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, mc.player));
        return hit.getType() == HitResult.Type.MISS;
    }

    /** Fall damage friendly position for ESP boxes (interpolated between ticks). */
    public static Box lerpedBox(Entity entity, float tickDelta) {
        Vec3d pos = entity.getLerpedPos(tickDelta);
        Box box = entity.getBoundingBox();
        double dx = pos.x - entity.getX();
        double dy = pos.y - entity.getY();
        double dz = pos.z - entity.getZ();
        return box.offset(dx, dy, dz);
    }

    public static boolean isArmor(ItemStack stack) {
        var equippable = stack.get(net.minecraft.component.DataComponentTypes.EQUIPPABLE);
        if (equippable == null) {
            return false;
        }
        return switch (equippable.slot()) {
            case HEAD, CHEST, LEGS, FEET -> true;
            default -> false;
        };
    }
}
