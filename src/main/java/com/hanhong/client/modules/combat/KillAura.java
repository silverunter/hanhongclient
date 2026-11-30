package com.hanhong.client.modules.combat;

import com.hanhong.client.module.Category;
import com.hanhong.client.module.Module;
import com.hanhong.client.setting.BooleanSetting;
import com.hanhong.client.setting.ModeSetting;
import com.hanhong.client.setting.NumberSetting;
import com.hanhong.client.utils.PlayerUtils;
import com.hanhong.client.utils.RotationUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Multi-target aura modelled on Meteor Client's KillAura:
 * closest-point range check, line of sight with a separate through-wall range,
 * angle/distance/health sorting, and either vanilla attack-cooldown or fixed CPS timing.
 */
public class KillAura extends Module {

    private final NumberSetting range = add(new NumberSetting("Range", 4.5, 1.0, 6.0, 0.1, "m"));
    private final NumberSetting wallsRange = add(new NumberSetting("WallsRange", 3.5, 0.0, 6.0, 0.1, "m"));
    private final NumberSetting maxTargets = add(new NumberSetting("MaxTargets", 1, 1, 5, 1));
    private final ModeSetting priority = add(new ModeSetting("Priority", "ClosestAngle", "ClosestAngle", "Distance", "Health"));

    private final ModeSetting rotate = add(new ModeSetting("Rotate", "Always", "Always", "OnHit", "None"));
    private final ModeSetting timing = add(new ModeSetting("Timing", "Cooldown", "Cooldown", "CPS"));
    private final NumberSetting cps = add(new NumberSetting("CPS", 12, 1, 20, 1));

    private final BooleanSetting players = add(new BooleanSetting("Players", true));
    private final BooleanSetting mobs = add(new BooleanSetting("Mobs", true));
    private final BooleanSetting invisible = add(new BooleanSetting("Invisible", false));
    private final BooleanSetting named = add(new BooleanSetting("Named", false));
    private final BooleanSetting swing = add(new BooleanSetting("Swing", true));

    private final List<Entity> targets = new ArrayList<>();
    private int hitTimer;

    public KillAura() {
        super("KillAura", "自动锁定并攻击范围内目标", Category.COMBAT);
    }

    @Override
    public void onEnable() {
        hitTimer = 0;
    }

    @Override
    public void onDisable() {
        targets.clear();
    }

    @Override
    public void onTick() {
        if (!PlayerUtils.canAct() || mc().currentScreen != null || mc().player.isSpectator()) {
            targets.clear();
            return;
        }

        collectTargets();
        if (targets.isEmpty()) {
            hitTimer = 0;
            return;
        }

        Entity primary = targets.get(0);
        if (!rotate.is("None")) {
            face(primary, rotate.is("Always"));
        }

        if (!readyToAttack()) {
            return;
        }

        for (Entity target : targets) {
            if (rotate.is("OnHit")) {
                face(target, true);
            }
            attack(target);
            hitTimer = 0;
        }
    }

    private void collectTargets() {
        targets.clear();
        if (mc().world == null) {
            return;
        }

        double maxRange = Math.max(range.getValue(), wallsRange.getValue());
        for (Entity entity : mc().world.getEntities()) {
            if (!valid(entity, maxRange)) {
                continue;
            }
            targets.add(entity);
        }

        targets.sort(comparator());
        int limit = Math.max(1, maxTargets.getInt());
        if (targets.size() > limit) {
            targets.subList(limit, targets.size()).clear();
        }
    }

    private boolean valid(Entity entity, double maxRange) {
        if (!(entity instanceof LivingEntity living) || entity == mc().player || !living.isAlive() || living.isDead()) {
            return false;
        }
        if (entity.isInvisible() && !invisible.get()) {
            return false;
        }
        if (entity.hasCustomName() && !named.get()) {
            return false;
        }
        if (entity instanceof PlayerEntity player) {
            if (!players.get() || player.isCreative() || player.isSpectator()) {
                return false;
            }
        } else if (!mobs.get()) {
            return false;
        }

        double distance = PlayerUtils.distanceToBox(entity);
        if (distance > maxRange) {
            return false;
        }
        // Through walls: only allowed up to the separate walls range.
        return PlayerUtils.canSee(entity) ? distance <= range.getValue() : distance <= wallsRange.getValue();
    }

    private Comparator<Entity> comparator() {
        return switch (priority.getValue()) {
            case "Distance" -> Comparator.comparingDouble(PlayerUtils::distanceToBox);
            case "Health" -> Comparator.comparingDouble(e -> ((LivingEntity) e).getHealth());
            default -> Comparator.comparingDouble(this::angleTo);
        };
    }

    private double angleTo(Entity entity) {
        Vec3d eye = mc().player.getEyePos();
        Vec3d target = entity.getBoundingBox().getCenter();
        float[] rotation = RotationUtils.calculate(mc().player, target);
        double dy = Math.abs(RotationUtils.yawDifference(mc().player.getYaw(), rotation[0]));
        double dp = Math.abs(rotation[1] - mc().player.getPitch());
        return Math.hypot(dy, dp) + eye.distanceTo(target) * 0.05D;
    }

    /** Turns the player (and tells the server) so the hit is registered with the new rotation. */
    private void face(Entity entity, boolean sendPacket) {
        Vec3d center = entity.getBoundingBox().getCenter();
        RotationUtils.face(mc().player, new Vec3d(center.x, entity.getY() + entity.getHeight() * 0.6D, center.z));
        if (sendPacket && mc().player.networkHandler != null) {
            mc().player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                    mc().player.getYaw(), mc().player.getPitch(), mc().player.isOnGround(),
                    mc().player.horizontalCollision));
        }
    }

    private boolean readyToAttack() {
        if (timing.is("CPS")) {
            int delay = Math.max(1, (int) Math.round(20.0D / Math.max(1.0D, cps.getValue())));
            if (hitTimer < delay) {
                hitTimer++;
                return false;
            }
            return true;
        }
        return mc().player.getAttackCooldownProgress(0.5F) >= 1.0F;
    }

    private void attack(Entity target) {
        if (mc().interactionManager == null) {
            return;
        }
        mc().interactionManager.attackEntity(mc().player, target);
        if (swing.get()) {
            mc().player.swingHand(Hand.MAIN_HAND);
        }
    }
}
