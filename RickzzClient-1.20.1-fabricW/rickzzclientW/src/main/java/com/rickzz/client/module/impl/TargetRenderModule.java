package com.rickzz.client.module.impl;

import com.rickzz.client.CombatTracker;
import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import com.rickzz.client.render.Draw3D;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/** Símbolo girando no meio do jogador (círculo, quadrado, hexágono, estrela...). */
public class TargetRenderModule extends Module {
    public final Setting.Mode shape = mode("shape", "Símbolo", List.of(
            "Círculo", "Círculo tracejado", "Quadrado", "Losango", "Triângulo",
            "Hexágono", "Octógono", "Estrela", "Cruz", "Mira (círculo + marcas)"), 0);
    public final Setting.Mode who = mode("who", "Mostrar em", List.of("Só no alvo", "Todos os jogadores"), 0);
    public final Setting.Color color = color("color", "Cor", 0x00E5FF, false);
    public final Setting.Num size = num("size", "Tamanho", 0.9, 0.3, 2.5, 0.05);
    public final Setting.Num width = num("width", "Grossura da linha", 3, 1, 10, 1);
    public final Setting.Num speed = num("speed", "Velocidade do giro", 4, 0, 20, 1);
    public final Setting.Num front = num("front", "Distância à frente do jogador", 0.8, 0.0, 2.0, 0.1);
    public final Setting.Num heightFrac = num("height", "Altura no corpo (%)", 50, 0, 100, 5);

    public TargetRenderModule() {
        super("targetrender", "Target Render", Category.PVP);
    }

    public void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!enabled || mc.world == null || mc.player == null) return;

        List<LivingEntity> targets = new ArrayList<>();
        if (who.index == 0) {
            LivingEntity t = CombatTracker.displayTarget(mc);
            if (t instanceof PlayerEntity && t != mc.player) targets.add(t);
        } else {
            for (PlayerEntity p : mc.world.getPlayers()) {
                if (p != mc.player && !p.isInvisible() && p.squaredDistanceTo(mc.player) < 4096) targets.add(p);
            }
        }
        if (targets.isEmpty()) return;

        double ang = Math.toRadians(((System.currentTimeMillis() / 50.0) * speed.value) % 360.0);
        double cos = Math.cos(ang), sin = Math.sin(ang);
        List<List<double[]>> strokes = buildShape(shape.index);
        int col = Draw3D.argb(color.get(), 1.0);
        double lw = width.value * 0.006;
        float td = ctx.tickDelta();

        Draw3D.begin(ctx, true);
        for (LivingEntity e : targets) {
            Vec3d c = e.getLerpedPos(td).add(0, e.getHeight() * heightFrac.value / 100.0, 0);
            // puxa o símbolo para a frente do jogador (em direção à sua câmera), mantendo o mesmo tamanho aparente
            Vec3d toCam = Draw3D.camPos().subtract(c);
            double dist = toCam.length();
            double shift = Math.min(front.value, dist * 0.6);
            double k = dist > 0.001 ? (dist - shift) / dist : 1.0;
            if (dist > 0.001) c = c.add(toCam.multiply(shift / dist));
            for (List<double[]> stroke : strokes) {
                Vec3d prev = null;
                for (double[] p : stroke) {
                    double x = (p[0] * cos - p[1] * sin) * size.value * k;
                    double y = (p[0] * sin + p[1] * cos) * size.value * k;
                    Vec3d w = c.add(Draw3D.right.multiply(x)).add(Draw3D.up.multiply(y));
                    if (prev != null) Draw3D.line(prev, w, lw, col);
                    prev = w;
                }
            }
        }
        Draw3D.end();
    }

    // ------------------------------------------------------------ formas

    private static List<List<double[]>> buildShape(int s) {
        List<List<double[]>> out = new ArrayList<>();
        switch (s) {
            case 0 -> out.add(ngon(48, 0, 1.0));
            case 1 -> {
                for (int i = 0; i < 12; i++) out.add(arc(i * 30.0, i * 30.0 + 18.0, 1.0, 6));
            }
            case 2 -> out.add(ngon(4, 45, 1.0));
            case 3 -> out.add(ngon(4, 0, 1.0));
            case 4 -> out.add(ngon(3, -90, 1.0));
            case 5 -> out.add(ngon(6, 0, 1.0));
            case 6 -> out.add(ngon(8, 22.5, 1.0));
            case 7 -> out.add(star());
            case 8 -> {
                out.add(seg(-1, 0, 1, 0));
                out.add(seg(0, -1, 0, 1));
            }
            default -> {
                out.add(ngon(48, 0, 0.8));
                for (int k = 0; k < 4; k++) {
                    double a = Math.toRadians(k * 90.0);
                    out.add(seg(Math.cos(a) * 0.75, Math.sin(a) * 0.75, Math.cos(a) * 1.3, Math.sin(a) * 1.3));
                }
            }
        }
        return out;
    }

    private static List<double[]> ngon(int n, double startDeg, double r) {
        List<double[]> l = new ArrayList<>();
        for (int i = 0; i <= n; i++) {
            double a = Math.toRadians(startDeg + 360.0 * i / n);
            l.add(new double[]{Math.cos(a) * r, Math.sin(a) * r});
        }
        return l;
    }

    private static List<double[]> arc(double fromDeg, double toDeg, double r, int steps) {
        List<double[]> l = new ArrayList<>();
        for (int i = 0; i <= steps; i++) {
            double a = Math.toRadians(fromDeg + (toDeg - fromDeg) * i / steps);
            l.add(new double[]{Math.cos(a) * r, Math.sin(a) * r});
        }
        return l;
    }

    private static List<double[]> star() {
        List<double[]> l = new ArrayList<>();
        for (int i = 0; i <= 10; i++) {
            double a = Math.toRadians(-90 + 36.0 * i);
            double r = (i % 2 == 0) ? 1.0 : 0.45;
            l.add(new double[]{Math.cos(a) * r, Math.sin(a) * r});
        }
        return l;
    }

    private static List<double[]> seg(double x1, double y1, double x2, double y2) {
        List<double[]> l = new ArrayList<>();
        l.add(new double[]{x1, y1});
        l.add(new double[]{x2, y2});
        return l;
    }
}
