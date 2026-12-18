package com.rickzz.client;

import com.rickzz.client.module.ModuleManager;
import com.rickzz.client.module.impl.DamageNumbersModule;
import com.rickzz.client.module.impl.HitSoundModule;
import com.rickzz.client.module.impl.KillEffectModule;
import com.rickzz.client.module.impl.KillPhysicsModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

/** Acompanha seus hits e detecta quando você mata alguém. */
public final class CombatTracker {
    public static LivingEntity lastTarget;
    public static long lastTargetTime;
    public static double lastHitDistance = -1;
    public static long lastHitTime;
    public static int kills;

    // dano causado no último hit (comparando a vida antes e depois)
    private static LivingEntity pendingTarget;
    private static float pendingHp;
    private static long pendingTime;

    private CombatTracker() {}

    /** Chamado quando você ataca uma entidade (mixin). */
    public static void onAttack(PlayerEntity player, Entity target) {
        if (!(target instanceof LivingEntity living)) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        long now = System.currentTimeMillis();
        lastTarget = living;
        lastTargetTime = now;
        if (pendingTarget != living || now - pendingTime > 700) {
            pendingTarget = living;
            pendingHp = living.getHealth() + living.getAbsorptionAmount();
        }
        pendingTime = now;

        HitResult hr = mc.crosshairTarget;
        double d;
        if (hr instanceof EntityHitResult ehr && ehr.getEntity() == target) {
            d = player.getEyePos().distanceTo(ehr.getPos());
        } else {
            d = player.getEyePos().distanceTo(target.getBoundingBox().getCenter());
        }
        lastHitDistance = d;
        lastHitTime = now;

        HitSoundModule hs = ModuleManager.get(HitSoundModule.class);
        if (hs != null && hs.enabled) hs.play();
    }

    /** Alvo pra mostrar na barra de vida: quem está na mira ou o último que você bateu. */
    public static LivingEntity displayTarget(MinecraftClient mc) {
        HitResult hr = mc.crosshairTarget;
        if (hr instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity le) return le;
        if (lastTarget != null && !lastTarget.isRemoved()
                && System.currentTimeMillis() - lastTargetTime < 5000) return lastTarget;
        return null;
    }

    public static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) {
            lastTarget = null;
            return;
        }
        if (pendingTarget != null) {
            long t = System.currentTimeMillis();
            if (t - pendingTime > 900) {
                pendingTarget = null;
            } else {
                float cur = pendingTarget.getHealth() + pendingTarget.getAbsorptionAmount();
                if (cur < pendingHp - 0.05f) {
                    double dmg = pendingHp - cur;
                    pendingHp = cur;
                    pendingTime = t;
                    DamageNumbersModule dn = ModuleManager.get(DamageNumbersModule.class);
                    if (dn != null && dn.enabled) dn.add(dmg);
                }
            }
        }
        if (lastTarget == null) return;
        if (System.currentTimeMillis() - lastTargetTime > 6000) {
            lastTarget = null;
            return;
        }
        if (lastTarget.isDead() || lastTarget.getHealth() <= 0) {
            LivingEntity victim = lastTarget;
            lastTarget = null;
            kills++;
            KillEffectModule ke = ModuleManager.get(KillEffectModule.class);
            if (ke != null && ke.enabled) ke.onKill(mc, victim);
            KillPhysicsModule kp = ModuleManager.get(KillPhysicsModule.class);
            if (kp != null && kp.enabled) kp.onKill(mc, victim);
        }
    }
}
