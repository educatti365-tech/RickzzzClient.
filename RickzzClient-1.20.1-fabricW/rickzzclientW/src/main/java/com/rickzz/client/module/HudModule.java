package com.rickzz.client.module;

import com.rickzz.client.render.GuiUtil;
import com.rickzz.client.render.UiFonts;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

/** Base dos itens de texto na tela: posição (%), tamanho, cor, fundo arredondado e sombra. */
public abstract class HudModule extends Module {
    public final Setting.Num posX, posY, scale;
    public final Setting.Color color;
    public final Setting.Bool background, shadow;
    public final Setting.Color bgColor;
    public final Setting.Num bgOpacity, radius;

    protected HudModule(String id, String name, Category cat, double defX, double defY) {
        super(id, name, cat);
        posX = num("x", "Posição X (%)", defX, 0, 100, 1);
        posY = num("y", "Posição Y (%)", defY, 0, 100, 1);
        scale = num("scale", "Tamanho", 1.0, 0.5, 2.5, 0.1);
        color = color("color", "Cor do texto", 0x00E5FF, false);
        background = bool("bg", "Fundo", true);
        bgColor = color("bgcolor", "Cor do fundo", 0x000000, false);
        bgOpacity = num("bgopacity", "Opacidade do fundo (%)", 50, 0, 100, 5);
        radius = num("radius", "Arredondado", 3, 0, 8, 1);
        shadow = bool("shadow", "Sombra no texto", true);
    }

    /** Texto a mostrar, ou null pra esconder. */
    protected abstract String text(MinecraftClient mc);

    @Override
    public void onHud(DrawContext ctx, MinecraftClient mc) {
        if (mc.player == null) return;
        String t = text(mc);
        if (t == null) return;

        TextRenderer tr = mc.textRenderer;
        float s = (float) scale.value;
        int pad = background.value ? 4 : 0;
        Text txt = UiFonts.hud(t);
        int bw = tr.getWidth(txt) + pad * 2;
        int bh = 9 + pad * 2;
        float x = (float) (posX.value / 100.0 * (ctx.getScaledWindowWidth() - bw * s));
        float y = (float) (posY.value / 100.0 * (ctx.getScaledWindowHeight() - bh * s));

        MatrixStack ms = ctx.getMatrices();
        ms.push();
        ms.translate(x, y, 0);
        ms.scale(s, s, 1f);
        if (background.value) {
            GuiUtil.roundRect(ctx, 0, 0, bw, bh, (int) radius.value,
                    (GuiUtil.alpha(bgOpacity.value) << 24) | bgColor.get());
        }
        ctx.drawText(tr, txt, pad, pad, color.argb(), shadow.value);
        ms.pop();
    }
}
