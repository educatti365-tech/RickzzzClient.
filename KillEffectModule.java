package com.rickzz.client.module.impl;

import com.rickzz.client.CombatTracker;
import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/** Efeitos de partículas/som quando você mata alguém: do jogo e de anime. */
public class KillEffectModule extends Module {
    private static final List<String> NAMES = List.of(
            "Explosão", "Totem", "Relâmpago", "Fogos de artifício", "Alma",
            "Chakra (Naruto)", "Kamehameha (Dragon Ball)", "Super Saiyajin (aura)",
            "Sakura (Anime)", "Corte (Demon Slayer)", "Black Flash (Jujutsu)");

    public final Setting.Mode effect = mode("effect", "Efeito", NAMES, 5);
    public final Setting.Num intensity = num("intensity", "Intensidade", 1.0, 0.5, 3.0, 0.25);
    public final Setting.Num volume = num("volume", "Volume", 1.0, 0.0, 2.0, 0.05);
    public final Setting.Bool popup = bool("popup", "Texto de KILL na tela", true);
    public final Setting.Bool mobs = bool("mobs", "Aplicar também em mobs", false);
    public final Setting.Action test = action("Testar efeito", this::preview);

    private static class Active {
        final int effect;
        final Vec3d pos, eye, self;
        int age = 0;

        Active(int effect, Vec3d pos, Vec3d eye, Vec3d self) {
            this.effect = effect; this.pos = pos; this.eye = eye; this.self = self;
        }
    }

    private final List<Active> active = new ArrayList<>();
    private final Random rnd = new Random();
    private int flashColor, flashDur;
    private long flashStart;
    private String popupName;
    private long popupTime;

    public KillEffectModule() {
        super("killeffect", "Efeitos de Kill", Category.PVP);
    }

    public void onKill(MinecraftClient mc, LivingEntity victim) {
        if (!enabled) return;
        if (!(victim instanceof PlayerEntity) && !mobs.value) return;
        spawn(mc, victim.getPos(), victim.getName().getString());
    }

    private void preview() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        Vec3d look = mc.player.getRotationVector();
        Vec3d p = mc.player.getPos().add(look.x * 4, 0, look.z * 4);
        spawn(mc, p, "Teste");
    }

    private void spawn(MinecraftClient mc, Vec3d pos, String name) {
        if (mc.player == null) return;
        active.add(new Active(effect.index, pos, mc.player.getEyePos().subtract(0, 0.3, 0), mc.player.getPos()));
        popupName = name;
        popupTime = System.currentTimeMillis();
    }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.world == null) {
            active.clear();
            return;
        }
        Iterator<Active> it = active.iterator();
        while (it.hasNext()) {
            Active a = it.next();
            run(mc.world, a);
            a.age++;
            if (a.age > 45) it.remove();
        }
    }

    // ------------------------------------------------------------ helpers

    private int cnt(int base) { return Math.max(1, (int) Math.round(base * intensity.value)); }
    private double rr(double range) { return (rnd.nextDouble() - 0.5) * 2 * range; }

    private void pt(ClientWorld w, ParticleEffect e, double x, double y, double z, double vx, double vy, double vz) {
        w.addParticle(e, x, y, z, vx, vy, vz);
    }

    private ParticleEffect dust(float r, float g, float b, float size) {
        return new DustParticleEffect(new Vector3f(r, g, b), size);
    }

    private void snd(ClientWorld w, Vec3d p, SoundEvent s, float pitch) {
        w.playSound(p.x, p.y, p.z, s, SoundCategory.PLAYERS, (float) volume.value, pitch, false);
    }

    private void flash(int rgb, int ms) {
        flashColor = rgb;
        flashDur = ms;
        flashStart = System.currentTimeMillis();
    }

    // ------------------------------------------------------------ effects

    private void run(ClientWorld w, Active a) {
        Vec3d p = a.pos;
        int age = a.age;
        switch (a.effect) {
            case 0 -> { // Explosão
                if (age == 0) {
                    pt(w, ParticleTypes.EXPLOSION_EMITTER, p.x, p.y + 1, p.z, 0, 0, 0);
                    snd(w, p, SoundEvents.ENTITY_GENERIC_EXPLODE, 1f);
                }
            }
            case 1 -> { // Totem
                if (age == 0) snd(w, p, SoundEvents.ITEM_TOTEM_USE, 1f);
                if (age < 10) {
                    for (int i = 0; i < cnt(8); i++) {
                        pt(w, ParticleTypes.TOTEM_OF_UNDYING, p.x + rr(0.4), p.y + 0.5 + rnd.nextDouble() * 1.5, p.z + rr(0.4),
                                rr(0.25), 0.1 + rnd.nextDouble() * 0.4, rr(0.25));
                    }
                }
            }
            case 2 -> { // Relâmpago
                if (age == 0) {
                    snd(w, p, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 1f);
                    flash(0xFFFFFF, 350);
                    pt(w, ParticleTypes.FLASH, p.x, p.y + 1, p.z, 0, 0, 0);
                }
                if (age < 8) {
                    for (double yy = 0; yy < 16; yy += 0.7) {
                        pt(w, ParticleTypes.ELECTRIC_SPARK, p.x + rr(0.25), p.y + yy, p.z + rr(0.25), 0, 0, 0);
                        if (rnd.nextInt(3) == 0) pt(w, ParticleTypes.END_ROD, p.x + rr(0.15), p.y + yy, p.z + rr(0.15), 0, 0, 0);
                    }
                }
            }
            case 3 -> { // Fogos
                if (age == 0) snd(w, p, SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, 1f);
                if (age % 5 == 0 && age < 30) {
                    Vec3d c = p.add(rr(1.5), 2 + rnd.nextDouble() * 3, rr(1.5));
                    for (int i = 0; i < cnt(18); i++) {
                        pt(w, ParticleTypes.FIREWORK, c.x, c.y, c.z, rr(0.25), rr(0.25), rr(0.25));
                    }
                    snd(w, c, SoundEvents.ENTITY_FIREWORK_ROCKET_TWINKLE, 1f);
                }
            }
            case 4 -> { // Alma
                if (age == 0) snd(w, p, SoundEvents.PARTICLE_SOUL_ESCAPE, 1f);
                if (age < 35) {
                    double ang = age * 0.5;
                    for (int j = 0; j < 2; j++) {
                        double x = p.x + Math.cos(ang + j * Math.PI) * 0.6;
                        double z = p.z + Math.sin(ang + j * Math.PI) * 0.6;
                        pt(w, ParticleTypes.SOUL, x, p.y + age * 0.06, z, 0, 0.03, 0);
                        if (age % 3 == 0) pt(w, ParticleTypes.SOUL_FIRE_FLAME, x, p.y + age * 0.06, z, 0, 0.02, 0);
                    }
                }
            }
            case 5 -> { // Chakra (Naruto): espiral ciano
                if (age == 0) snd(w, p, SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.4f);
                if (age < 30) {
                    for (int j = 0; j < 3; j++) {
                        double ang = age * 0.7 + j * 2.09;
                        double rad = 1.6 - age * 0.04;
                        pt(w, dust(0.2f, 0.8f, 1f, 1.3f), p.x + Math.cos(ang) * rad, p.y + 0.2 + age * 0.05,
                                p.z + Math.sin(ang) * rad, 0, 0, 0);
                    }
                }
                if (age == 30) {
                    snd(w, p, SoundEvents.ENTITY_GENERIC_EXPLODE, 1.6f);
                    for (int i = 0; i < cnt(30); i++) {
                        pt(w, ParticleTypes.END_ROD, p.x, p.y + 1, p.z, rr(0.35), rr(0.35), rr(0.35));
                    }
                }
            }
            case 6 -> { // Kamehameha: raio azul até a vítima
                if (age == 0) snd(w, a.eye, SoundEvents.ENTITY_WARDEN_SONIC_BOOM, 1f);
                Vec3d end = p.add(0, 1, 0);
                Vec3d dir = end.subtract(a.eye);
                if (age < 10) {
                    double frac = Math.min(1.0, (age + 1) / 8.0);
                    for (double t = 0; t <= frac; t += 0.04) {
                        Vec3d q = a.eye.add(dir.multiply(t));
                        pt(w, dust(0.2f, 0.6f, 1f, 1.8f), q.x, q.y, q.z, 0, 0, 0);
                        if (rnd.nextInt(6) == 0) pt(w, ParticleTypes.END_ROD, q.x, q.y, q.z, 0, 0, 0);
                    }
                }
                if (age == 8) {
                    pt(w, ParticleTypes.EXPLOSION_EMITTER, end.x, end.y, end.z, 0, 0, 0);
                    for (int i = 0; i < cnt(30); i++) pt(w, ParticleTypes.END_ROD, end.x, end.y, end.z, rr(0.4), rr(0.4), rr(0.4));
                    snd(w, end, SoundEvents.ENTITY_GENERIC_EXPLODE, 1f);
                }
            }
            case 7 -> { // Super Saiyajin: aura amarela em volta de você
                Vec3d s = a.self;
                if (age == 0) {
                    snd(w, s, SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT, 1.2f);
                    flash(0xFFD400, 300);
                }
                if (age < 35) {
                    for (int i = 0; i < cnt(3); i++) {
                        double ang = rnd.nextDouble() * Math.PI * 2;
                        pt(w, dust(1f, 0.85f, 0.1f, 1.4f), s.x + Math.cos(ang) * 0.6, s.y + rnd.nextDouble() * 2,
                                s.z + Math.sin(ang) * 0.6, 0, 0.05, 0);
                    }
                    if (age % 2 == 0) pt(w, ParticleTypes.ELECTRIC_SPARK, s.x + rr(0.5), s.y + rnd.nextDouble() * 2, s.z + rr(0.5), 0, 0, 0);
                }
            }
            case 8 -> { // Sakura
                if (age == 0) {
                    snd(w, p, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.4f);
                    snd(w, p, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 0.9f);
                }
                if (age < 40) {
                    for (int i = 0; i < cnt(3); i++) {
                        pt(w, ParticleTypes.CHERRY_LEAVES, p.x + rr(1.2), p.y + 2.5 + rnd.nextDouble(), p.z + rr(1.2), 0, -0.02, 0);
                    }
                }
            }
            case 9 -> { // Corte (Demon Slayer): três cortes cruzados
                if (age == 0 || age == 3 || age == 6) {
                    snd(w, p, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 1f + age * 0.05f);
                    double tilt = age * 0.9 + 0.6;
                    for (int i = -10; i <= 10; i++) {
                        double t = i / 10.0 * 1.3;
                        double x = p.x + Math.cos(tilt) * t;
                        double y = p.y + 1 + Math.sin(tilt) * t;
                        pt(w, dust(0.7f, 0.95f, 1f, 1.1f), x, y, p.z, 0, 0, 0);
                        if (i % 4 == 0) pt(w, ParticleTypes.SPLASH, x, y, p.z, 0, 0.1, 0);
                    }
                    pt(w, ParticleTypes.SWEEP_ATTACK, p.x, p.y + 1, p.z, 0, 0, 0);
                }
            }
            default -> { // Black Flash (Jujutsu)
                if (age == 0) {
                    snd(w, p, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 1.8f);
                    snd(w, p, SoundEvents.ENTITY_WARDEN_SONIC_BOOM, 1.2f);
                    flash(0x300000, 450);
                    for (int i = 0; i < cnt(40); i++) {
                        pt(w, dust(0.04f, 0.04f, 0.04f, 2.2f), p.x, p.y + 1, p.z, rr(0.3), rr(0.3), rr(0.3));
                        if (i % 2 == 0) pt(w, dust(1f, 0.05f, 0.05f, 1.5f), p.x, p.y + 1, p.z, rr(0.3), rr(0.3), rr(0.3));
                    }
                }
                if (age < 8) {
                    double x = p.x, y = p.y + 1, z = p.z;
                    for (int i = 0; i < cnt(12); i++) {
                        x += rr(0.4); y += rr(0.4); z += rr(0.4);
                        pt(w, ParticleTypes.ELECTRIC_SPARK, x, y, z, 0, 0, 0);
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------ HUD

    @Override
    public void onHud(DrawContext ctx, MinecraftClient mc) {
        long now = System.currentTimeMillis();
        int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();

        if (flashDur > 0 && now - flashStart < flashDur) {
            float t = 1f - (now - flashStart) / (float) flashDur;
            int al = (int) (t * 110);
            ctx.fill(0, 0, sw, sh, (al << 24) | (flashColor & 0xFFFFFF));
        }

        if (popup.value && popupName != null && now - popupTime < 2200) {
            float t = (now - popupTime) / 2200f;
            int al = (int) (255 * Math.min(1f, (1f - t) * 2f));
            if (al > 8) {
                int y = (int) (sh * 0.62f);
                MatrixStack ms = ctx.getMatrices();
                ms.push();
                ms.translate(sw / 2f, y, 0);
                ms.scale(1.8f, 1.8f, 1f);
                ctx.drawCenteredTextWithShadow(mc.textRenderer, "KILL +" + CombatTracker.kills, 0, 0, (al << 24) | 0x00E5FF);
                ms.pop();
                ctx.drawCenteredTextWithShadow(mc.textRenderer, popupName, sw / 2, y + 20, (al << 24) | 0xFFFFFF);
            }
        }
    }
}
