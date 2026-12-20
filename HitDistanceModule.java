package com.rickzz.client.module.impl;

import com.rickzz.client.CombatTracker;
import com.rickzz.client.module.Category;
import com.rickzz.client.module.HudModule;
import com.rickzz.client.module.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

import java.util.Locale;

/** Distância de você até o jogador na mira (ao vivo) e do último hit. */
public class HitDistanceModule extends HudModule {
    public final Setting.Bool hideWhenNone = bool("hide", "Esconder quando não há alvo", false);

    public HitDistanceModule() {
        super("hitdistance", "Distância do Hit", Category.PVP, 1, 20);
    }

    @Override
    protected String text(MinecraftClient mc) {
        HitResult hr = mc.crosshairTarget;
        if (hr instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity) {
            double d = mc.player.getEyePos().distanceTo(ehr.getPos());
            return String.format(Locale.ROOT, "Distância: %.2f", d);
        }
        if (CombatTracker.lastHitDistance >= 0 && System.currentTimeMillis() - CombatTracker.lastHitTime < 3000) {
            return String.format(Locale.ROOT, "Último hit: %.2f", CombatTracker.lastHitDistance);
        }
        return hideWhenNone.value ? null : "Distância: --";
    }
}
