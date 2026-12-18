package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

/** Mira customizável (substitui a mira do jogo). */
public class CrosshairModule extends Module {
    public final Setting.Mode type = mode("type", "Tipo", List.of(
            "Cruz", "Cruz em T", "Ponto", "Círculo", "Quadrado", "X", "Cruz + ponto", "Seta", "Alvo"), 0);
    public final Setting.Color color = color("color", "Cor", 0x00E5FF, false);
    public final Setting.Num size = num("size", "Tamanho", 5, 1, 20, 1);
    public final Setting.Num thickness = num("thick", "Espessura", 1, 1, 5, 1);
    public final Setting.Num gap = num("gap", "Espaço central", 2, 0, 15, 1);
    public final Setting.Num opacity = num("opacity", "Opacidade (%)", 100, 10, 100, 5);
    public final Setting.Bool outline = bool("outline", "Contorno preto", true);

    public CrosshairModule() {
        super("crosshair", "Mira Customizada", Category.HUD);
    }

    public void draw(DrawContext ctx) {
        int cx = ctx.getScaledWindowWidth() / 2;
        int cy = ctx.getScaledWindowHeight() / 2;
        List<int[]> rects = shapes(cx, cy);
        int a = (int) Math.round(opacity.value * 2.55);
        int col = (a << 24) | color.get();
        if (outline.value) {
            for (int[] q : rects) ctx.fill(q[0] - 1, q[1] - 1, q[2] + 1, q[3] + 1, a << 24);
        }
        for (int[] q : rects) ctx.fill(q[0], q[1], q[2], q[3], col);
    }

    private static void add(List<int[]> l, int x, int y, int w, int h) {
        l.add(new int[]{x, y, x + w, y + h});
    }

    private List<int[]> shapes(int cx, int cy) {
        List<int[]> r = new ArrayList<>();
        int s = (int) size.value, t = (int) thickness.value, g = (int) gap.value, h = t / 2;
        switch (type.index) {
            case 0 -> cross(r, cx, cy, s, t, g, h, true);
            case 1 -> cross(r, cx, cy, s, t, g, h, false);
            case 2 -> dot(r, cx, cy, s, t);
            case 3 -> circle(r, cx, cy, s + g + 2, t);
            case 4 -> {
                int half = s + g;
                add(r, cx - half, cy - half, 2 * half + t, t);
                add(r, cx - half, cy + half, 2 * half + t, t);
                add(r, cx - half, cy - half, t, 2 * half + t);
                add(r, cx + half, cy - half, t, 2 * half + t);
            }
            case 5 -> {
                for (int i = g; i <= g + s; i++) {
                    add(r, cx + i - h, cy + i - h, t, t);
                    add(r, cx - i - h, cy + i - h, t, t);
                    add(r, cx + i - h, cy - i - h, t, t);
                    add(r, cx - i - h, cy - i - h, t, t);
                }
            }
            case 6 -> {
                cross(r, cx, cy, s, t, g, h, true);
                dot(r, cx, cy, s, t);
            }
            case 7 -> {
                int y0 = cy - g - s / 2;
                for (int i = 0; i <= s; i++) {
                    add(r, cx - i - h, y0 + i, t, t);
                    add(r, cx + i - h, y0 + i, t, t);
                }
            }
            default -> {
                circle(r, cx, cy, s + g + 2, t);
                dot(r, cx, cy, s, t);
            }
        }
        return r;
    }

    private void cross(List<int[]> r, int cx, int cy, int s, int t, int g, int h, boolean top) {
        add(r, cx - g - s, cy - h, s, t);
        add(r, cx + g, cy - h, s, t);
        if (top) add(r, cx - h, cy - g - s, t, s);
        add(r, cx - h, cy + g, t, s);
    }

    private void dot(List<int[]> r, int cx, int cy, int s, int t) {
        int d = Math.max(t, s / 2);
        add(r, cx - d / 2, cy - d / 2, d, d);
    }

    private void circle(List<int[]> r, int cx, int cy, int radius, int t) {
        int n = Math.max(24, (int) (2 * Math.PI * radius * 1.2));
        int h = t / 2;
        for (int i = 0; i < n; i++) {
            double ang = (Math.PI * 2 * i) / n;
            add(r, cx + (int) Math.round(Math.cos(ang) * radius) - h, cy + (int) Math.round(Math.sin(ang) * radius) - h, t, t);
        }
    }
}
