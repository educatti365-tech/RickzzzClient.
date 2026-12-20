package com.rickzz.client.render;

import net.minecraft.client.gui.DrawContext;

/** Formas arredondadas feitas só com retângulos (sem texturas). */
public final class GuiUtil {
    private GuiUtil() {}

    /** Quantos pixels a linha {@code row} é recuada por causa do canto arredondado. */
    private static int inset(int row, int h, int r) {
        if (r <= 0) return 0;
        int rr = row < r ? row : (row >= h - r ? h - 1 - row : r);
        if (rr >= r) return 0;
        double dy = r - rr - 0.5;
        double dx = Math.sqrt(Math.max(0.0, (double) r * r - dy * dy));
        return Math.max(0, r - (int) Math.round(dx));
    }

    private static int clampRadius(int r, int w, int h) {
        return Math.max(0, Math.min(r, Math.min(w, h) / 2));
    }

    public static void roundRect(DrawContext c, int x, int y, int w, int h, int radius, int color) {
        if (w <= 0 || h <= 0) return;
        int r = clampRadius(radius, w, h);
        if (r == 0) {
            c.fill(x, y, x + w, y + h, color);
            return;
        }
        if (h - 2 * r > 0) c.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            int in = inset(i, h, r);
            c.fill(x + in, y + i, x + w - in, y + i + 1, color);
            int j = h - 1 - i;
            c.fill(x + in, y + j, x + w - in, y + j + 1, color);
        }
    }

    /** Só a borda (anel) arredondada, com espessura {@code t}. */
    public static void roundRing(DrawContext c, int x, int y, int w, int h, int radius, int t, int color) {
        if (t <= 0 || w <= 0 || h <= 0) return;
        int r = clampRadius(radius, w, h);
        for (int i = 0; i < h; i++) {
            int in = inset(i, h, r);
            if (i < t || i >= h - t) {
                c.fill(x + in, y + i, x + w - in, y + i + 1, color);
            } else {
                int inner = inset(i - t, h - 2 * t, Math.max(0, r - t)) + t;
                if (inner < in + 1) inner = in + 1;
                c.fill(x + in, y + i, x + inner, y + i + 1, color);
                c.fill(x + w - inner, y + i, x + w - in, y + i + 1, color);
            }
        }
    }

    public static int alpha(double percent) {
        return Math.max(0, Math.min(255, (int) Math.round(percent * 2.55)));
    }
}
