package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

import java.util.List;
import java.util.Random;

/** Aura de partículas ao redor do player. */
public class ParticlesModule extends Module {
    private static final ParticleEffect[] EFFECTS = {
            ParticleTypes.END_ROD,
            ParticleTypes.FLAME,
            ParticleTypes.HEART,
            ParticleTypes.SOUL_FIRE_FLAME,
            ParticleTypes.HAPPY_VILLAGER
    };

    public final Setting.Mode type = mode("type", "Tipo",
            List.of("Brilho", "Fogo", "Coração", "Fogo azul", "Verde"), 0);
    public final Setting.Num amount = num("amount", "Quantidade", 2, 1, 8, 1);

    private final Random random = new Random();

    public ParticlesModule() {
        super("particles", "Aura de Partículas", Category.COSMETICS);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (!enabled || mc.player == null || mc.world == null) return;
        ParticleEffect effect = EFFECTS[type.index];
        int n = (int) Math.round(amount.value);
        for (int i = 0; i < n; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double radius = 0.5 + random.nextDouble() * 0.3;
            double x = mc.player.getX() + Math.cos(angle) * radius;
            double y = mc.player.getY() + random.nextDouble() * 1.9;
            double z = mc.player.getZ() + Math.sin(angle) * radius;
            mc.world.addParticle(effect, x, y, z, 0.0, 0.02, 0.0);
        }
    }
}
