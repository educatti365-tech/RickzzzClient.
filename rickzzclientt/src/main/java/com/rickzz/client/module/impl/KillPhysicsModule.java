package com.rickzz.client.module.impl;

import com.mojang.authlib.GameProfile;
import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Quando você mata um jogador, o corpo dele é lançado com física (gravidade, deslize, giro)
 * e fica caído no chão por alguns segundos. É um boneco só visual, feito no seu cliente.
 */
public class KillPhysicsModule extends Module {
    public final Setting.Num power = num("power", "Força do impacto", 1.0, 0.2, 3.0, 0.1);
    public final Setting.Num seconds = num("time", "Tempo do corpo no chão (s)", 4, 1, 15, 1);
    public final Setting.Bool spin = bool("spin", "Girar no ar", true);

    public static class Corpse {
        OtherClientPlayerEntity entity;
        PlayerEntity victim;
        int id;
        Vec3d vel;
        int age;
        int maxAge;
        float angle, prevAngle, spinSpeed;
    }

    private static final Map<Integer, Corpse> BY_ID = new HashMap<>();
    private final List<Corpse> corpses = new ArrayList<>();
    private int nextId = -77000;

    public KillPhysicsModule() {
        super("killphysics", "Física de Kill (corpo)", Category.PVP);
    }

    /** Ângulo extra de giro do corpo (usado pelo mixin do renderer). */
    public static float angle(LivingEntity e, float tickDelta) {
        if (BY_ID.isEmpty()) return 0f;
        Corpse c = BY_ID.get(e.getId());
        if (c == null) return 0f;
        return MathHelper.lerp(tickDelta, c.prevAngle, c.angle);
    }

    public void onKill(MinecraftClient mc, LivingEntity victimEntity) {
        if (!enabled || mc.world == null || mc.player == null) return;
        if (!(victimEntity instanceof PlayerEntity victim)) return;

        GameProfile profile = victim.getGameProfile();
        OtherClientPlayerEntity ghost = new OtherClientPlayerEntity(mc.world, profile);
        ghost.setUuid(UUID.randomUUID());
        ghost.copyPositionAndRotation(victim);
        ghost.setBodyYaw(victim.bodyYaw);
        ghost.setHeadYaw(victim.headYaw);
        ghost.prevBodyYaw = victim.prevBodyYaw;
        ghost.prevHeadYaw = victim.prevHeadYaw;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ghost.equipStack(slot, victim.getEquippedStack(slot).copy());
        }
        ghost.setHealth(0f);

        int id = nextId--;
        ghost.setId(id);
        mc.world.addEntity(id, ghost);
        victim.setInvisible(true);

        Vec3d dir = victim.getPos().subtract(mc.player.getPos());
        dir = new Vec3d(dir.x, 0, dir.z);
        dir = dir.lengthSquared() < 1.0E-4 ? new Vec3d(0, 0, 0) : dir.normalize();

        Corpse c = new Corpse();
        c.entity = ghost;
        c.victim = victim;
        c.id = id;
        c.vel = dir.multiply(0.45 * power.value).add(0, 0.38 * Math.sqrt(power.value), 0);
        c.maxAge = (int) (seconds.value * 20);
        c.spinSpeed = spin.value ? (float) (22.0 * power.value * (Math.random() < 0.5 ? -1 : 1)) : 0f;
        corpses.add(c);
        BY_ID.put(id, c);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.world == null) {
            corpses.clear();
            BY_ID.clear();
            return;
        }
        Iterator<Corpse> it = corpses.iterator();
        while (it.hasNext()) {
            Corpse c = it.next();
            c.age++;
            if (c.age >= c.maxAge) {
                mc.world.removeEntity(c.id, Entity.RemovalReason.DISCARDED);
                BY_ID.remove(c.id);
                it.remove();
                continue;
            }

            Vec3d v = c.vel.add(0, -0.08, 0);
            c.entity.move(MovementType.SELF, v);
            boolean landed = c.entity.verticalCollision && v.y < 0;
            if (landed) {
                double bounce = Math.abs(v.y) > 0.3 ? -v.y * 0.25 : 0;
                v = new Vec3d(v.x * 0.6, bounce, v.z * 0.6);
            } else {
                v = new Vec3d(v.x * 0.99, v.y * 0.98, v.z * 0.99);
            }
            if (c.entity.horizontalCollision) v = new Vec3d(0, v.y, 0);
            c.vel = v;

            c.prevAngle = c.angle;
            if (!c.entity.isOnGround() && !landed) {
                c.angle += c.spinSpeed;
            } else {
                c.spinSpeed *= 0.6f;
                float target = Math.round(c.angle / 360f) * 360f;
                c.angle += (target - c.angle) * 0.3f;
                if (Math.abs(target - c.angle) < 0.5f) c.angle = target;
            }
        }
    }
}
