package com.midairaim;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/** Per-tick logic: airborne check, target search, camera rotation. */
public final class AimController {
    private static int airTicks = 0;

    private AimController() {}

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity player = mc.player;
        AimConfig cfg = AimConfig.get();

        if (player == null || mc.world == null || !cfg.enabled
                || mc.currentScreen != null || player.isSpectator()) {
            airTicks = 0;
            return;
        }

        // Ground detection: no aiming at all while on the ground.
        if (!isAirborne(player)) {
            airTicks = 0;
            return;
        }
        if (++airTicks < cfg.minAirTicks) return;

        Vec3d eye = player.getEyePos();
        LivingEntity target = findTarget(mc, player, cfg, eye);
        if (target == null) return;

        Vec3d aim = aimPoint(target, cfg);
        double dx = aim.x - eye.x;
        double dy = aim.y - eye.y;
        double dz = aim.z - eye.z;
        double horizontal = Math.sqrt(dx * dx + dz * dz);

        float targetYaw = (float) (MathHelper.atan2(-dx, dz) * (180.0 / Math.PI));
        float targetPitch = (float) (-(MathHelper.atan2(dy, horizontal) * (180.0 / Math.PI)));
        targetPitch = MathHelper.clamp(targetPitch, -90.0f, 90.0f);

        float dYaw = MathHelper.wrapDegrees(targetYaw - player.getYaw());
        float dPitch = targetPitch - player.getPitch();

        float factor = (float) cfg.sensitivity;
        if (factor >= 0.999f) {
            player.setYaw(player.getYaw() + dYaw);   // instant
            player.setPitch(targetPitch);
        } else {
            player.setYaw(player.getYaw() + dYaw * factor);
            player.setPitch(MathHelper.clamp(player.getPitch() + dPitch * factor, -90.0f, 90.0f));
        }
    }

    /** Jumping, falling or gliding. Excludes water, ladders, creative flight. */
    public static boolean isAirborne(ClientPlayerEntity p) {
        if (p.isGliding()) return true;
        if (p.isOnGround()) return false;
        if (p.isTouchingWater() || p.isInLava() || p.isClimbing()) return false;
        if (p.getAbilities().flying) return false;
        return !p.hasVehicle();
    }

    private static LivingEntity findTarget(MinecraftClient mc, ClientPlayerEntity self, AimConfig cfg, Vec3d eye) {
        double range = cfg.range;
        double rangeSq = range * range;
        Box box = self.getBoundingBox().expand(range);

        List<LivingEntity> candidates = new ArrayList<>(mc.world.getEntitiesByClass(
                LivingEntity.class, box, e -> isValid(e, self, cfg)));
        if (candidates.isEmpty()) return null;

        candidates.sort((a, b) -> Double.compare(
                aimPoint(a, cfg).squaredDistanceTo(eye), aimPoint(b, cfg).squaredDistanceTo(eye)));

        // Nearest first; the expensive line-of-sight check only runs until the first hit.
        for (LivingEntity e : candidates) {
            if (aimPoint(e, cfg).squaredDistanceTo(eye) > rangeSq) break;
            if (!cfg.requireLineOfSight || self.canSee(e)) return e;
        }
        return null;
    }

    private static boolean isValid(LivingEntity e, ClientPlayerEntity self, AimConfig cfg) {
        if (e == self || !e.isAlive() || e.isSpectator() || e.isInvisible()) return false;
        if (e instanceof ArmorStandEntity) return false;
        boolean isPlayer = e instanceof PlayerEntity;
        return switch (cfg.targetMode) {
            case PLAYERS -> isPlayer;
            case MOBS -> !isPlayer;
            case ALL -> true;
        };
    }

    private static Vec3d aimPoint(LivingEntity e, AimConfig cfg) {
        return cfg.aimAtEyes ? e.getEyePos() : new Vec3d(e.getX(), e.getY() + e.getHeight() * 0.5, e.getZ());
    }
}
