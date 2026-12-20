package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import com.rickzz.client.render.GuiUtil;
import com.rickzz.client.render.UiFonts;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.entity.effect.StatusEffects;

import java.util.ArrayList;
import java.util.List;

/** Lista de efeitos de poção limpa, com fundo arredondado e opções do que mostrar. */
public class PotionEffectsModule extends Module {
    public final Setting.Num posX = num("x", "Posição X (%)", 99, 0, 100, 1);
    public final Setting.Num posY = num("y", "Posição Y (%)", 4, 0, 100, 1);
    public final Setting.Num scale = num("scale", "Tamanho", 1.0, 0.5, 2.5, 0.1);
    public final Setting.Bool showIcon = bool("icon", "Mostrar ícone", true);
    public final Setting.Bool showName = bool("name", "Mostrar nome", true);
    public final Setting.Bool showTime = bool("time", "Mostrar tempo", true);
    public final Setting.Bool showLevel = bool("level", "Mostrar nível (II, III...)", true);
    public final Setting.Color nameColor = color("namecolor", "Cor do nome", 0xFFFFFF, false);
    public final Setting.Color timeColor = color("timecolor", "Cor do tempo", 0x00E5FF, false);
    public final Setting.Bool background = bool("bg", "Fundo", true);
    public final Setting.Color bgColor = color("bgcolor", "Cor do fundo", 0x000000, false);
    public final Setting.Num bgOpacity = num("bgopacity", "Opacidade do fundo (%)", 55, 0, 100, 5);
    public final Setting.Num radius = num("radius", "Arredondado", 4, 0, 8, 1);

    public final Setting.Action demo = action("Mostrar exemplo (10 s)", () -> demoUntil = System.currentTimeMillis() + 10000);

    private long demoUntil = 0;

    public PotionEffectsModule() {
        super("potions", "Efeitos de Poção", Category.HUD);
    }

    private static String roman(int n) {
        String[] r = {"", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return n >= 1 && n < r.length ? r[n] : "";
    }

    @Override
    public void onHud(DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null) return;
        List<StatusEffectInstance> list = new ArrayList<>();
        for (StatusEffectInstance e : mc.player.getStatusEffects()) if (e.shouldShowIcon()) list.add(e);
        if (list.isEmpty() && System.currentTimeMillis() < demoUntil) {
            list.add(new StatusEffectInstance(StatusEffects.SPEED, 3600, 1));
            list.add(new StatusEffectInstance(StatusEffects.STRENGTH, 1800, 0));
            list.add(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 9600, 0));
        }
        if (list.isEmpty()) return;

        TextRenderer tr = mc.textRenderer;
        int pad = 4, icon = 18;
        boolean two = showName.value && showTime.value;
        int rowH = Math.max(showIcon.value ? icon : 0, two ? 20 : 10) + pad * 2;

        String[] names = new String[list.size()];
        String[] times = new String[list.size()];
        int maxW = 0;
        for (int i = 0; i < list.size(); i++) {
            StatusEffectInstance e = list.get(i);
            String n = e.getEffectType().getName().getString();
            if (showLevel.value && roman(e.getAmplifier()).length() > 0) n += " " + roman(e.getAmplifier());
            names[i] = n;
            times[i] = StatusEffectUtil.getDurationText(e, 1.0f).getString();
            int tw = Math.max(showName.value ? tr.getWidth(UiFonts.hud(n)) : 0, showTime.value ? tr.getWidth(UiFonts.hud(times[i])) : 0);
            maxW = Math.max(maxW, tw);
        }
        int w = pad * 2 + (showIcon.value ? icon + 4 : 0) + maxW;
        int total = list.size() * (rowH + 3) - 3;

        float s = (float) scale.value;
        float x = (float) (posX.value / 100.0 * (ctx.getScaledWindowWidth() - w * s));
        float y = (float) (posY.value / 100.0 * (ctx.getScaledWindowHeight() - total * s));

        MatrixStack ms = ctx.getMatrices();
        ms.push();
        ms.translate(x, y, 0);
        ms.scale(s, s, 1f);
        int bg = (GuiUtil.alpha(bgOpacity.value) << 24) | bgColor.get();
        for (int i = 0; i < list.size(); i++) {
            int ry = i * (rowH + 3);
            if (background.value) GuiUtil.roundRect(ctx, 0, ry, w, rowH, (int) radius.value, bg);
            int tx = pad;
            if (showIcon.value) {
                Sprite sprite = mc.getStatusEffectSpriteManager().getSprite(list.get(i).getEffectType());
                ctx.drawSprite(pad, ry + (rowH - icon) / 2, 0, icon, icon, sprite);
                tx = pad + icon + 4;
            }
            if (two) {
                ctx.drawText(tr, UiFonts.hud(names[i]), tx, ry + pad, nameColor.argb(), true);
                ctx.drawText(tr, UiFonts.hud(times[i]), tx, ry + pad + 10, timeColor.argb(), true);
            } else if (showName.value) {
                ctx.drawText(tr, UiFonts.hud(names[i]), tx, ry + (rowH - 8) / 2, nameColor.argb(), true);
            } else if (showTime.value) {
                ctx.drawText(tr, UiFonts.hud(times[i]), tx, ry + (rowH - 8) / 2, timeColor.argb(), true);
            }
        }
        ms.pop();
    }
}
