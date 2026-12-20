package com.rickzz.client.module.impl;

import com.rickzz.client.module.Category;
import com.rickzz.client.module.Module;
import com.rickzz.client.module.Setting;
import com.rickzz.client.render.GuiUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;

import java.util.List;

/** Hotbar própria: clean, com efeitos ou com as suas cores. Substitui a hotbar do jogo. */
public class HotbarModule extends Module {
    public final Setting.Mode style = mode("style", "Estilo", List.of("Clean", "Com efeitos", "Personalizada"), 0);
    public final Setting.Color bgColor = color("bg", "Cor do fundo", 0x101218, false);
    public final Setting.Num bgOpacity = num("bgopacity", "Opacidade do fundo (%)", 70, 0, 100, 5);
    public final Setting.Color borderColor = color("border", "Cor da borda", 0x00E5FF, false);
    public final Setting.Color selColor = color("sel", "Cor do slot selecionado", 0x00E5FF, false);
    public final Setting.Num radius = num("radius", "Arredondado das laterais", 5, 0, 10, 1);
    public final Setting.Num thickness = num("thick", "Grossura das linhas", 1, 0, 3, 1);
    public final Setting.Bool dividers = bool("dividers", "Linhas entre os slots", false);
    public final Setting.Bool offhand = bool("offhand", "Mostrar mão secundária", true);

    public HotbarModule() {
        super("hotbar", "Hotbar", Category.HUD);
    }

    /** Chamado pelo mixin no lugar da hotbar do jogo. */
    public void draw(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!(mc.getCameraEntity() instanceof PlayerEntity p)) return;

        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        int bx = w / 2 - 91, by = h - 22;
        int r = (int) radius.value, t = (int) thickness.value;
        long now = System.currentTimeMillis();

        int bg = (GuiUtil.alpha(bgOpacity.value) << 24) | bgColor.get();
        int border;
        if (style.index == 0) border = 0x66FFFFFF;
        else if (style.index == 1) border = 0xFF000000 | MathHelper.hsvToRgb(((now / 12) % 360) / 360f, 0.7f, 1f);
        else border = borderColor.argb();
        int sel = selColor.get();

        GuiUtil.roundRect(ctx, bx, by, 182, 22, r, bg);
        GuiUtil.roundRing(ctx, bx, by, 182, 22, r, t, border);

        if (dividers.value) {
            for (int i = 1; i < 9; i++) ctx.fill(bx + i * 20 + 1, by + 5, bx + i * 20 + 2, by + 17, 0x33FFFFFF);
        }

        int slot = p.getInventory().selectedSlot;
        int sx = bx + 1 + slot * 20;
        if (style.index == 0) {
            GuiUtil.roundRing(ctx, sx, by + 1, 20, 20, Math.max(0, r - 1), 1, 0xCCFFFFFF);
        } else if (style.index == 1) {
            int a = 90 + (int) (60 * Math.sin(now / 180.0));
            GuiUtil.roundRect(ctx, sx, by + 1, 20, 20, Math.max(0, r - 1), (a << 24) | sel);
            GuiUtil.roundRing(ctx, sx, by + 1, 20, 20, Math.max(0, r - 1), 1, 0xFF000000 | sel);
        } else {
            GuiUtil.roundRect(ctx, sx, by + 1, 20, 20, Math.max(0, r - 1), (0x55 << 24) | sel);
            GuiUtil.roundRing(ctx, sx, by + 1, 20, 20, Math.max(0, r - 1), 1, 0xFF000000 | sel);
        }

        for (int i = 0; i < 9; i++) {
            ItemStack s = p.getInventory().getStack(i);
            int ix = bx + 3 + i * 20, iy = by + 3;
            ctx.drawItem(s, ix, iy);
            ctx.drawItemInSlot(mc.textRenderer, s, ix, iy);
        }

        if (offhand.value) {
            ItemStack off = p.getOffHandStack();
            if (!off.isEmpty()) {
                int ox = p.getMainArm() == Arm.RIGHT ? bx - 28 : bx + 182 + 6;
                GuiUtil.roundRect(ctx, ox, by, 22, 22, r, bg);
                GuiUtil.roundRing(ctx, ox, by, 22, 22, r, t, border);
                ctx.drawItem(off, ox + 3, by + 3);
                ctx.drawItemInSlot(mc.textRenderer, off, ox + 3, by + 3);
            }
        }
    }
}
