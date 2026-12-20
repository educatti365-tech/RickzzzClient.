package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import com.rickzz.client.render.UiFonts;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/** Número flutuante com o dano que você causou em cada hit. */
public class DamageNumbersModule extends Module {
    public final Setting.Num posX = num("x", "Posição X (%)", 56, 0, 100, 1);
    public final Setting.Num posY = num("y", "Posição Y (%)", 45, 0, 100, 1);
    public final Setting.Num scale = num("scale", "Tamanho", 1.3, 0.5, 3.0, 0.1);
    public final Setting.Color color = color("color", "Cor", 0xFF4136, false);
    public final Setting.Num duration = num("duration", "Duração (s)", 1.2, 0.3, 4.0, 0.1);
    public final Setting.Num rise = num("rise", "Quanto sobe (px)", 18, 0, 60, 2);
    public final Setting.Bool decimal = bool("decimal", "Mostrar decimal", true);
    public final Setting.Bool minus = bool("minus", "Sinal de menos (-)", true);

    private static class Popup {
        final String text;
        final long time;
        final int jitter;
        Popup(String text, long time, int jitter) { this.text = text; this.time = time; this.jitter = jitter; }
    }

    private final List<Popup> popups = new ArrayList<>();

    public DamageNumbersModule() {
        super("damage", "Dano por Hit", Category.PVP);
    }

    public void add(double dmg) {
        String n = decimal.value ? String.format(Locale.ROOT, "%.1f", dmg) : String.valueOf((int) Math.round(dmg));
        popups.add(new Popup((minus.value ? "-" : "") + n, System.currentTimeMillis(), (int) (Math.random() * 16) - 8));
        while (popups.size() > 6) popups.remove(0);
    }

    @Override
    public void onHud(DrawContext ctx, MinecraftClient mc) {
        long now = System.currentTimeMillis();
        long life = (long) (duration.value * 1000);
        Iterator<Popup> it = popups.iterator();
        while (it.hasNext()) if (now - it.next().time > life) it.remove();

        float s = (float) scale.value;
        MatrixStack ms = ctx.getMatrices();
        for (Popup p : popups) {
            float t = (now - p.time) / (float) life;
            int al = (int) (255 * Math.min(1f, (1f - t) * 2f));
            if (al < 8) continue;
            int w = mc.textRenderer.getWidth(UiFonts.hud(p.text));
            float x = (float) (posX.value / 100.0 * ctx.getScaledWindowWidth()) + p.jitter;
            float y = (float) (posY.value / 100.0 * ctx.getScaledWindowHeight()) - t * (float) rise.value;
            ms.push();
            ms.translate(x, y, 0);
            ms.scale(s, s, 1f);
            ctx.drawText(mc.textRenderer, UiFonts.hud(p.text), -w / 2, 0, (al << 24) | color.get(), true);
            ms.pop();
        }
    }
}
