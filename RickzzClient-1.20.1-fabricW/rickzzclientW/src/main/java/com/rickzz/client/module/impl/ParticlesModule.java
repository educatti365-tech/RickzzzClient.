package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.joml.Vector3f;

import java.util.List;
import java.util.Random;

/** Aura de partículas em volta de você (criadas direto no gerenciador, então aparecem sempre). */
public class ParticlesModule extends Module {
    private static final ParticleEffect[] BASE = {
            ParticleTypes.END_ROD,
            ParticleTypes.FLAME,
            ParticleTypes.HEART,
            ParticleTypes.SOUL_FIRE_FLAME,
            ParticleTypes.HAPPY_VILLAGER,
            ParticleTypes.CHERRY_LEAVES,
            ParticleTypes.ELECTRIC_SPARK
    };

    public final Setting.Mode type = mode("type", "Partícula", List.of(
            "Brilho", "Fogo", "Coração", "Fogo azul", "Verde", "Sakura", "Faíscas", "Cor personalizada"), 0);
    public final Setting.Color color = color("color", "Cor (para \"Cor personalizada\")", 0x00E5FF, false);
    public final Setting.Mode pattern = mode("pattern", "Padrão", List.of(
            "Espiral em volta", "Rastro nos pés", "Chuva em cima", "Anéis subindo"), 0);
    public final Setting.Num amount = num("amount", "Quantidade", 3, 1, 10, 1);
    public final Setting.Num radius = num("radius", "Raio", 0.9, 0.4, 2.0, 0.1);

    private final Random rnd = new Random();
    private int age = 0;

    public ParticlesModule() {
        super("particles", "Aura de Partículas", Category.COSMETICS);
    }

    private ParticleEffect effect() {
        if (type.index >= BASE.length) {
            int c = color.get();
            return new DustParticleEffect(new Vector3f(((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f, (c & 255) / 255f), 1.3f);
        }
        return BASE[type.index];
    }

    private void spawn(MinecraftClient mc, ParticleEffect e, double x, double y, double z, double vx, double vy, double vz) {
        mc.particleManager.addParticle(e, x, y, z, vx, vy, vz);
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (!enabled || mc.player == null || mc.world == null) return;
        age++;
        ParticleEffect e = effect();
        int n = (int) Math.round(amount.value);
        double px = mc.player.getX(), py = mc.player.getY(), pz = mc.player.getZ();
        double r = radius.value;

        switch (pattern.index) {
            case 0 -> { // espiral em volta do corpo
                for (int i = 0; i < n; i++) {
                    double a = age * 0.22 + i * (Math.PI * 2 / n);
                    double h = ((age * 0.05) + i * 0.35) % 2.0;
                    spawn(mc, e, px + Math.cos(a) * r, py + h, pz + Math.sin(a) * r, 0, 0.01, 0);
                }
            }
            case 1 -> { // rastro nos pés
                for (int i = 0; i < n; i++) {
                    spawn(mc, e, px + (rnd.nextDouble() - 0.5) * 0.5, py + 0.05, pz + (rnd.nextDouble() - 0.5) * 0.5,
                            (rnd.nextDouble() - 0.5) * 0.02, 0.03 + rnd.nextDouble() * 0.03, (rnd.nextDouble() - 0.5) * 0.02);
                }
            }
            case 2 -> { // chuva caindo em cima de você
                for (int i = 0; i < n; i++) {
                    double a = rnd.nextDouble() * Math.PI * 2;
                    double d = rnd.nextDouble() * r;
                    spawn(mc, e, px + Math.cos(a) * d, py + 2.6, pz + Math.sin(a) * d, 0, -0.06, 0);
                }
            }
            default -> { // anéis subindo
                double h = (age * 0.06) % 2.0;
                for (int i = 0; i < n * 4; i++) {
                    double a = i * (Math.PI * 2 / (n * 4));
                    spawn(mc, e, px + Math.cos(a) * r, py + h, pz + Math.sin(a) * r, 0, 0.005, 0);
                }
            }
        }
    }
}
