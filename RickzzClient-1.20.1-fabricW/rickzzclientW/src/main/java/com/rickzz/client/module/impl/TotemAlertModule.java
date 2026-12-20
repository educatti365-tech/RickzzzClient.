package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import com.rickzz.client.render.GuiUtil;
import com.rickzz.client.render.UiFonts;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Mostra uma mensagem quando alguém (você ou outro jogador) usa o totem. */
public class TotemAlertModule extends Module {
    public final Setting.Text message = text("message", "Mensagem", "TOTEM USADO!");
    public final Setting.Bool onSelf = bool("self", "Avisar quando EU usar", true);
    public final Setting.Bool onOthers = bool("others", "Avisar quando OUTROS usarem", true);
    public final Setting.Bool showName = bool("name", "Mostrar o nome do jogador", true);
    public final Setting.Num posX = num("x", "Posição X (%)", 50, 0, 100, 1);
    public final Setting.Num posY = num("y", "Posição Y (%)", 25, 0, 100, 1);
    public final Setting.Num scale = num("scale", "Tamanho", 1.4, 0.5, 3.0, 0.1);
    public final Setting.Num duration = num("duration", "Duração (s)", 2.5, 0.5, 8.0, 0.5);
    public final Setting.Color textColor = color("color", "Cor do texto", 0xFF4136, false);
    public final Setting.Bool background = bool("bg", "Fundo", true);
    public final Setting.Color bgColor = color("bgcolor", "Cor do fundo", 0x000000, false);
    public final Setting.Num bgOpacity = num("bgopacity", "Opacidade do fundo (%)", 55, 0, 100, 5);
    public final Setting.Num radius = num("radius", "Arredondado", 4, 0, 8, 1);
    public final Setting.Action test = action("Testar aviso", () -> trigger(true, "Você"));

    private static class Entry {
        final String text;
        final long time;
        Entry(String text, long time) { this.text = text; this.time = time; }
    }

    private final List<Entry> entries = new ArrayList<>();

    public TotemAlertModule() {
        super("totem", "Aviso de Totem", Category.HUD);
    }

    public void trigger(boolean self, String playerName) {
        if (self && !onSelf.value) return;
        if (!self && !onOthers.value) return;
        String t = message.value;
        if (showName.value && !self) t = playerName + " » " + t;
        entries.add(new Entry(t, System.currentTimeMillis()));
        while (entries.size() > 3) entries.remove(0);
    }

    @Override
    public void onHud(DrawContext ctx, MinecraftClient mc) {
        long now = System.currentTimeMillis();
        long life = (long) (duration.value * 1000);
        Iterator<Entry> it = entries.iterator();
        while (it.hasNext()) if (now - it.next().time > life) it.remove();
        if (entries.isEmpty()) return;

        float s = (float) scale.value;
        int rowH = 9 + 8;
        int total = entries.size();
        int maxW = 0;
        for (Entry e : entries) maxW = Math.max(maxW, mc.textRenderer.getWidth(UiFonts.hud(e.text)) + 12);
        float x = (float) (posX.value / 100.0 * (ctx.getScaledWindowWidth() - maxW * s));
        float y = (float) (posY.value / 100.0 * (ctx.getScaledWindowHeight() - total * rowH * s));

        MatrixStack ms = ctx.getMatrices();
        for (int i = 0; i < total; i++) {
            Entry e = entries.get(i);
            long age = now - e.time;
            float fade = age > life - 400 ? Math.max(0f, (life - age) / 400f) : 1f;
            int al = (int) (255 * fade);
            if (al < 8) continue;
            int w = mc.textRenderer.getWidth(UiFonts.hud(e.text)) + 12;
            ms.push();
            ms.translate(x + (maxW - w) * s / 2f, y + i * rowH * s, 0);
            ms.scale(s, s, 1f);
            if (background.value) {
                int bgA = (int) (GuiUtil.alpha(bgOpacity.value) * fade);
                GuiUtil.roundRect(ctx, 0, 0, w, rowH - 2, (int) radius.value, (bgA << 24) | bgColor.get());
            }
            ctx.drawText(mc.textRenderer, UiFonts.hud(e.text), 6, 4, (al << 24) | textColor.get(), true);
            ms.pop();
        }
    }
}
